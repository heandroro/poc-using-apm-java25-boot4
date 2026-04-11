package br.com.suaempresa.grafica.domain.customer.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CustomerTest {

    private static final OffsetDateTime NOW = OffsetDateTime.now();

    @Nested
    class WhenCreating {

        @Test
        void should_create_active_customer_when_valid_data() {
            var customer = Customer.create(UUID.randomUUID(), CustomerType.COMPANY,
                    "Grafica Alpha", "Alpha", new DocumentNumber("12345678000199"), NOW);

            assertThat(customer.name()).isEqualTo("Grafica Alpha");
            assertThat(customer.type()).isEqualTo(CustomerType.COMPANY);
            assertThat(customer.active()).isTrue();
        }

        @Test
        void should_throw_exception_when_name_is_blank() {
            assertThatThrownBy(() -> Customer.create(UUID.randomUUID(), CustomerType.PERSON,
                    "  ", null, null, NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("name must not be blank");
        }

        @Test
        void should_normalize_trade_name_when_value_has_whitespace() {
            var customer = Customer.create(UUID.randomUUID(), CustomerType.COMPANY,
                    "Empresa", "  Alpha  ", null, NOW);

            assertThat(customer.tradeName()).hasValue("Alpha");
        }

        @Test
        void should_return_empty_optional_when_trade_name_is_null() {
            var customer = Customer.create(UUID.randomUUID(), CustomerType.PERSON,
                    "Joao", null, null, NOW);

            assertThat(customer.tradeName()).isEmpty();
        }

        @Test
        void should_return_empty_optional_when_document_number_is_null() {
            var customer = Customer.create(UUID.randomUUID(), CustomerType.PERSON,
                    "Maria", null, null, NOW);

            assertThat(customer.documentNumber()).isEmpty();
        }
    }

    @Nested
    class WhenRestoring {

        @Test
        void should_restore_customer_when_all_fields_provided() {
            var id = UUID.randomUUID();
            var customer = Customer.restore(id, CustomerType.COMPANY, "Empresa",
                    "Trade", new DocumentNumber("12345678000199"), false, NOW, NOW);

            assertThat(customer.id()).isEqualTo(id);
            assertThat(customer.active()).isFalse();
        }
    }

    @Nested
    class WhenUpdating {

        @Test
        void should_update_customer_when_valid_data() {
            var customer = Customer.create(UUID.randomUUID(), CustomerType.COMPANY,
                    "Original", null, null, NOW);

            var updated = customer.update(CustomerType.PERSON, "Updated", "New Trade", null, NOW);

            assertThat(updated.name()).isEqualTo("Updated");
            assertThat(updated.type()).isEqualTo(CustomerType.PERSON);
        }
    }

    @Nested
    class WhenTogglingActive {

        @Test
        void should_deactivate_customer_when_currently_active() {
            var customer = Customer.create(UUID.randomUUID(), CustomerType.COMPANY,
                    "Active Customer", null, null, NOW);

            customer.deactivate(NOW);

            assertThat(customer.active()).isFalse();
        }

        @Test
        void should_throw_exception_when_deactivating_inactive_customer() {
            var customer = Customer.restore(UUID.randomUUID(), CustomerType.COMPANY,
                    "Inactive", null, null, false, NOW, NOW);

            assertThatThrownBy(() -> customer.deactivate(NOW))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("customer is already inactive");
        }

        @Test
        void should_activate_customer_when_currently_inactive() {
            var customer = Customer.restore(UUID.randomUUID(), CustomerType.COMPANY,
                    "Inactive", null, null, false, NOW, NOW);

            customer.activate(NOW);

            assertThat(customer.active()).isTrue();
        }

        @Test
        void should_throw_exception_when_activating_active_customer() {
            var customer = Customer.create(UUID.randomUUID(), CustomerType.COMPANY,
                    "Active", null, null, NOW);

            assertThatThrownBy(() -> customer.activate(NOW))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("customer is already active");
        }
    }
}
