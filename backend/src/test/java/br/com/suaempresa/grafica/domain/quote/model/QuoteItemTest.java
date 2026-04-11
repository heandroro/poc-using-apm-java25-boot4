package br.com.suaempresa.grafica.domain.quote.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.suaempresa.grafica.domain.shared.Money;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class QuoteItemTest {

  @Test
  void should_create_quote_item_when_valid_data() {
    var item =
        new QuoteItem(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "Cartao de visita",
            10,
            Money.of("5.00"),
            Money.zero());

    assertThat(item.description()).isEqualTo("Cartao de visita");
    assertThat(item.quantity()).isEqualTo(10);
  }

  @Test
  void should_throw_exception_when_description_is_blank() {
    assertThatThrownBy(
            () -> new QuoteItem(UUID.randomUUID(), null, "  ", 10, Money.of("5.00"), Money.zero()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("description must not be blank");
  }

  @Test
  void should_throw_exception_when_quantity_is_zero() {
    assertThatThrownBy(
            () -> new QuoteItem(UUID.randomUUID(), null, "Item", 0, Money.of("5.00"), Money.zero()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("quantity must be greater than zero");
  }

  @Test
  void should_throw_exception_when_quantity_is_negative() {
    assertThatThrownBy(
            () ->
                new QuoteItem(UUID.randomUUID(), null, "Item", -1, Money.of("5.00"), Money.zero()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("quantity must be greater than zero");
  }

  @Test
  void should_throw_exception_when_unit_price_is_null() {
    assertThatThrownBy(() -> new QuoteItem(UUID.randomUUID(), null, "Item", 1, null, Money.zero()))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void should_calculate_total_amount_correctly() {
    var item =
        new QuoteItem(UUID.randomUUID(), null, "Banner", 3, Money.of("10.00"), Money.of("5.00"));

    assertThat(item.totalAmount().amount()).hasToString("25.00");
  }
}
