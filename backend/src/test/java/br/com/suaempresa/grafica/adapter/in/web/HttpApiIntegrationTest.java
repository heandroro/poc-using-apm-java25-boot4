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
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = GraficaApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("integration-test")
class HttpApiIntegrationTest {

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
        void should_create_and_fetch_customer_via_http() throws Exception {
                var createResponse = postJson(
                                "/api/customers",
                                Map.of(
                                                "type", "COMPANY",
                                                "name", "Grafica HTTP",
                                                "tradeName", "HTTP",
                                                "document", "12345678000199"));

                assertThat(createResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
                assertThat(createResponse.headers().firstValue("location")).isPresent();
                var createdCustomer = readBody(createResponse);
                assertThat(createdCustomer.get("name")).isEqualTo("Grafica HTTP");

                var getResponse = getJson(createResponse.headers().firstValue("location").orElseThrow());

                assertThat(getResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
                assertThat(readBody(getResponse).get("document")).isEqualTo("12345678000199");
    }

    @Test
        void should_create_and_fetch_quote_via_http() throws Exception {
        var userId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        insertUser(userId);
        insertCustomer(customerId);

                var createResponse = postJson(
                                "/api/quotes",
                Map.of(
                        "customerId", customerId,
                        "createdBy", userId,
                        "items", java.util.List.of(Map.of(
                                "description", "Cartao couchê",
                                "quantity", 2,
                                "unitPrice", 50.00,
                                                                "discountAmount", 5.00))));

                assertThat(createResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
                var createdQuote = readBody(createResponse);
                assertThat(createdQuote.get("status")).isEqualTo("DRAFT");
                assertThat(new BigDecimal(createdQuote.get("totalAmount").toString()))
                        .isEqualByComparingTo("95.00");

                var getResponse = getJson(createResponse.headers().firstValue("location").orElseThrow());

                assertThat(getResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
                var quote = readBody(getResponse);
                assertThat(quote.get("customerId").toString()).isEqualTo(customerId.toString());
                assertThat(((java.util.List<?>) quote.get("items"))).hasSize(1);
    }

        @Test
        void should_convert_approved_quote_to_order_via_http() throws Exception {
                var userId = UUID.randomUUID();
                var customerId = UUID.randomUUID();
                insertUser(userId);
                insertCustomer(customerId);

                var createQuoteResponse = postJson(
                                "/api/quotes",
                                Map.of(
                                                "customerId", customerId,
                                                "createdBy", userId,
                                                "items", java.util.List.of(Map.of(
                                                                "description", "Folder institucional",
                                                                "quantity", 4,
                                                                "unitPrice", 25.00,
                                                                "discountAmount", 0.00))));

                var quote = readBody(createQuoteResponse);
                var quoteId = UUID.fromString(quote.get("id").toString());

                var sendResponse = postJson("/api/quotes/" + quoteId + "/send", Map.of());
                assertThat(sendResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
                assertThat(readBody(sendResponse).get("status")).isEqualTo("SENT");

                var approveResponse = postJson("/api/quotes/" + quoteId + "/approve", Map.of());
                assertThat(approveResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
                assertThat(readBody(approveResponse).get("status")).isEqualTo("APPROVED");

                var convertResponse = postJson(
                                "/api/quotes/" + quoteId + "/convert-to-order",
                                Map.of(
                                                "dueDate", "2026-05-05",
                                                "paymentTerms", "50/50"));

                assertThat(convertResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
                assertThat(convertResponse.headers().firstValue("location")).isPresent();
                var order = readBody(convertResponse);
                assertThat(order.get("quoteId").toString()).isEqualTo(quoteId.toString());
                assertThat(order.get("status")).isEqualTo("DRAFT");
                assertThat(new BigDecimal(order.get("totalAmount").toString())).isEqualByComparingTo("100.00");

                var getOrderResponse = getJson(convertResponse.headers().firstValue("location").orElseThrow());
                assertThat(getOrderResponse.statusCode()).isEqualTo(HttpStatus.OK.value());
                var persistedOrder = readBody(getOrderResponse);
                assertThat(persistedOrder.get("paymentTerms")).isEqualTo("50/50");
                assertThat(((java.util.List<?>) persistedOrder.get("items"))).hasSize(1);
        }

        private HttpResponse<String> postJson(String path, Object body) throws Exception {
                var request = HttpRequest.newBuilder(baseUri(path))
                                .header("Content-Type", "application/json")
                                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                                .build();
                return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        }

        private HttpResponse<String> getJson(String location) throws Exception {
                var request = HttpRequest.newBuilder(resolveUri(location))
                                .header("Accept", "application/json")
                                .GET()
                                .build();
                return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        }

        private Map<String, Object> readBody(HttpResponse<String> response) throws Exception {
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

    private void insertUser(UUID userId) {
        jdbcTemplate.update(
                """
                insert into users (id, name, email, password_hash, active, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?)
                """,
                userId,
                "Admin API",
                "api-admin@example.com",
                "hash",
                true,
                OffsetDateTime.parse("2026-04-10T20:00:00Z"),
                OffsetDateTime.parse("2026-04-10T20:00:00Z"));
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
                OffsetDateTime.parse("2026-04-10T20:00:00Z"),
                OffsetDateTime.parse("2026-04-10T20:00:00Z"));
    }
}