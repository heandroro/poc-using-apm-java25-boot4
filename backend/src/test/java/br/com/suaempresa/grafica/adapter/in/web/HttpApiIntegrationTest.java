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

@SpringBootTest(
    classes = GraficaApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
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

  @Container @ServiceConnection
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.4");

  @LocalServerPort private int port;

  @Autowired private DataSource dataSource;

  @Autowired private JdbcTemplate jdbcTemplate;

  private final HttpClient httpClient = HttpClient.newHttpClient();
  private final ObjectMapper objectMapper = new ObjectMapper();

  @BeforeEach
  void resetDatabase() {
    var flyway =
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .cleanDisabled(false)
            .load();
    flyway.clean();
    flyway.migrate();
  }

  @Test
  void shouldRejectUnauthorizedCustomerCreation() throws Exception {
    var response =
        postJson(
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
  void shouldExposeOpenApiDocumentWithoutAuthentication() throws Exception {
    var response = getJson("/v3/api-docs", null);

    assertThat(response.statusCode()).isEqualTo(HttpStatus.OK.value());
    var body = readBody(response);
    assertThat(body.get("openapi").toString()).startsWith("3.");
    assertThat(((Map<?, ?>) body.get("info")).get("title")).isEqualTo("Grafica API");
    assertThat(body.get("paths")).isInstanceOf(Map.class);
  }

  @Test
  void shouldExposeSwaggerUiWithoutAuthentication() throws Exception {
    var request =
        HttpRequest.newBuilder(baseUri("/swagger-ui.html"))
            .header("Accept", "text/html")
            .GET()
            .build();

    var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    assertThat(response.statusCode()).isEqualTo(HttpStatus.FOUND.value());
    assertThat(response.headers().firstValue(LOCATION)).hasValue("/swagger-ui/index.html");
  }

  @Test
  void shouldCreateAndFetchCustomerViaHttpWhenAuthenticated() throws Exception {
    var createResponse =
        postJson(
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

    var getResponse =
        getJson(createResponse.headers().firstValue(LOCATION).orElseThrow(), basicAuthorization());
    assertThat(getResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(getResponse).get("document")).isEqualTo("12345678000199");
  }

  @Test
  void shouldListUpdateAndToggleCustomerActivationViaHttp() throws Exception {
    var createResponse =
        postJson(
            "/api/customers",
            Map.of(
                "type", "COMPANY",
                "name", "Cliente Inicial",
                "tradeName", "Inicial",
                "document", "11222333000144"),
            basicAuthorization());

    var customerId = UUID.fromString(readBody(createResponse).get("id").toString());

    var listResponse = getJson("/api/customers", basicAuthorization());
    assertThat(listResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readListBody(listResponse)).hasSize(1);

    var updateResponse =
        putJson(
            "/api/customers/" + customerId,
            Map.of(
                "type", "COMPANY",
                "name", "Cliente Atualizado",
                "tradeName", "Atualizado",
                "document", "11222333000144"),
            basicAuthorization());
    assertThat(updateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(updateResponse).get("name")).isEqualTo("Cliente Atualizado");

    var deactivateResponse =
        patchJson("/api/customers/" + customerId + "/deactivate", Map.of(), basicAuthorization());
    assertThat(deactivateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(deactivateResponse).get("active")).isEqualTo(false);

    var activateResponse =
        patchJson("/api/customers/" + customerId + "/activate", Map.of(), basicAuthorization());
    assertThat(activateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(activateResponse).get("active")).isEqualTo(true);
  }

  @Test
  void shouldManageCustomerAddressesViaHttp() throws Exception {
    var createCustomerResponse =
        postJson(
            "/api/customers",
            Map.of(
                "type", "COMPANY",
                "name", "Cliente Endereco",
                "tradeName", "Cliente Endereco",
                "document", "10293847000155"),
            basicAuthorization());
    var customerId = UUID.fromString(readBody(createCustomerResponse).get("id").toString());

    var createAddressResponse =
        postJson(
            "/api/customers/" + customerId + "/addresses",
            Map.of(
                "label", "Matriz",
                "street", "Rua das Flores",
                "number", "100",
                "complement", "Sala 2",
                "district", "Centro",
                "city", "Sao Paulo",
                "state", "sp",
                "zipCode", "01000-000",
                "primary", true),
            basicAuthorization());

    assertThat(createAddressResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var createdAddress = readBody(createAddressResponse);
    var addressId = UUID.fromString(createdAddress.get("id").toString());
    assertThat(createdAddress.get("state")).isEqualTo("SP");
    assertThat(createdAddress.get("primary")).isEqualTo(true);

    var listAddressesResponse =
        getJson("/api/customers/" + customerId + "/addresses", basicAuthorization());
    assertThat(listAddressesResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readListBody(listAddressesResponse)).hasSize(1);

    var updateAddressResponse =
        putJson(
            "/api/customers/" + customerId + "/addresses/" + addressId,
            Map.of(
                "label", "Fabrica",
                "street", "Avenida Industrial",
                "number", "200",
                "complement", "Galpao B",
                "district", "Distrito Industrial",
                "city", "Campinas",
                "state", "SP",
                "zipCode", "13000-000",
                "primary", true),
            basicAuthorization());
    assertThat(updateAddressResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var updatedAddress = readBody(updateAddressResponse);
    assertThat(updatedAddress.get("label")).isEqualTo("Fabrica");
    assertThat(updatedAddress.get("city")).isEqualTo("Campinas");

    var deleteAddressResponse =
        deleteJson(
            "/api/customers/" + customerId + "/addresses/" + addressId, basicAuthorization());
    assertThat(deleteAddressResponse.statusCode()).isEqualTo(HttpStatus.NO_CONTENT.value());

    var addressCount =
        jdbcTemplate.queryForObject(
            "select count(*) from customer_addresses where customer_id = ?",
            Integer.class,
            customerId);
    assertThat(addressCount).isEqualTo(0);
  }

  @Test
  void shouldListRolesAndManageUsersViaHttpWhenAuthenticatedAsAdmin() throws Exception {
    var rolesResponse = getJson("/api/roles", basicAuthorization());
    assertThat(rolesResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var roles = readListBody(rolesResponse);
    assertThat(roles).hasSize(4);

    var createUserResponse =
        postJson(
            "/api/users",
            Map.of(
                "name",
                "Atendente Comercial",
                "email",
                SALES_EMAIL,
                "password",
                SALES_PASSWORD,
                "roles",
                java.util.List.of("SALES")),
            basicAuthorization());

    assertThat(createUserResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var createdUser = readBody(createUserResponse);
    assertThat(createdUser.get("email")).isEqualTo(SALES_EMAIL);

    var listUsersResponse = getJson("/api/users", basicAuthorization());
    assertThat(listUsersResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var users = readListBody(listUsersResponse);
    assertThat(users).hasSize(2);

    var getUserResponse =
        getJson(
            createUserResponse.headers().firstValue(LOCATION).orElseThrow(), basicAuthorization());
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
  void shouldUpdateManageRolesAndToggleUserActivationViaHttpWhenAuthenticatedAsAdmin()
      throws Exception {
    var createUserResponse =
        postJson(
            "/api/users",
            Map.of(
                "name", "Usuario Operacional",
                "email", "operacao@grafica.local",
                "password", "operacao123",
                "roles", java.util.List.of("SALES")),
            basicAuthorization());

    var userId = UUID.fromString(readBody(createUserResponse).get("id").toString());

    var updateResponse =
        putJson(
            "/api/users/" + userId,
            Map.of(
                "name", "Usuario Atualizado",
                "email", "operacao.atualizada@grafica.local"),
            basicAuthorization());
    assertThat(updateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(updateResponse).get("email"))
        .isEqualTo("operacao.atualizada@grafica.local");

    var addRoleResponse =
        postJson("/api/users/" + userId + "/roles/FINANCE", Map.of(), basicAuthorization());
    assertThat(addRoleResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(addRoleResponse).get("roles").toString()).contains("FINANCE");

    var deactivateResponse =
        patchJson("/api/users/" + userId + "/deactivate", Map.of(), basicAuthorization());
    assertThat(deactivateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(deactivateResponse).get("active")).isEqualTo(false);

    var activateResponse =
        patchJson("/api/users/" + userId + "/activate", Map.of(), basicAuthorization());
    assertThat(activateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(activateResponse).get("active")).isEqualTo(true);

    var removeRoleResponse =
        deleteJson("/api/users/" + userId + "/roles/FINANCE", basicAuthorization());
    assertThat(removeRoleResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(removeRoleResponse).get("roles").toString()).doesNotContain("FINANCE");
  }

  @Test
  void shouldCreateListAndFetchCatalogItemViaHttp() throws Exception {
    insertSalesUser();

    var createCatalogItemResponse =
        postJson(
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

    var listResponse =
        getJson("/api/catalog-items", basicAuthorization(SALES_EMAIL, SALES_PASSWORD));
    assertThat(listResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var catalogItems = readListBody(listResponse);
    assertThat(catalogItems).hasSize(1);
    assertThat(catalogItems.getFirst().get("name")).isEqualTo("Cartao 350g");

    var getResponse =
        getJson(
            "/api/catalog-items/" + catalogItemId, basicAuthorization(SALES_EMAIL, SALES_PASSWORD));
    assertThat(getResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var persistedCatalogItem = readBody(getResponse);
    assertThat(new BigDecimal(persistedCatalogItem.get("basePrice").toString()))
        .isEqualByComparingTo("1.75");
  }

  @Test
  void shouldAttachMaterialToCatalogItemAndListCompositionViaHttp() throws Exception {
    insertSalesUser();

    var createCatalogItemResponse =
        postJson(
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

    var createMaterialResponse =
        postJson(
            "/api/materials",
            Map.of(
                "sku", "PAP-COUCHE-150",
                "name", "Papel Couche 150g",
                "unit", "SHEET",
                "minimumStock", 50.000,
                "averageCost", 0.35),
            basicAuthorization());
    var materialId = UUID.fromString(readBody(createMaterialResponse).get("id").toString());

    var attachMaterialResponse =
        postJson(
            "/api/catalog-items/" + catalogItemId + "/materials",
            Map.of("materialId", materialId, "defaultQuantity", 1.500),
            basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

    assertThat(attachMaterialResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var composition = readBody(attachMaterialResponse);
    assertThat(composition.get("materialName")).isEqualTo("Papel Couche 150g");

    var listCompositionResponse =
        getJson(
            "/api/catalog-items/" + catalogItemId + "/materials",
            basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

    assertThat(listCompositionResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var compositions = readListBody(listCompositionResponse);
    assertThat(compositions).hasSize(1);
    assertThat(new BigDecimal(compositions.getFirst().get("defaultQuantity").toString()))
        .isEqualByComparingTo("1.500");
  }

  @Test
  void shouldUpdateToggleCatalogItemActivationAndBlockInactiveItemInQuoteViaHttp()
      throws Exception {
    insertSalesUser();

    var createCatalogItemResponse =
        postJson(
            "/api/catalog-items",
            Map.of(
                "type", "PRODUCT",
                "sku", "CAT-V2-01",
                "name", "Catalogo Atualizavel",
                "description", "Versao inicial",
                "unit", "UNIT",
                "basePrice", 30.00,
                "productionLeadDays", 2),
            basicAuthorization());
    var catalogItemId = UUID.fromString(readBody(createCatalogItemResponse).get("id").toString());

    var updateResponse =
        putJson(
            "/api/catalog-items/" + catalogItemId,
            Map.of(
                "type", "PRODUCT",
                "sku", "CAT-V2-01A",
                "name", "Catalogo Atualizado",
                "description", "Versao atualizada",
                "unit", "UNIT",
                "basePrice", 45.50,
                "productionLeadDays", 4),
            basicAuthorization(SALES_EMAIL, SALES_PASSWORD));
    assertThat(updateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var updatedCatalogItem = readBody(updateResponse);
    assertThat(updatedCatalogItem.get("sku")).isEqualTo("CAT-V2-01A");
    assertThat(updatedCatalogItem.get("name")).isEqualTo("Catalogo Atualizado");

    var deactivateResponse =
        patchJson(
            "/api/catalog-items/" + catalogItemId + "/deactivate", Map.of(), basicAuthorization());
    assertThat(deactivateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(deactivateResponse).get("active")).isEqualTo(false);

    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var blockedQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "catalogItemId",
                            catalogItemId,
                            "quantity",
                            1,
                            "discountAmount",
                            0.00))),
            basicAuthorization());
    assertThat(blockedQuoteResponse.statusCode()).isEqualTo(HttpStatus.CONFLICT.value());
    assertThat(blockedQuoteResponse.body()).contains("inactive catalog item cannot be quoted");

    var activateResponse =
        patchJson(
            "/api/catalog-items/" + catalogItemId + "/activate", Map.of(), basicAuthorization());
    assertThat(activateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(activateResponse).get("active")).isEqualTo(true);

    var createQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "catalogItemId",
                            catalogItemId,
                            "quantity",
                            2,
                            "discountAmount",
                            5.00))),
            basicAuthorization());
    assertThat(createQuoteResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
  }

  @Test
  void shouldRejectCatalogItemManagementForProductionProfile() throws Exception {
    insertProductionUser();

    var response =
        postJson(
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

    var createMaterialResponse =
        postJson(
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
    assertThat(new BigDecimal(material.get("currentStock").toString()))
        .isEqualByComparingTo("0.000");

    var movementResponse =
        postJson(
            "/api/materials/" + materialId + "/movements",
            Map.of("type", "IN", "quantity", 250.000, "unitCost", 0.12, "notes", "Entrada inicial"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

    assertThat(movementResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var persistedMaterialResponse =
        getJson(
            "/api/materials/" + materialId,
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(persistedMaterialResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var persistedMaterial = readBody(persistedMaterialResponse);
    assertThat(new BigDecimal(persistedMaterial.get("currentStock").toString()))
        .isEqualByComparingTo("250.000");
    assertThat(new BigDecimal(persistedMaterial.get("averageCost").toString()))
        .isEqualByComparingTo("0.12");
  }

  @Test
  void shouldUpdateMaterialAndListMovementsViaHttp() throws Exception {
    insertProductionUser();

    var createMaterialResponse =
        postJson(
            "/api/materials",
            Map.of(
                "sku", "PAP-KRAFT",
                "name", "Papel Kraft",
                "unit", "SHEET",
                "minimumStock", 10.000,
                "averageCost", 1.20),
            basicAuthorization());
    var materialId = UUID.fromString(readBody(createMaterialResponse).get("id").toString());

    var updateResponse =
        putJson(
            "/api/materials/" + materialId,
            Map.of(
                "sku", "PAP-KRAFT-01",
                "name", "Papel Kraft Atualizado",
                "unit", "SHEET",
                "minimumStock", 15.000,
                "averageCost", 1.40),
            basicAuthorization());
    assertThat(updateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var updatedMaterial = readBody(updateResponse);
    assertThat(updatedMaterial.get("name")).isEqualTo("Papel Kraft Atualizado");
    assertThat(new BigDecimal(updatedMaterial.get("minimumStock").toString()))
        .isEqualByComparingTo("15.000");

    postJson(
        "/api/materials/" + materialId + "/movements",
        Map.of("type", "IN", "quantity", 5.000, "unitCost", 1.40, "notes", "Carga teste"),
        basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

    var movementsResponse =
        getJson(
            "/api/materials/" + materialId + "/movements",
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(movementsResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var movements = readListBody(movementsResponse);
    assertThat(movements).hasSize(1);
    assertThat(movements.getFirst().get("type")).isEqualTo("IN");
  }

  @Test
  void shouldRejectMaterialManagementForSalesProfile() throws Exception {
    insertSalesUser();

    var response =
        postJson(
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

    var createResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "description",
                            "Cartao couché",
                            "quantity",
                            2,
                            "unitPrice",
                            50.00,
                            "discountAmount",
                            5.00))),
            basicAuthorization());

    assertThat(createResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var createdQuote = readBody(createResponse);
    assertThat(createdQuote.get("status")).isEqualTo("DRAFT");
    assertThat(new BigDecimal(createdQuote.get("totalAmount").toString()))
        .isEqualByComparingTo("95.00");

    var getResponse =
        getJson(createResponse.headers().firstValue(LOCATION).orElseThrow(), basicAuthorization());
    assertThat(getResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var quote = readBody(getResponse);
    assertThat(quote.get("customerId").toString()).isEqualTo(customerId.toString());
    assertThat(((java.util.List<?>) quote.get("items"))).hasSize(1);
  }

  @Test
  void shouldConvertApprovedQuoteToOrderViaHttpWhenAuthenticated() throws Exception {
    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "description",
                            "Folder institucional",
                            "quantity",
                            4,
                            "unitPrice",
                            25.00,
                            "discountAmount",
                            0.00))),
            basicAuthorization());

    var quote = readBody(createQuoteResponse);
    var quoteId = UUID.fromString(quote.get("id").toString());

    var sendResponse = postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
    assertThat(sendResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(sendResponse).get("status")).isEqualTo("SENT");

    var approveResponse =
        postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());
    assertThat(approveResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(approveResponse).get("status")).isEqualTo("APPROVED");

    var convertResponse =
        postJson(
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

    var getOrderResponse =
        getJson(convertResponse.headers().firstValue(LOCATION).orElseThrow(), basicAuthorization());
    assertThat(getOrderResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var persistedOrder = readBody(getOrderResponse);
    assertThat(persistedOrder.get("paymentTerms")).isEqualTo("50/50");
    assertThat(((java.util.List<?>) persistedOrder.get("items"))).hasSize(1);
  }

  @Test
  void shouldCreateListApproveAndCancelOrderViaHttp() throws Exception {
    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createOrderResponse =
        postJson(
            "/api/orders",
            Map.of(
                "customerId",
                customerId,
                "createdBy",
                ADMIN_USER_ID,
                "dueDate",
                "2026-05-15",
                "paymentTerms",
                "boleto",
                "items",
                java.util.List.of(
                    Map.of(
                        "description",
                        "Pedido direto",
                        "quantity",
                        3,
                        "unitPrice",
                        35.00,
                        "discountAmount",
                        5.00))),
            basicAuthorization());
    assertThat(createOrderResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var createdOrder = readBody(createOrderResponse);
    var orderId = UUID.fromString(createdOrder.get("id").toString());
    assertThat(createdOrder.get("status")).isEqualTo("DRAFT");

    var listOrdersResponse = getJson("/api/orders", basicAuthorization());
    assertThat(listOrdersResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readListBody(listOrdersResponse)).hasSizeGreaterThanOrEqualTo(1);

    var approveOrderResponse =
        patchJson("/api/orders/" + orderId + "/approve", Map.of(), basicAuthorization());
    assertThat(approveOrderResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(approveOrderResponse).get("status")).isEqualTo("APPROVED");

    var cancelOrderResponse =
        patchJson("/api/orders/" + orderId + "/cancel", Map.of(), basicAuthorization());
    assertThat(cancelOrderResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(cancelOrderResponse).get("status")).isEqualTo("CANCELLED");
  }

  @Test
  void shouldListUpdateAndRejectQuoteViaHttp() throws Exception {
    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "description",
                            "Orcamento editavel",
                            "quantity",
                            1,
                            "unitPrice",
                            20.00,
                            "discountAmount",
                            0.00))),
            basicAuthorization());
    var quoteId = UUID.fromString(readBody(createQuoteResponse).get("id").toString());

    var listResponse = getJson("/api/quotes", basicAuthorization());
    assertThat(listResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readListBody(listResponse)).hasSizeGreaterThanOrEqualTo(1);

    var updateResponse =
        putJson(
            "/api/quotes/" + quoteId,
            Map.of(
                "customerId",
                customerId,
                "items",
                java.util.List.of(
                    Map.of(
                        "description",
                        "Orcamento atualizado",
                        "quantity",
                        2,
                        "unitPrice",
                        25.00,
                        "discountAmount",
                        5.00))),
            basicAuthorization());
    assertThat(updateResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var updatedQuote = readBody(updateResponse);
    assertThat(updatedQuote.get("status")).isEqualTo("DRAFT");
    assertThat(new BigDecimal(updatedQuote.get("totalAmount").toString()))
        .isEqualByComparingTo("45.00");

    postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
    var rejectResponse =
        patchJson("/api/quotes/" + quoteId + "/reject", Map.of(), basicAuthorization());
    assertThat(rejectResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(rejectResponse).get("status")).isEqualTo("REJECTED");
  }

  @Test
  void shouldExpireQuoteAndBlockFurtherCommercialFlowViaHttp() throws Exception {
    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "description",
                            "Orcamento expiravel",
                            "quantity",
                            1,
                            "unitPrice",
                            80.00,
                            "discountAmount",
                            0.00))),
            basicAuthorization());
    var quoteId = UUID.fromString(readBody(createQuoteResponse).get("id").toString());

    var sendResponse = postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
    assertThat(sendResponse.statusCode()).isEqualTo(HttpStatus.OK.value());

    var expireResponse =
        patchJson("/api/quotes/" + quoteId + "/expire", Map.of(), basicAuthorization());
    assertThat(expireResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(expireResponse).get("status")).isEqualTo("EXPIRED");

    var approveResponse =
        postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());
    assertThat(approveResponse.statusCode()).isEqualTo(HttpStatus.CONFLICT.value());

    var convertResponse =
        postJson(
            "/api/quotes/" + quoteId + "/convert-to-order",
            Map.of("paymentTerms", "boleto"),
            basicAuthorization());
    assertThat(convertResponse.statusCode()).isEqualTo(HttpStatus.CONFLICT.value());
  }

  @Test
  void shouldCreateQuoteUsingCatalogItemDefaultsAndExposeCatalogReferenceInOrder()
      throws Exception {
    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createCatalogItemResponse =
        postJson(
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

    var createQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "catalogItemId",
                            catalogItemId,
                            "quantity",
                            2,
                            "discountAmount",
                            10.00))),
            basicAuthorization());

    assertThat(createQuoteResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var quote = readBody(createQuoteResponse);
    var quoteId = UUID.fromString(quote.get("id").toString());
    var quoteItems = (java.util.List<Map<String, Object>>) quote.get("items");
    assertThat(quoteItems).hasSize(1);
    assertThat(quoteItems.getFirst().get("description")).isEqualTo("Banner 1x1");
    assertThat(new BigDecimal(quoteItems.getFirst().get("unitPrice").toString()))
        .isEqualByComparingTo("90.00");
    assertThat(((Map<?, ?>) quoteItems.getFirst().get("catalogItem")).get("id").toString())
        .isEqualTo(catalogItemId.toString());

    var sendResponse = postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
    assertThat(sendResponse.statusCode()).isEqualTo(HttpStatus.OK.value());

    var approveResponse =
        postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());
    assertThat(approveResponse.statusCode()).isEqualTo(HttpStatus.OK.value());

    var convertResponse =
        postJson(
            "/api/quotes/" + quoteId + "/convert-to-order",
            Map.of("paymentTerms", "a vista"),
            basicAuthorization());

    assertThat(convertResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var order = readBody(convertResponse);
    var orderItems = (java.util.List<Map<String, Object>>) order.get("items");
    assertThat(orderItems).hasSize(1);
    assertThat(orderItems.getFirst().get("description")).isEqualTo("Banner 1x1");
    assertThat(((Map<?, ?>) orderItems.getFirst().get("catalogItem")).get("sku"))
        .isEqualTo("CAT-BANNER");
  }

  @Test
  void shouldCreateAndFetchProductionJobViaHttp() throws Exception {
    insertProductionUser();

    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "description",
                            "Lote impressao",
                            "quantity",
                            3,
                            "unitPrice",
                            30.00,
                            "discountAmount",
                            0.00))),
            basicAuthorization());
    var quoteId = UUID.fromString(readBody(createQuoteResponse).get("id").toString());

    postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
    postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());

    var convertResponse =
        postJson(
            "/api/quotes/" + quoteId + "/convert-to-order",
            Map.of("paymentTerms", "30 dias"),
            basicAuthorization());
    var orderId = UUID.fromString(readBody(convertResponse).get("id").toString());

    var approveOrderResponse =
        patchJson("/api/orders/" + orderId + "/approve", Map.of(), basicAuthorization());
    assertThat(approveOrderResponse.statusCode()).isEqualTo(HttpStatus.OK.value());

    var createProductionJobResponse =
        postJson(
            "/api/production-jobs",
            Map.of("orderId", orderId, "notes", "Planejamento inicial"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

    assertThat(createProductionJobResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var createdProductionJob = readBody(createProductionJobResponse);
    var productionJobId = UUID.fromString(createdProductionJob.get("id").toString());
    assertThat(createdProductionJob.get("status")).isEqualTo("PENDING");
    var createdItems = (java.util.List<Map<String, Object>>) createdProductionJob.get("items");
    assertThat(createdItems).hasSize(1);
    assertThat(new BigDecimal(createdItems.getFirst().get("quantityPlanned").toString()))
        .isEqualByComparingTo("3");

    var getProductionJobResponse =
        getJson(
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

    var createCatalogItemResponse =
        postJson(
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

    var createMaterialResponse =
        postJson(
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
        Map.of("type", "IN", "quantity", 20.000, "unitCost", 2.50, "notes", "Carga inicial"),
        basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

    postJson(
        "/api/catalog-items/" + catalogItemId + "/materials",
        Map.of("materialId", materialId, "defaultQuantity", 2.000),
        basicAuthorization());

    var createQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "catalogItemId",
                            catalogItemId,
                            "quantity",
                            3,
                            "discountAmount",
                            0.00))),
            basicAuthorization());
    var quoteId = UUID.fromString(readBody(createQuoteResponse).get("id").toString());

    postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
    postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());

    var convertResponse =
        postJson(
            "/api/quotes/" + quoteId + "/convert-to-order",
            Map.of("paymentTerms", "pix"),
            basicAuthorization());
    var orderId = UUID.fromString(readBody(convertResponse).get("id").toString());

    patchJson("/api/orders/" + orderId + "/approve", Map.of(), basicAuthorization());

    var createProductionJobResponse =
        postJson(
            "/api/production-jobs",
            Map.of("orderId", orderId),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    var productionJob = readBody(createProductionJobResponse);
    var productionJobId = UUID.fromString(productionJob.get("id").toString());
    var productionJobItemId =
        UUID.fromString(
            ((java.util.List<Map<String, Object>>) productionJob.get("items"))
                .getFirst()
                .get("id")
                .toString());

    var startResponse =
        patchJson(
            "/api/production-jobs/" + productionJobId + "/start",
            Map.of(),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(startResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(startResponse).get("status")).isEqualTo("STARTED");

    var progressResponse =
        postJson(
            "/api/production-jobs/" + productionJobId + "/progress",
            Map.of(
                "productionJobItemId",
                productionJobItemId,
                "quantity",
                2.000,
                "notes",
                "Primeiro apontamento"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

    assertThat(progressResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var progressedJob = readBody(progressResponse);
    assertThat(progressedJob.get("status")).isEqualTo("STARTED");
    var progressedJobItem =
        ((java.util.List<Map<String, Object>>) progressedJob.get("items")).getFirst();
    assertThat(progressedJobItem.get("status")).isEqualTo("IN_PROGRESS");
    assertThat(new BigDecimal(progressedJobItem.get("quantityDone").toString()))
        .isEqualByComparingTo("2.000");

    var materialResponse =
        getJson(
            "/api/materials/" + materialId,
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(materialResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var persistedMaterial = readBody(materialResponse);
    assertThat(new BigDecimal(persistedMaterial.get("currentStock").toString()))
        .isEqualByComparingTo("16.000");
  }

  @Test
  void shouldStartPauseFinishProductionAndReadyDeliverOrderViaHttp() throws Exception {
    insertProductionUser();

    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createOrderResponse =
        postJson(
            "/api/orders",
            Map.of(
                "customerId",
                customerId,
                "createdBy",
                ADMIN_USER_ID,
                "paymentTerms",
                "pix",
                "items",
                java.util.List.of(
                    Map.of(
                        "description",
                        "Fluxo operacional",
                        "quantity",
                        2,
                        "unitPrice",
                        40.00,
                        "discountAmount",
                        0.00))),
            basicAuthorization());
    var orderId = UUID.fromString(readBody(createOrderResponse).get("id").toString());

    patchJson("/api/orders/" + orderId + "/approve", Map.of(), basicAuthorization());

    var createProductionJobResponse =
        postJson(
            "/api/production-jobs",
            Map.of("orderId", orderId),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    var productionJob = readBody(createProductionJobResponse);
    var productionJobId = UUID.fromString(productionJob.get("id").toString());
    var productionJobItemId =
        UUID.fromString(
            ((java.util.List<Map<String, Object>>) productionJob.get("items"))
                .getFirst()
                .get("id")
                .toString());

    var startResponse =
        patchJson(
            "/api/production-jobs/" + productionJobId + "/start",
            Map.of(),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(startResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(startResponse).get("status")).isEqualTo("STARTED");

    var pauseResponse =
        patchJson(
            "/api/production-jobs/" + productionJobId + "/pause",
            Map.of(),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(pauseResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(pauseResponse).get("status")).isEqualTo("PAUSED");

    patchJson(
        "/api/production-jobs/" + productionJobId + "/start",
        Map.of(),
        basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

    var progressResponse =
        postJson(
            "/api/production-jobs/" + productionJobId + "/progress",
            Map.of(
                "productionJobItemId",
                productionJobItemId,
                "quantity",
                2.000,
                "notes",
                "Conclusao total"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(progressResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(
            ((java.util.List<Map<String, Object>>) readBody(progressResponse).get("items"))
                .getFirst()
                .get("status"))
        .isEqualTo("DONE");

    var finishResponse =
        patchJson(
            "/api/production-jobs/" + productionJobId + "/finish",
            Map.of(),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(finishResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(finishResponse).get("status")).isEqualTo("FINISHED");

    var markReadyResponse =
        patchJson("/api/orders/" + orderId + "/mark-ready", Map.of(), basicAuthorization());
    assertThat(markReadyResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(markReadyResponse).get("status")).isEqualTo("READY");

    var deliverResponse =
        patchJson("/api/orders/" + orderId + "/deliver", Map.of(), basicAuthorization());
    assertThat(deliverResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(deliverResponse).get("status")).isEqualTo("DELIVERED");
  }

  @Test
  void shouldRejectProductionJobCreationForSalesProfile() throws Exception {
    insertSalesUser();

    var response =
        postJson(
            "/api/production-jobs",
            Map.of("orderId", UUID.randomUUID()),
            basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

    assertThat(response.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
  }

  @Test
  void shouldRejectOrderApprovalForFinanceProfile() throws Exception {
    insertFinanceUser();

    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createOrderResponse =
        postJson(
            "/api/orders",
            Map.of(
                "customerId",
                customerId,
                "createdBy",
                ADMIN_USER_ID,
                "paymentTerms",
                "boleto",
                "items",
                java.util.List.of(
                    Map.of(
                        "description",
                        "Pedido restrito",
                        "quantity",
                        1,
                        "unitPrice",
                        30.00,
                        "discountAmount",
                        0.00))),
            basicAuthorization());
    var orderId = UUID.fromString(readBody(createOrderResponse).get("id").toString());

    var response =
        patchJson(
            "/api/orders/" + orderId + "/approve",
            Map.of(),
            basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));

    assertThat(response.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
  }

  @Test
  void shouldRejectOperationalOrderTransitionsForUnauthorizedProfiles() throws Exception {
    insertSalesUser();
    insertProductionUser();

    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createOrderResponse =
        postJson(
            "/api/orders",
            Map.of(
                "customerId",
                customerId,
                "createdBy",
                ADMIN_USER_ID,
                "paymentTerms",
                "pix",
                "items",
                java.util.List.of(
                    Map.of(
                        "description",
                        "Pedido operacional",
                        "quantity",
                        1,
                        "unitPrice",
                        40.00,
                        "discountAmount",
                        0.00))),
            basicAuthorization());
    var orderId = UUID.fromString(readBody(createOrderResponse).get("id").toString());

    patchJson("/api/orders/" + orderId + "/approve", Map.of(), basicAuthorization());

    var createProductionJobResponse =
        postJson(
            "/api/production-jobs",
            Map.of("orderId", orderId),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    var productionJobId =
        UUID.fromString(readBody(createProductionJobResponse).get("id").toString());

    patchJson(
        "/api/production-jobs/" + productionJobId + "/start",
        Map.of(),
        basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));

    var markReadyResponse =
        patchJson(
            "/api/orders/" + orderId + "/mark-ready",
            Map.of(),
            basicAuthorization(SALES_EMAIL, SALES_PASSWORD));
    assertThat(markReadyResponse.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());

    var deliverResponse =
        patchJson(
            "/api/orders/" + orderId + "/deliver",
            Map.of(),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(deliverResponse.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
  }

  @Test
  void shouldCreateReceivablesAndRegisterPaymentsViaHttpWhenAuthenticatedAsFinance()
      throws Exception {
    insertFinanceUser();

    var customerId = UUID.randomUUID();
    insertCustomer(customerId);

    var createQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "description",
                            "Pedido financeiro",
                            "quantity",
                            2,
                            "unitPrice",
                            50.00,
                            "discountAmount",
                            0.00))),
            basicAuthorization());
    var quoteId = UUID.fromString(readBody(createQuoteResponse).get("id").toString());

    postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
    postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());

    var convertResponse =
        postJson(
            "/api/quotes/" + quoteId + "/convert-to-order",
            Map.of("paymentTerms", "boleto"),
            basicAuthorization());
    var orderId = UUID.fromString(readBody(convertResponse).get("id").toString());

    patchJson("/api/orders/" + orderId + "/approve", Map.of(), basicAuthorization());

    var createReceivablesResponse =
        postJson(
            "/api/receivables",
            Map.of(
                "orderId",
                orderId,
                "issueDate",
                "2026-04-10",
                "installments",
                java.util.List.of(
                    Map.of("installmentNumber", 1, "dueDate", "2026-04-20", "amount", 100.00)),
                "notes",
                "Gerado para o pedido"),
            basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));

    assertThat(createReceivablesResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var receivables = readListBody(createReceivablesResponse);
    assertThat(receivables).hasSize(1);
    var receivableId = UUID.fromString(receivables.getFirst().get("id").toString());
    assertThat(receivables.getFirst().get("status")).isEqualTo("PENDING");

    var partialPaymentResponse =
        patchJson(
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
    assertThat(new BigDecimal(partialReceivable.get("paidAmount").toString()))
        .isEqualByComparingTo("40.00");
    assertThat(new BigDecimal(partialReceivable.get("outstandingAmount").toString()))
        .isEqualByComparingTo("60.00");

    var fullPaymentResponse =
        patchJson(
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
    assertThat(new BigDecimal(paidReceivable.get("paidAmount").toString()))
        .isEqualByComparingTo("100.00");
    assertThat(new BigDecimal(paidReceivable.get("outstandingAmount").toString()))
        .isEqualByComparingTo("0.00");

    var listReceivablesResponse =
        getJson(
            "/api/receivables?orderId=" + orderId,
            basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));
    assertThat(listReceivablesResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var persistedReceivables = readListBody(listReceivablesResponse);
    assertThat(persistedReceivables).hasSize(1);
    assertThat(persistedReceivables.getFirst().get("status")).isEqualTo("PAID");
  }

  @Test
  void shouldExecuteEndToEndCommercialProductionAndFinanceFlowViaHttp() throws Exception {
    insertProductionUser();
    insertFinanceUser();

    var createCustomerResponse =
        postJson(
            "/api/customers",
            Map.of(
                "type", "COMPANY",
                "name", "Cliente Fluxo Completo",
                "tradeName", "Fluxo Completo",
                "document", "55667788000199"),
            basicAuthorization());
    assertThat(createCustomerResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var customerId = UUID.fromString(readBody(createCustomerResponse).get("id").toString());

    var createCatalogItemResponse =
        postJson(
            "/api/catalog-items",
            Map.of(
                "type", "PRODUCT",
                "sku", "KIT-FLUXO",
                "name", "Kit Fluxo Completo",
                "description", "Produto para validacao ponta a ponta",
                "unit", "UNIT",
                "basePrice", 120.00,
                "productionLeadDays", 2),
            basicAuthorization());
    assertThat(createCatalogItemResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var catalogItemId = UUID.fromString(readBody(createCatalogItemResponse).get("id").toString());

    var createMaterialResponse =
        postJson(
            "/api/materials",
            Map.of(
                "sku", "MAT-FLUXO",
                "name", "Material Fluxo Completo",
                "unit", "SHEET",
                "minimumStock", 5.000,
                "averageCost", 3.50),
            basicAuthorization());
    assertThat(createMaterialResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var materialId = UUID.fromString(readBody(createMaterialResponse).get("id").toString());

    var stockEntryResponse =
        postJson(
            "/api/materials/" + materialId + "/movements",
            Map.of(
                "type",
                "IN",
                "quantity",
                20.000,
                "unitCost",
                3.50,
                "notes",
                "Estoque inicial do fluxo"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(stockEntryResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());

    var attachMaterialResponse =
        postJson(
            "/api/catalog-items/" + catalogItemId + "/materials",
            Map.of("materialId", materialId, "defaultQuantity", 2.000),
            basicAuthorization());
    assertThat(attachMaterialResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());

    var createQuoteResponse =
        postJson(
            "/api/quotes",
            Map.of(
                "customerId", customerId,
                "createdBy", ADMIN_USER_ID,
                "items",
                    java.util.List.of(
                        Map.of(
                            "catalogItemId",
                            catalogItemId,
                            "quantity",
                            3,
                            "discountAmount",
                            0.00))),
            basicAuthorization());
    assertThat(createQuoteResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var quoteId = UUID.fromString(readBody(createQuoteResponse).get("id").toString());

    var sendResponse = postJson("/api/quotes/" + quoteId + "/send", Map.of(), basicAuthorization());
    assertThat(sendResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(sendResponse).get("status")).isEqualTo("SENT");

    var approveResponse =
        postJson("/api/quotes/" + quoteId + "/approve", Map.of(), basicAuthorization());
    assertThat(approveResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(approveResponse).get("status")).isEqualTo("APPROVED");

    var convertResponse =
        postJson(
            "/api/quotes/" + quoteId + "/convert-to-order",
            Map.of(
                "dueDate", "2026-04-30",
                "paymentTerms", "30 dias"),
            basicAuthorization());
    assertThat(convertResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var orderId = UUID.fromString(readBody(convertResponse).get("id").toString());

    var orderResponse = getJson("/api/orders/" + orderId, basicAuthorization());
    assertThat(orderResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var persistedOrder = readBody(orderResponse);
    assertThat(persistedOrder.get("quoteId").toString()).isEqualTo(quoteId.toString());
    assertThat(persistedOrder.get("status")).isEqualTo("DRAFT");

    var approveOrderResponse =
        patchJson("/api/orders/" + orderId + "/approve", Map.of(), basicAuthorization());
    assertThat(approveOrderResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(approveOrderResponse).get("status")).isEqualTo("APPROVED");

    var createProductionJobResponse =
        postJson(
            "/api/production-jobs",
            Map.of("orderId", orderId, "notes", "Fluxo completo"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(createProductionJobResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var productionJob = readBody(createProductionJobResponse);
    var productionJobId = UUID.fromString(productionJob.get("id").toString());
    var productionJobItemId =
        UUID.fromString(
            ((java.util.List<Map<String, Object>>) productionJob.get("items"))
                .getFirst()
                .get("id")
                .toString());

    var startProductionResponse =
        patchJson(
            "/api/production-jobs/" + productionJobId + "/start",
            Map.of(),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(startProductionResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(startProductionResponse).get("status")).isEqualTo("STARTED");

    var progressResponse =
        postJson(
            "/api/production-jobs/" + productionJobId + "/progress",
            Map.of(
                "productionJobItemId",
                productionJobItemId,
                "quantity",
                3.000,
                "notes",
                "Conclusao total"),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(progressResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var progressedJob = readBody(progressResponse);
    assertThat(progressedJob.get("status")).isEqualTo("STARTED");
    var progressedItem =
        ((java.util.List<Map<String, Object>>) progressedJob.get("items")).getFirst();
    assertThat(progressedItem.get("status")).isEqualTo("DONE");
    assertThat(new BigDecimal(progressedItem.get("quantityDone").toString()))
        .isEqualByComparingTo("3.000");

    var finishProductionResponse =
        patchJson(
            "/api/production-jobs/" + productionJobId + "/finish",
            Map.of(),
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(finishProductionResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(finishProductionResponse).get("status")).isEqualTo("FINISHED");

    var markReadyResponse =
        patchJson("/api/orders/" + orderId + "/mark-ready", Map.of(), basicAuthorization());
    assertThat(markReadyResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(markReadyResponse).get("status")).isEqualTo("READY");

    var materialResponse =
        getJson(
            "/api/materials/" + materialId,
            basicAuthorization(PRODUCTION_EMAIL, PRODUCTION_PASSWORD));
    assertThat(materialResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(new BigDecimal(readBody(materialResponse).get("currentStock").toString()))
        .isEqualByComparingTo("14.000");

    var createReceivablesResponse =
        postJson(
            "/api/receivables",
            Map.of(
                "orderId",
                orderId,
                "issueDate",
                "2026-04-10",
                "installments",
                java.util.List.of(
                    Map.of("installmentNumber", 1, "dueDate", "2026-04-20", "amount", 360.00)),
                "notes",
                "Fluxo completo"),
            basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));
    assertThat(createReceivablesResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
    var receivableId =
        UUID.fromString(readListBody(createReceivablesResponse).getFirst().get("id").toString());

    var partialPaymentResponse =
        patchJson(
            "/api/receivables/" + receivableId + "/register-payment",
            Map.of(
                "paidAt", "2026-04-11T09:00:00Z",
                "amountPaid", 100.00,
                "paymentMethod", "PIX",
                "notes", "Entrada do fluxo"),
            basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));
    assertThat(partialPaymentResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    assertThat(readBody(partialPaymentResponse).get("status")).isEqualTo("PARTIALLY_PAID");

    var fullPaymentResponse =
        patchJson(
            "/api/receivables/" + receivableId + "/register-payment",
            Map.of(
                "paidAt", "2026-04-12T16:30:00Z",
                "amountPaid", 260.00,
                "paymentMethod", "PIX",
                "notes", "Quitacao do fluxo"),
            basicAuthorization(FINANCE_EMAIL, FINANCE_PASSWORD));
    assertThat(fullPaymentResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
    var paidReceivable = readBody(fullPaymentResponse);
    assertThat(paidReceivable.get("status")).isEqualTo("PAID");
    assertThat(new BigDecimal(paidReceivable.get("outstandingAmount").toString()))
        .isEqualByComparingTo("0.00");
  }

  @Test
  void shouldRejectReceivableAccessForSalesProfile() throws Exception {
    insertSalesUser();

    var response = getJson("/api/receivables", basicAuthorization(SALES_EMAIL, SALES_PASSWORD));

    assertThat(response.statusCode()).isEqualTo(HttpStatus.FORBIDDEN.value());
  }

  private HttpResponse<String> postJson(String path, Object body, String authorizationHeader)
      throws Exception {
    var builder = HttpRequest.newBuilder(baseUri(path)).header("Content-Type", "application/json");
    if (authorizationHeader != null) {
      builder.header(AUTHORIZATION, authorizationHeader);
    }
    var request =
        builder
            .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
            .build();
    return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private HttpResponse<String> getJson(String location, String authorizationHeader)
      throws Exception {
    var builder = HttpRequest.newBuilder(resolveUri(location)).header("Accept", "application/json");
    if (authorizationHeader != null) {
      builder.header(AUTHORIZATION, authorizationHeader);
    }
    var request = builder.GET().build();
    return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private HttpResponse<String> putJson(String path, Object body, String authorizationHeader)
      throws Exception {
    var builder = HttpRequest.newBuilder(baseUri(path)).header("Content-Type", "application/json");
    if (authorizationHeader != null) {
      builder.header(AUTHORIZATION, authorizationHeader);
    }
    var request =
        builder
            .PUT(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
            .build();
    return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private HttpResponse<String> patchJson(String path, Object body, String authorizationHeader)
      throws Exception {
    var builder = HttpRequest.newBuilder(baseUri(path)).header("Content-Type", "application/json");
    if (authorizationHeader != null) {
      builder.header(AUTHORIZATION, authorizationHeader);
    }
    var request =
        builder
            .method(
                "PATCH", HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
            .build();
    return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private HttpResponse<String> deleteJson(String path, String authorizationHeader)
      throws Exception {
    var builder = HttpRequest.newBuilder(baseUri(path));
    if (authorizationHeader != null) {
      builder.header(AUTHORIZATION, authorizationHeader);
    }
    var request = builder.DELETE().build();
    return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private Map<String, Object> readBody(HttpResponse<String> response) throws Exception {
    return objectMapper.readValue(response.body(), new TypeReference<>() {});
  }

  private java.util.List<Map<String, Object>> readListBody(HttpResponse<String> response)
      throws Exception {
    return objectMapper.readValue(response.body(), new TypeReference<>() {});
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
    return BASIC_PREFIX
        + Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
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
