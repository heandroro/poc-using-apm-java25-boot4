package br.com.suaempresa.grafica.domain.order.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class OrderItemTest {

    @Test
    void should_create_order_item_when_valid_data() {
        var item = new OrderItem(UUID.randomUUID(), UUID.randomUUID(), "Flyer A4", 100, Money.of("0.50"), Money.zero());

        assertThat(item.description()).isEqualTo("Flyer A4");
        assertThat(item.quantity()).isEqualTo(100);
    }

    @Test
    void should_create_order_item_from_quote_item() {
        var quoteItem = new QuoteItem(UUID.randomUUID(), UUID.randomUUID(), "Banner", 5, Money.of("20.00"), Money.of("2.00"));

        var orderItem = OrderItem.fromQuoteItem(quoteItem);

        assertThat(orderItem.description()).isEqualTo("Banner");
        assertThat(orderItem.quantity()).isEqualTo(5);
        assertThat(orderItem.unitPrice()).isEqualTo(Money.of("20.00"));
        assertThat(orderItem.discountAmount()).isEqualTo(Money.of("2.00"));
        assertThat(orderItem.catalogItemId()).isEqualTo(quoteItem.catalogItemId());
    }

    @Test
    void should_throw_exception_when_description_is_blank() {
        assertThatThrownBy(() -> new OrderItem(UUID.randomUUID(), null, "", 10, Money.of("5.00"), Money.zero()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("description must not be blank");
    }

    @Test
    void should_throw_exception_when_quantity_is_zero() {
        assertThatThrownBy(() -> new OrderItem(UUID.randomUUID(), null, "Item", 0, Money.of("5.00"), Money.zero()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("quantity must be greater than zero");
    }

    @Test
    void should_calculate_total_amount_correctly() {
        var item = new OrderItem(UUID.randomUUID(), null, "Adesivo", 4, Money.of("10.00"), Money.of("3.00"));

        assertThat(item.totalAmount().amount()).hasToString("37.00");
    }
}
