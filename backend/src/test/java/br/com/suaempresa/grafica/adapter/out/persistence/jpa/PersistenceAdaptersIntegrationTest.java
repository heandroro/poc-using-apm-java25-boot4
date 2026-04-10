package br.com.suaempresa.grafica.adapter.out.persistence.jpa;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.suaempresa.grafica.adapter.out.persistence.jpa.customer.CustomerJpaRepositoryAdapter;
import br.com.suaempresa.grafica.adapter.out.persistence.jpa.order.OrderJpaRepositoryAdapter;
import br.com.suaempresa.grafica.adapter.out.persistence.jpa.quote.QuoteJpaRepositoryAdapter;
import br.com.suaempresa.grafica.GraficaApplication;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.quote.model.QuoteStatus;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = GraficaApplication.class)
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("integration-test")
@Import(PersistenceAdaptersIntegrationTest.PersistenceTestConfig.class)
class PersistenceAdaptersIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.4");

    @Autowired
    private CustomerJpaRepositoryAdapter customerRepository;

    @Autowired
    private QuoteJpaRepositoryAdapter quoteRepository;

    @Autowired
    private OrderJpaRepositoryAdapter orderRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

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
    void should_persist_customer_when_saving_through_adapter() {
        var now = OffsetDateTime.parse("2026-04-10T20:10:00Z");
        var customer = Customer.create(
                UUID.randomUUID(),
                CustomerType.COMPANY,
                "Grafica Beta",
                "Beta",
                new DocumentNumber("12345678000199"),
                now);

        var saved = customerRepository.save(customer);
        var loaded = customerRepository.findByDocumentNumber(new DocumentNumber("12345678000199"));

        assertThat(saved.id()).isEqualTo(customer.id());
        assertThat(loaded).isPresent();
        assertThat(loaded.orElseThrow().name()).isEqualTo("Grafica Beta");
        assertThat(loaded.orElseThrow().active()).isTrue();
    }

    @Test
    void should_load_quote_and_save_order_when_entities_exist_in_database() {
        var userId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var quoteId = UUID.randomUUID();
        var quoteItemId = UUID.randomUUID();

        insertUser(userId);
        insertCustomer(customerId);
        insertQuote(userId, customerId, quoteId);
        insertQuoteItem(quoteId, quoteItemId);

        var quote = quoteRepository.findById(quoteId).orElseThrow();
        var order = Order.createFromApprovedQuote(quote, LocalDate.of(2026, 4, 30), "50/50", OffsetDateTime.parse("2026-04-10T20:20:00Z"));

        orderRepository.save(order);
        var persisted = orderRepository.findByQuoteId(quoteId);

        assertThat(quote.status()).isEqualTo(QuoteStatus.APPROVED);
        assertThat(persisted).isPresent();
        assertThat(persisted.orElseThrow().customerId()).isEqualTo(customerId);
        assertThat(persisted.orElseThrow().items()).hasSize(1);
        assertThat(persisted.orElseThrow().totalAmount().amount()).hasToString("100.00");
    }

    private void insertUser(UUID userId) {
        jdbcTemplate.update(
                """
                insert into users (id, name, email, password_hash, active, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?)
                """,
                userId,
                "Admin",
                "admin@example.com",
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
                "Grafica Gamma",
                "Gamma",
                "99887766000155",
                true,
                OffsetDateTime.parse("2026-04-10T20:00:00Z"),
                OffsetDateTime.parse("2026-04-10T20:00:00Z"));
    }

    private void insertQuote(UUID userId, UUID customerId, UUID quoteId) {
        jdbcTemplate.update(
                """
                insert into quotes (id, customer_id, status, valid_until, subtotal, discount_amount, total_amount, notes, created_by, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                quoteId,
                customerId,
                "APPROVED",
                LocalDate.of(2026, 4, 20),
                new BigDecimal("100.00"),
                new BigDecimal("0.00"),
                new BigDecimal("100.00"),
                "Quote ready for conversion",
                userId,
                OffsetDateTime.parse("2026-04-10T20:00:00Z"),
                OffsetDateTime.parse("2026-04-10T20:00:00Z"));
    }

    private void insertQuoteItem(UUID quoteId, UUID quoteItemId) {
        jdbcTemplate.update(
                """
                insert into quote_items (id, quote_id, description, quantity, unit_price, discount_amount, total_amount, notes)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                quoteItemId,
                quoteId,
                "Cartao de visita",
                new BigDecimal("10"),
                new BigDecimal("10.00"),
                new BigDecimal("0.00"),
                new BigDecimal("100.00"),
                "Produto padrao");
    }

    @TestConfiguration
    static class PersistenceTestConfig {

        @Bean
        CustomerJpaRepositoryAdapter customerJpaRepositoryAdapter(
                br.com.suaempresa.grafica.adapter.out.persistence.jpa.customer.SpringDataCustomerJpaRepository repository) {
            return new CustomerJpaRepositoryAdapter(repository);
        }

        @Bean
        QuoteJpaRepositoryAdapter quoteJpaRepositoryAdapter(
                br.com.suaempresa.grafica.adapter.out.persistence.jpa.quote.SpringDataQuoteJpaRepository repository) {
            return new QuoteJpaRepositoryAdapter(repository);
        }

        @Bean
        OrderJpaRepositoryAdapter orderJpaRepositoryAdapter(
                br.com.suaempresa.grafica.adapter.out.persistence.jpa.order.SpringDataOrderJpaRepository repository) {
            return new OrderJpaRepositoryAdapter(repository);
        }
    }
}