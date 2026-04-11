package br.com.suaempresa.grafica.adapter.in.web.customer;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CustomerHttpResponsesTest {

  @Test
  void should_return_null_when_customer_is_null() {
    assertThat(CustomerHttpResponses.toCustomerResponse(null)).isNull();
  }

  @Test
  void should_map_customer_without_optional_fields() {
    var now = OffsetDateTime.parse("2026-04-11T12:00:00Z");
    var customer =
        Customer.create(UUID.randomUUID(), CustomerType.COMPANY, "Grafica", null, null, now);

    var response = CustomerHttpResponses.toCustomerResponse(customer);

    assertThat(response).isNotNull();
    assertThat(response.tradeName()).isNull();
    assertThat(response.document()).isNull();
  }

  @Test
  void should_map_customer_document_when_present() {
    var now = OffsetDateTime.parse("2026-04-11T12:00:00Z");
    var customer =
        Customer.create(
            UUID.randomUUID(),
            CustomerType.COMPANY,
            "Grafica",
            "GT",
            new DocumentNumber("12.345.678/0001-99"),
            now);

    var response = CustomerHttpResponses.toCustomerResponse(customer);

    assertThat(response).isNotNull();
    assertThat(response.tradeName()).isEqualTo("GT");
    assertThat(response.document()).isEqualTo("12345678000199");
  }
}
