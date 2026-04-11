package br.com.suaempresa.grafica.domain.customer.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CustomerAddressTest {

  private static final UUID ID = UUID.randomUUID();
  private static final UUID CUSTOMER_ID = UUID.randomUUID();
  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private CustomerAddress validAddress() {
    return CustomerAddress.create(
        ID,
        CUSTOMER_ID,
        "Sede",
        "Rua A",
        "100",
        "Sala 1",
        "Centro",
        "São Paulo",
        "SP",
        "01000000",
        true,
        NOW);
  }

  @Nested
  class WhenCreating {

    @Test
    void should_create_address_when_valid_data() {
      var address = validAddress();

      assertThat(address.id()).isEqualTo(ID);
      assertThat(address.customerId()).isEqualTo(CUSTOMER_ID);
      assertThat(address.label()).isEqualTo("Sede");
      assertThat(address.street()).isEqualTo("Rua A");
      assertThat(address.number()).isEqualTo("100");
      assertThat(address.complement()).hasValue("Sala 1");
      assertThat(address.district()).isEqualTo("Centro");
      assertThat(address.city()).isEqualTo("São Paulo");
      assertThat(address.state()).isEqualTo("SP");
      assertThat(address.zipCode()).isEqualTo("01000000");
      assertThat(address.primary()).isTrue();
    }

    @Test
    void should_normalize_complement_to_empty_when_blank() {
      var address =
          CustomerAddress.create(
              ID,
              CUSTOMER_ID,
              "Sede",
              "Rua A",
              "100",
              "   ",
              "Centro",
              "São Paulo",
              "SP",
              "01000000",
              false,
              NOW);

      assertThat(address.complement()).isEmpty();
    }

    @Test
    void should_normalize_complement_to_empty_when_null() {
      var address =
          CustomerAddress.create(
              ID,
              CUSTOMER_ID,
              "Sede",
              "Rua A",
              "100",
              null,
              "Centro",
              "São Paulo",
              "SP",
              "01000000",
              false,
              NOW);

      assertThat(address.complement()).isEmpty();
    }

    @Test
    void should_throw_when_label_is_blank() {
      assertThatThrownBy(
              () ->
                  CustomerAddress.create(
                      ID,
                      CUSTOMER_ID,
                      "  ",
                      "Rua A",
                      "100",
                      null,
                      "Centro",
                      "São Paulo",
                      "SP",
                      "01000000",
                      false,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("label must not be blank");
    }

    @Test
    void should_throw_when_street_is_blank() {
      assertThatThrownBy(
              () ->
                  CustomerAddress.create(
                      ID,
                      CUSTOMER_ID,
                      "Sede",
                      " ",
                      "100",
                      null,
                      "Centro",
                      "São Paulo",
                      "SP",
                      "01000000",
                      false,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("street must not be blank");
    }

    @Test
    void should_throw_when_number_is_blank() {
      assertThatThrownBy(
              () ->
                  CustomerAddress.create(
                      ID,
                      CUSTOMER_ID,
                      "Sede",
                      "Rua A",
                      "",
                      null,
                      "Centro",
                      "São Paulo",
                      "SP",
                      "01000000",
                      false,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("number must not be blank");
    }

    @Test
    void should_throw_when_district_is_blank() {
      assertThatThrownBy(
              () ->
                  CustomerAddress.create(
                      ID,
                      CUSTOMER_ID,
                      "Sede",
                      "Rua A",
                      "100",
                      null,
                      "  ",
                      "São Paulo",
                      "SP",
                      "01000000",
                      false,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("district must not be blank");
    }

    @Test
    void should_throw_when_city_is_blank() {
      assertThatThrownBy(
              () ->
                  CustomerAddress.create(
                      ID,
                      CUSTOMER_ID,
                      "Sede",
                      "Rua A",
                      "100",
                      null,
                      "Centro",
                      "  ",
                      "SP",
                      "01000000",
                      false,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("city must not be blank");
    }

    @Test
    void should_throw_when_state_is_blank() {
      assertThatThrownBy(
              () ->
                  CustomerAddress.create(
                      ID,
                      CUSTOMER_ID,
                      "Sede",
                      "Rua A",
                      "100",
                      null,
                      "Centro",
                      "São Paulo",
                      "  ",
                      "01000000",
                      false,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("state must not be blank");
    }

    @Test
    void should_throw_when_state_has_wrong_length() {
      assertThatThrownBy(
              () ->
                  CustomerAddress.create(
                      ID,
                      CUSTOMER_ID,
                      "Sede",
                      "Rua A",
                      "100",
                      null,
                      "Centro",
                      "São Paulo",
                      "SPX",
                      "01000000",
                      false,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("state must contain exactly 2 characters");
    }

    @Test
    void should_normalize_state_to_uppercase() {
      var address =
          CustomerAddress.create(
              ID,
              CUSTOMER_ID,
              "Sede",
              "Rua A",
              "100",
              null,
              "Centro",
              "São Paulo",
              "sp",
              "01000000",
              false,
              NOW);

      assertThat(address.state()).isEqualTo("SP");
    }

    @Test
    void should_throw_when_zip_code_is_blank() {
      assertThatThrownBy(
              () ->
                  CustomerAddress.create(
                      ID,
                      CUSTOMER_ID,
                      "Sede",
                      "Rua A",
                      "100",
                      null,
                      "Centro",
                      "São Paulo",
                      "SP",
                      "  ",
                      false,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("zipCode must not be blank");
    }
  }

  @Nested
  class WhenRestoring {

    @Test
    void should_restore_address_with_all_fields() {
      var createdAt = OffsetDateTime.now().minusDays(1);
      var updatedAt = OffsetDateTime.now();
      var address =
          CustomerAddress.restore(
              ID,
              CUSTOMER_ID,
              "Sede",
              "Rua A",
              "100",
              "Sala 1",
              "Centro",
              "São Paulo",
              "SP",
              "01000000",
              true,
              createdAt,
              updatedAt);

      assertThat(address.createdAt()).isEqualTo(createdAt);
      assertThat(address.updatedAt()).isEqualTo(updatedAt);
    }
  }

  @Nested
  class WhenUpdating {

    @Test
    void should_return_new_address_with_updated_fields() {
      var address = validAddress();
      var later = NOW.plusHours(1);

      var updated =
          address.update(
              "Filial",
              "Rua B",
              "200",
              "Andar 2",
              "Jardim",
              "Campinas",
              "SP",
              "13000000",
              false,
              later);

      assertThat(updated.id()).isEqualTo(ID);
      assertThat(updated.customerId()).isEqualTo(CUSTOMER_ID);
      assertThat(updated.label()).isEqualTo("Filial");
      assertThat(updated.street()).isEqualTo("Rua B");
      assertThat(updated.number()).isEqualTo("200");
      assertThat(updated.complement()).hasValue("Andar 2");
      assertThat(updated.district()).isEqualTo("Jardim");
      assertThat(updated.city()).isEqualTo("Campinas");
      assertThat(updated.zipCode()).isEqualTo("13000000");
      assertThat(updated.primary()).isFalse();
      assertThat(updated.updatedAt()).isEqualTo(later);
    }

    @Test
    void should_validate_fields_on_update() {
      var address = validAddress();

      assertThatThrownBy(
              () ->
                  address.update(
                      "  ",
                      "Rua B",
                      "200",
                      null,
                      "Jardim",
                      "Campinas",
                      "SP",
                      "13000000",
                      false,
                      NOW.plusHours(1)))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("label must not be blank");
    }
  }
}
