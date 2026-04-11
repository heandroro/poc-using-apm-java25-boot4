package br.com.suaempresa.grafica.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.suaempresa.grafica.GraficaApplication;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = GraficaApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("integration-test")
class HttpApiIntegrationTest {

    private static final String AUTHORIZATION = "Authorization";
    private static final String LOCATION = "location";
    private static final String BASIC_PREFIX = "Basic ";
    private static final UUID ADMIN_USER_ID = UUID.fromString("31f2ff93-6ea2-4714-897d-e2e5aa550001");
    private static final String ADMIN_EMAIL = "admin@grafica.local";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String SALES_EMAIL = "sales@grafica.local";
    private static final String SALES_PASSWORD = "sales123";
    private static final String FINANCE_EMAIL = "finance@grafica.local";
    private static final String FINANCE_PASSWORD = "finance123";
    private static final String PRODUCTION_EMAIL = "production@grafica.local";
    private static final String PRODUCTION_PASSWORD = "production123";
    private static final String FIXED_TIMESTAMP = "2026-04-10T20:00:00Z";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.4");

    @LocalServerPort
    private int port;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void resetDatabase() {
        var flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .cleanDisabled(false)
                .load();
        flyway.clean();
        flyway.migrate();
    }

    @Test
    void shouldRejectUnauthorizedCustomerCreation() throws Exception {
        var response = postJson(
                "/api/customers",
                Map.of(
                        "type", "COMPANY",
                        "name", "Grafica HTTP",
                        "tradeName", "HTTP",
                        "document", "12345678000199"),
                null);

        assertThat(response.statusCode()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
    }

    @Test
    void shouldCreateAndFetchCustomerViaHttpWhenAuthenticated() throws Exception {
        var createResponse = postJson(
                "/api/customers",
                Map.of(
                        "type", "COMPANY",
                        "name", "Grafica HTTP",
                        "tradeName", "HTTP",
                        "document", "12345678000199"),
                basicAuthorization());

        assertThat(createResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        assertThat(createResponse.headers().firstValue(LOCATION)).isPresent();
        var createdCustomer = readBody(createResponse);
        assertThat(createdCustomer.get("name")).isEqualTo("Grafica HTTP");

        var getResponse = getJson(createResponse.headers().firstValue(LOCATION).orElseThrow(), basicAuthorization());
        assertThat(getResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(readBody(getResponse).get("document")).isEqualTo("12345678000199");
    }

    @Test
    void shouldListRolesAndManageUsersViaHttpWhenAuthenticatedAsAdmin() throws Exception {
        var rolesResponse = getJson("/api/roles", basicAuthorization());
        assertThat(rolesResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var roles = readListBody(rolesResponse);
        assertThat(roles).hasSize(4);

        var createUserResponse = postJson(
                "/api/users",
                Map.of(
                        "name", "Atendente Comercial",
                        "email", SALES_EMAIL,
                        "password", SALES_PASSWORD,
                        "roles", java.util.List.of("SALES")),
                basicAuthorization());

        assertThat(createUserResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        var createdUser = readBody(createUserResponse);
        assertThat(createdUser.get("email")).isEqualTo(SALES_EMAIL);

        var listUsersResponse = getJson("/api/users", basicAuthorization());
        assertThat(listUsersResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var users = readListBody(listUsersResponse);
        assertThat(users).hasSize(2);

        var getUserResponse = getJson(createUserResponse.headers().firstValue(LOCATION).orElseThrow(), basicAuthorization());
        assertThat(getUserResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(readBody(getUserResponse).get("name")).isEqualTo("Atendente Comercial");
    }

    @Test
    void shouldRejectUserManagementForSalesProfile() throws Exception {
        insertSalesUser();

        var response = getJson("/api/users", basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

        assertThat(response.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldCreateListAndFetchCatalogItemViaHttp() throws Exception {
        insertSalesUser();

        var createCatalogItemResponse = postJson(
                "/api/catalog-items",
                Map.of(
                        "type", "PRODUCT",
                        "sku", "CARD-350G",
                        "name", "Cartao 350g",
                        "description", "Produto padrao para cartoes",
                        "unit", "UNIT",
                        "basePrice", 1.75,
                        "productionLeadDays", 2),
                basicAuthorization());

        assertThat(createCatalogItemResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        var createdCatalogItem = readBody(createCatalogItemResponse);
        var catalogItemId = UUID.fromString(createdCatalogItem.get("id").toString());
        assertThat(createdCatalogItem.get("sku")).isEqualTo("CARD-350G");
        assertThat(createdCatalogItem.get("type")).isEqualTo("PRODUCT");

        var listResponse = getJson("/api/catalog-items", basicAuthorization(SALES_EMAIL, SALES_PASSWORD));
        assertThat(listResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var catalogItems = readListBody(listResponse);
        assertThat(catalogItems).hasSize(1);
        assertThat(catalogItems.getFirst().get("name")).isEqualTo("Cartao 350g");

        var getResponse = getJson("/api/catalog-items/" + catalogItemId, basicAuthorization(SALES_EMAIL, SALES_PASSWORD));
        assertThat(getResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var persistedCatalogItem = readBody(getResponse);
        assertThat(new BigDecimal(persistedCatalogItem.get("basePrice").toString())).isEqualByComparingTo("1.75");
    }

        @Test
        void shouldAttachMaterialToCatalogItemAndListCompositionViaHttp() throws Exception {
        insertSalesUser();

        var createCatalogItemResponse = postJson(
            "/api/catalog-items",
            Map.of(
                "type", "PRODUCT",
                "sku", "FLYER-A5",
                "name", "Flyer A5",
                "unit", "UNIT",
                "basePrice", 2.10,
                "productionLeadDays", 3),
            basicAuthorization());
        var catalogItemId = UUID.fromString(readBody(createCatalogItemResponse).get("id").toString());

        var createMaterialResponse = postJson(
            "/api/materials",
            Map.of(
                "sku", "PAP-COUCHE-150",
                "name", "Papel Couche 150g",
                "unit", "SHEET",
                "minimumStock", 50.000,
                "averageCost", 0.35),
            basicAuthorization());
        var materialId = UUID.fromString(readBody(createMaterialResponse).get("id").toString());

        var attachMaterialResponse = postJson(
            "/api/catalog-items/" + catalogItemId + "/materials",
            Map.of(
                "materialId", materialId,
                "defaultQuantity", 1.500),
            basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

        assertThat(attachMaterialResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        var composition = readBody(attachMaterialResponse);
        assertThat(composition.get("materialName")).isEqualTo("Papel Couche 150g");

        var listCompositionResponse = getJson(
            "/api/catalog-items/" + catalogItemId + "/materials",
            basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

        assertThat(listCompositionResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var compositions = readListBody(listCompositionResponse);
        assertThat(compositions).hasSize(1);
        assertThat(new BigDecimal(compositions.getFirst().get("defaultQuantity").toString())).isEqualByComparingTo("1.500");
        }

    @Test
    void shouldRejectCatalogItemManagementForProductionProfile() throws Exception {
        insertProductionUser();

        var response = postJson(
                "/api/catalog-items",
                Map.of(
                        "type", "SERVICE",
                        "sku", "SRV-IMP",
                        "name", "Impressao digital",
                        "unit", "HOUR",
                        "basePrice", 80.00,
                        "productionLeadDays", 1),
                basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

        assertThat(response.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldCreateMaterialAndRegisterInventoryMovementViaHttp() throws Exception {
        insertProductionUser();

        var createMaterialResponse = postJson(
            "/api/materials",
            Map.of(
                "sku", "PAP-A4-75",
                "name", "Papel A4 75g",
                "unit", "SHEET",
                "minimumStock", 100.000,
                "averageCost", 0.10),
            basicAuthorization());

        assertThat(createMaterialResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        var material = readBody(createMaterialResponse);
        var materialId = UUID.fromString(material.get("id").toString());
        assertThat(new BigDecimal(material.get("currentStock").toString())).isEqualByComparingTo("0.000");

        var movementResponse = postJson(
            "/api/materials/" + materialId + "/movements",
            Map.of(
                "type", "IN",
                "quantity", 250.000,
                "unitCost", 0.12,
                "notes", "Entrada inicial"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

        assertThat(movementResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        var persistedMaterialResponse = getJson("/api/materials/" + materialId, basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
        assertThat(persistedMaterialResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var persistedMaterial = readBody(persistedMaterialResponse);
        assertThat(new BigDecimal(persistedMaterial.get("currentStock").toString())).isEqualByComparingTo("250.000");
        assertThat(new BigDecimal(persistedMaterial.get("averageCost").toString())).isEqualByComparingTo("0.12");
    }

    @Test
    void shouldRejectMaterialManagementForSalesProfile() throws Exception {
        insertSalesUser();

        var response = postJson(
            "/api/materials",
            Map.of(
                "sku", "PAP-RECUSADO",
                "name", "Material bloqueado",
                "unit", "SHEET",
                "minimumStock", 10.000,
                "averageCost", 0.20),
            basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

        assertThat(response.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
    }

    @Test
    void shouldCreateAndFetchQuoteViaHttpWhenAuthenticated() throws Exception {
        var customerId = UUID.randomUUID();
        insertCustomer(customerId);

        var createResponse = postJson(
                "/api/quotes",
                Map.of(
                        "customerId", customerId,
                        "createdBy", ADMIN_USER_ID,
                        "items", java.util.List.of(Map.of(
                                "description", "Cartao couché",
                                "quantity", 2,
                                "unitPrice", 50.00,
                                "discountAmount", 5.00))),
                basicAuthorization());

        assertThat(createResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        var createdQuote = readBody(createResponse);
        assertThat(createdQuote.get("status")).isEqualTo("DRAFT");
        assertThat(new BigDecimal(createdQuote.get("totalAmount").toString())).isEqualByComparingTo("95.00");

        var getResponse = getJson(createResponse.headers().firstValue(LOCATION).orElseThrow(), basicAuthorization());
        assertThat(getResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var quote = readBody(getResponse);
        assertThat(quote.get("customerId").toString()).isEqualTo(customerId.toString());
        assertThat(((java.util.List<?>) quote.get("items"))).hasSize(1);
    }

    @Test
    void shouldConvertApprovedQuoteToOrderViaHttpWhenAuthenticated() throws Exception {
        var customerId = UUID.randomUUID();
        insertCustomer(customerId);

        var createQuoteResponse = postJson(
                "/api/quotes",
                Map.of(
                        "customerId", customerId,
                        "createdBy", ADMIN_USER_ID,
                        "items", java.util.List.of(Map.of(
                                "description", "Folder institucional",
                                "quantity", 4,
                                "unitPrice", 25.00,
                                "discountAmount", 0.00))),
                basicAuthorization());

        var quote = readBody(createQuoteResponse);
        var quoteId = UUID.fromString(quote.get("id").toString());

        var sendResponse = postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
        assertThat(sendResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(readBody(sendResponse).get("status")).isEqualTo("SENT");

        var approveResponse = postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());
        assertThat(approveResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        assertThat(readBody(approveResponse).get("status")).isEqualTo("APPROVED");

        var convertResponse = postJson(
                "/api/quotes/" + quoteId + "/convert-to-order",
                Map.of(
                        "dueDate", "2026-05-05",
                        "paymentTerms", "50/50"),
                basicAuthorization());

        assertThat(convertResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        assertThat(convertResponse.headers().firstValue(LOCATION)).isPresent();
        var order = readBody(convertResponse);
        assertThat(order.get("quoteId").toString()).isEqualTo(quoteId.toString());
        assertThat(order.get("status")).isEqualTo("DRAFT");
        assertThat(new BigDecimal(order.get("totalAmount").toString())).isEqualByComparingTo("100.00");

        var getOrderResponse = getJson(convertResponse.headers().firstValue(LOCATION).orElseThrow(), basicAuthorization());
        assertThat(getOrderResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var persistedOrder = readBody(getOrderResponse);
        assertThat(persistedOrder.get("paymentTerms")).isEqualTo("50/50");
        assertThat(((java.util.List<?>) persistedOrder.get("items"))).hasSize(1);
    }

        @Test
        void shouldCreateQuoteUsingCatalogItemDefaultsAndExposeCatalogReferenceInOrder() throws Exception {
        var customerId = UUID.randomUUID();
        insertCustomer(customerId);

        var createCatalogItemResponse = postJson(
            "/api/catalog-items",
            Map.of(
                "type", "PRODUCT",
                "sku", "CAT-BANNER",
                "name", "Banner 1x1",
                "unit", "UNIT",
                "basePrice", 90.00,
                "productionLeadDays", 2),
            basicAuthorization());
        var catalogItemId = UUID.fromString(readBody(createCatalogItemResponse).get("id").toString());

        var createQuoteResponse = postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items", java.util.List.of(Map.of(
                    "catalogItemId", catalogItemId,
                    "quantity", 2,
                    "discountAmount", 10.00))),
            basicAuthorization());

        assertThat(createQuoteResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        var quote = readBody(createQuoteResponse);
        var quoteId = UUID.fromString(quote.get("id").toString());
        var quoteItems = (java.util.List<Map<String, Object>>) quote.get("items");
        assertThat(quoteItems).hasSize(1);
        assertThat(quoteItems.getFirst().get("description")).isEqualTo("Banner 1x1");
        assertThat(new BigDecimal(quoteItems.getFirst().get("unitPrice").toString())).isEqualByComparingTo("90.00");
        assertThat(((Map<?, ?>) quoteItems.getFirst().get("catalogItem")).get("id").toString()).isEqualTo(catalogItemId.toString());

        var sendResponse = postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
        assertThat(sendResponse.statusCode()).isEqualTo(HttpStatus.OK.value());

        var approveResponse = postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());
        assertThat(approveResponse.statusCode()).isEqualTo(HttpStatus.OK.value());

        var convertResponse = postJson(
            "/api/quotes/" + quoteId + "/convert-to-order",
            Map.of("paymentTerms", "a vista"),
            basicAuthorization());

        assertThat(convertResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        var order = readBody(convertResponse);
        var orderItems = (java.util.List<Map<String, Object>>) order.get("items");
        assertThat(orderItems).hasSize(1);
        assertThat(orderItems.getFirst().get("description")).isEqualTo("Banner 1x1");
        assertThat(((Map<?, ?>) orderItems.getFirst().get("catalogItem")).get("sku")).isEqualTo("CAT-BANNER");
        }

        @Test
        void shouldCreateAndFetchProductionJobViaHttp() throws Exception {
        insertProductionUser();

        var customerId = UUID.randomUUID();
        insertCustomer(customerId);

        var createQuoteResponse = postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items", java.util.List.of(Map.of(
                    "description", "Lote impressao",
                    "quantity", 3,
                    "unitPrice", 30.00,
                    "discountAmount", 0.00))),
            basicAuthorization());
        var quoteId = UUID.fromString(readBody(createQuoteResponse).get("id").toString());

        postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
        postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());

        var convertResponse = postJson(
            "/api/quotes/" + quoteId + "/convert-to-order",
            Map.of("paymentTerms", "30 dias"),
            basicAuthorization());
        var orderId = UUID.fromString(readBody(convertResponse).get("id").toString());

        var createProductionJobResponse = postJson(
            "/api/production-jobs",
            Map.of(
                "orderId", orderId,
                "notes", "Planejamento inicial"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

        assertThat(createProductionJobResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        var createdProductionJob = readBody(createProductionJobResponse);
        var productionJobId = UUID.fromString(createdProductionJob.get("id").toString());
        assertThat(createdProductionJob.get("status")).isEqualTo("PENDING");
        var createdItems = (java.util.List<Map<String, Object>>) createdProductionJob.get("items");
        assertThat(createdItems).hasSize(1);
        assertThat(new BigDecimal(createdItems.getFirst().get("quantityPlanned").toString())).isEqualByComparingTo("3");

        var getProductionJobResponse = getJson(
            "/api/production-jobs/" + productionJobId,
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
        assertThat(getProductionJobResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var persistedProductionJob = readBody(getProductionJobResponse);
        assertThat(persistedProductionJob.get("notes")).isEqualTo("Planejamento inicial");
        }

        @Test
        void shouldRegisterProductionProgressAndConsumeMaterialStock() throws Exception {
        insertProductionUser();

        var customerId = UUID.randomUUID();
        insertCustomer(customerId);

        var createCatalogItemResponse = postJson(
            "/api/catalog-items",
            Map.of(
                "type", "PRODUCT",
                "sku", "PROD-ADESIVO",
                "name", "Adesivo personalizado",
                "unit", "UNIT",
                "basePrice", 15.00,
                "productionLeadDays", 1),
            basicAuthorization());
        var catalogItemId = UUID.fromString(readBody(createCatalogItemResponse).get("id").toString());

        var createMaterialResponse = postJson(
            "/api/materials",
            Map.of(
                "sku", "VINIL-BRANCO",
                "name", "Vinil branco",
                "unit", "SHEET",
                "minimumStock", 5.000,
                "averageCost", 2.50),
            basicAuthorization());
        var materialId = UUID.fromString(readBody(createMaterialResponse).get("id").toString());

        postJson(
            "/api/materials/" + materialId + "/movements",
            Map.of(
                "type", "IN",
                "quantity", 20.000,
                "unitCost", 2.50,
                "notes", "Carga inicial"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

        postJson(
            "/api/catalog-items/" + catalogItemId + "/materials",
            Map.of(
                "materialId", materialId,
                "defaultQuantity", 2.000),
            basicAuthorization());

        var createQuoteResponse = postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items", java.util.List.of(Map.of(
                    "catalogItemId", catalogItemId,
                    "quantity", 3,
                    "discountAmount", 0.00))),
            basicAuthorization());
        var quoteId = UUID.fromString(readBody(createQuoteResponse).get("id").toString());

        postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
        postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());

        var convertResponse = postJson(
            "/api/quotes/" + quoteId + "/convert-to-order",
            Map.of("paymentTerms", "pix"),
            basicAuthorization());
        var orderId = UUID.fromString(readBody(convertResponse).get("id").toString());

        var createProductionJobResponse = postJson(
            "/api/production-jobs",
            Map.of("orderId", orderId),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
        var productionJob = readBody(createProductionJobResponse);
        var productionJobId = UUID.fromString(productionJob.get("id").toString());
        var productionJobItemId = UUID.fromString(((java.util.List<Map<String, Object>>) productionJob.get("items")).getFirst().get("id").toString());

        var progressResponse = postJson(
            "/api/production-jobs/" + productionJobId + "/progress",
            Map.of(
                "productionJobItemId", productionJobItemId,
                "quantity", 2.000,
                "notes", "Primeiro apontamento"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

        assertThat(progressResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var progressedJob = readBody(progressResponse);
        assertThat(progressedJob.get("status")).isEqualTo("STARTED");
        var progressedJobItem = ((java.util.List<Map<String, Object>>) progressedJob.get("items")).getFirst();
        assertThat(progressedJobItem.get("status")).isEqualTo("IN_PROGRESS");
        assertThat(new BigDecimal(progressedJobItem.get("quantityDone").toString())).isEqualByComparingTo("2.000");

        var materialResponse = getJson(
            "/api/materials/" + materialId,
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
        assertThat(materialResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
        var persistedMaterial = readBody(materialResponse);
        assertThat(new BigDecimal(persistedMaterial.get("currentStock").toString())).isEqualByComparingTo("16.000");
        }

        @Test
        void shouldRejectProductionJobCreationForSalesProfile() throws Exception {
        insertSalesUser();

        var response = postJson(
            "/api/production-jobs",
            Map.of("orderId", UUID.randomUUID()),
            basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

        assertThat(response.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
        }

    @Test
    void shouldCreateReceivablesAndRegisterPaymentsViaHttpWhenAuthenticatedAsFinance() throws Exception {
    insertFinanceUser();

    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createQuoteResponse = postJson(
        "/api/quotes",
        Map.of(
            "customerId", customerId,
            "createdBy", ADMIN_USER_ID,
            "items", java.util.List.of(Map.of(
                "description", "Pedido financeiro",
                "quantity", 2,
                "unitPrice", 50.00,
                "discountAmount", 0.00))),
        basicAuthorization());
    var quoteId = UUID.fromString(readBody(createQuoteResponse).get("id").toString());

    postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
    postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());

    var convertResponse = postJson(
        "/api/quotes/" + quoteId + "/convert-to-order",
        Map.of("paymentTerms", "boleto"),
        basicAuthorization());
    var orderId = UUID.fromString(readBody(convertResponse).get("id").toString());

    var createReceivablesResponse = postJson(
        "/api/receivables",
        Map.of(
            "orderId", orderId,
            "issueDate", "2026-04-10",
            "installments", java.util.List.of(Map.of(
                "installmentNumber", 1,
                "dueDate", "2026-04-20",
                "amount", 100.00)),
            "notes", "Gerado para o pedido"),
        basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));

    assertThat(createReceivablesResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var receivables = readListBody(createReceivablesResponse);
    assertThat(receivables).hasSize(1);
    var receivableId = UUID.fromString(receivables.getFirst().get("id").toString());
    assertThat(receivables.getFirst().get("status")).isEqualTo("PENDING");

    var partialPaymentResponse = patchJson(
        "/api/receivables/" + receivableId + "/register-payment",
        Map.of(
            "paidAt", "2026-04-11T09:00:00Z",
            "amountPaid", 40.00,
            "paymentMethod", "PIX",
            "notes", "Entrada parcial"),
        basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));

    assertThat(partialPaymentResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var partialReceivable = readBody(partialPaymentResponse);
    assertThat(partialReceivable.get("status")).isEqualTo("PARTIALLY_PAID");
    assertThat(new BigDecimal(partialReceivable.get("paidAmount").toString())).isEqualByComparingTo("40.00");
    assertThat(new BigDecimal(partialReceivable.get("outstandingAmount").toString())).isEqualByComparingTo("60.00");

    var fullPaymentResponse = patchJson(
        "/api/receivables/" + receivableId + "/register-payment",
        Map.of(
            "paidAt", "2026-04-12T10:00:00Z",
            "amountPaid", 60.00,
            "paymentMethod", "PIX",
            "notes", "Quitacao final"),
        basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));

    assertThat(fullPaymentResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var paidReceivable = readBody(fullPaymentResponse);
    assertThat(paidReceivable.get("status")).isEqualTo("PAID");
    assertThat(new BigDecimal(paidReceivable.get("paidAmount").toString())).isEqualByComparingTo("100.00");
    assertThat(new BigDecimal(paidReceivable.get("outstandingAmount").toString())).isEqualByComparingTo("0.00");

    var listReceivablesResponse = getJson(
        "/api/receivables?orderId=" + orderId,
        basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));
    assertThat(listReceivablesResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var persistedReceivables = readListBody(listReceivablesResponse);
    assertThat(persistedReceivables).hasSize(1);
    assertThat(persistedReceivables.getFirst().get("status")).isEqualTo("PAID");
    }

    @Test
    void shouldRejectReceivableAccessForSalesProfile() throws Exception {
    insertSalesUser();

    var response = getJson("/api/receivables", basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

    assertThat(response.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
    }

    private HttpResponse<String> postJson(String path, Object body, String authorizationHeader) throws Exception {
        var builder = HttpRequest.newBuilder(baseUri(path))
                .header("Content-Type", "application/json");
        if (authorizationHeader != null) {
            builder.header(AUTHORIZATION, authorizationHeader);
        }
        var request = builder.POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body))).build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> getJson(String location, String authorizationHeader) throws Exception {
        var builder = HttpRequest.newBuilder(resolveUri(location))
                .header("Accept", "application/json");
        if (authorizationHeader != null) {
            builder.header(AUTHORIZATION, authorizationHeader);
        }
        var request = builder.GET().build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> patchJson(String path, Object body, String authorizationHeader) throws Exception {
        var builder = HttpRequest.newBuilder(baseUri(path))
                .header("Content-Type", "application/json");
        if (authorizationHeader != null) {
            builder.header(AUTHORIZATION, authorizationHeader);
        }
        var request = builder.method("PATCH", HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body))).build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private Map<String, Object> readBody(HttpResponse<String> response) throws Exception {
        return objectMapper.readValue(response.body(), new TypeReference<>() {
        });
    }

    private java.util.List<Map<String, Object>> readListBody(HttpResponse<String> response) throws Exception {
        return objectMapper.readValue(response.body(), new TypeReference<>() {
        });
    }

    private URI baseUri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private URI resolveUri(String location) {
        if (location.startsWith("http://") || location.startsWith("https://")) {
            return URI.create(location);
        }
        return baseUri(location);
    }

    private String basicAuthorization() {
        return basicAuthorization(ADMIN_EMAIL, ADMIN_PASSWORD);
    }

    private String basicAuthorization(String email, String password) {
        var token = email + ":" + password;
        return BASIC_PREFIX + Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }

    private void insertSalesUser() {
        var salesUserId = UUID.randomUUID();
        jdbcTemplate.update(
                """
                insert into users (id, name, email, password_hash, active, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?)
                """,
                salesUserId,
                "Vendedor",
                SALES_EMAIL,
                "{noop}" + SALES_PASSWORD,
                true,
                OffsetDateTime.parse(FIXED_TIMESTAMP),
                OffsetDateTime.parse(FIXED_TIMESTAMP));
        jdbcTemplate.update(
                """
                insert into user_roles (user_id, role_id)
                values (?, ?)
                """,
                salesUserId,
                UUID.fromString("a3b66535-3b0a-4c0d-88dc-3a9e1c1b2222"));
    }

    private void insertProductionUser() {
        var productionUserId = UUID.randomUUID();
        jdbcTemplate.update(
                """
                insert into users (id, name, email, password_hash, active, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?)
                """,
                productionUserId,
                "Operador de Producao",
                PRODUCTION_EMAIL,
                "{noop}" + PRODUCTION_PASSWORD,
                true,
                OffsetDateTime.parse(FIXED_TIMESTAMP),
                OffsetDateTime.parse(FIXED_TIMESTAMP));
        jdbcTemplate.update(
                """
                insert into user_roles (user_id, role_id)
                values (?, ?)
                """,
                productionUserId,
                UUID.fromString("76d0d8aa-8f67-4bcf-b68f-bfe05a613333"));
    }

            private void insertFinanceUser() {
            var financeUserId = UUID.randomUUID();
            jdbcTemplate.update(
                """
                insert into users (id, name, email, password_hash, active, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?)
                """,
                financeUserId,
                "Financeiro",
                FINANCE_EMAIL,
                "{noop}" + FINANCE_PASSWORD,
                true,
                OffsetDateTime.parse(FIXED_TIMESTAMP),
                OffsetDateTime.parse(FIXED_TIMESTAMP));
            jdbcTemplate.update(
                """
                insert into user_roles (user_id, role_id)
                values (?, ?)
                """,
                financeUserId,
                UUID.fromString("1d602b73-5c35-4fb6-b7d8-2f6e5d8e4444"));
            }

    private void insertCustomer(UUID customerId) {
        jdbcTemplate.update(
                """
                insert into customers (id, type, name, trade_name, document, active, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                customerId,
                "COMPANY",
                "Grafica Cliente API",
                "Cliente API",
                "99887766000155",
                true,
                OffsetDateTime.parse(FIXED_TIMESTAMP),
                OffsetDateTime.parse(FIXED_TIMESTAMP));
    }
}