package br.com.suaempresa.grafica.domain.order.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class OrderTest {

    private static final UUID CUSTOMER_ID = UUID.randomUUID();
    private static final UUID CREATED_BY = UUID.randomUUID();
    private static final OffsetDateTime NOW = OffsetDateTime.now();
    private static final LocalDate DUE_DATE = LocalDate.now().plusDays(30);

    private List<OrderItem> singleItem() {
        return List.of(new OrderItem(
                UUID.randomUUID(), UUID.randomUUID(), "Cartão de Visita",
                100, Money.of("1.50"), Money.zero()));
    }

    private Order draftOrder() {
        return Order.createDirect(CUSTOMER_ID, CREATED_BY, DUE_DATE, "30 dias", singleItem(), NOW);
    }

    private Order approvedOrder() {
        var order = draftOrder();
        order.approve(NOW.plusMinutes(1));
        return order;
    }

    private Order inProductionOrder() {
        var order = approvedOrder();
        order.startProduction(NOW.plusMinutes(2));
        return order;
    }

    private Order readyOrder() {
        var order = inProductionOrder();
        order.markReady(NOW.plusMinutes(3));
        return order;
    }

    private Quote approvedQuote() {
        var items = List.of(new QuoteItem(
                UUID.randomUUID(), UUID.randomUUID(), "Cartão de Visita",
                100, Money.of("1.50"), Money.zero()));
        var quote = Quote.create(UUID.randomUUID(), CUSTOMER_ID, CREATED_BY, items, NOW);
        quote.send(NOW.plusMinutes(1));
        quote.approve(NOW.plusMinutes(2));
        return quote;
    }

    @Nested
    class WhenCreatingDirect {

        @Test
        void should_create_draft_order_when_valid_data() {
            var order = draftOrder();

            assertThat(order.customerId()).isEqualTo(CUSTOMER_ID);
            assertThat(order.createdBy()).isEqualTo(CREATED_BY);
            assertThat(order.status()).isEqualTo(OrderStatus.DRAFT);
            assertThat(order.dueDate()).isEqualTo(DUE_DATE);
            assertThat(order.paymentTerms()).isEqualTo("30 dias");
            assertThat(order.items()).hasSize(1);
            assertThat(order.quoteId()).isNull();
        }

        @Test
        void should_throw_when_items_are_empty() {
            assertThatThrownBy(() -> Order.createDirect(
                    CUSTOMER_ID, CREATED_BY, DUE_DATE, "30 dias", List.of(), NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("order must contain at least one item");
        }

        @Test
        void should_throw_when_items_are_null() {
            assertThatThrownBy(() -> Order.createDirect(
                    CUSTOMER_ID, CREATED_BY, DUE_DATE, "30 dias", null, NOW))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class WhenCreatingFromQuote {

        @Test
        void should_create_from_approved_quote() {
            var quote = approvedQuote();

            var order = Order.createFromApprovedQuote(quote, DUE_DATE, "30 dias", NOW);

            assertThat(order.customerId()).isEqualTo(CUSTOMER_ID);
            assertThat(order.quoteId()).isEqualTo(quote.id());
            assertThat(order.status()).isEqualTo(OrderStatus.DRAFT);
            assertThat(order.items()).hasSize(1);
        }

        @Test
        void should_throw_when_quote_is_not_approved() {
            var items = List.of(new QuoteItem(
                    UUID.randomUUID(), UUID.randomUUID(), "Cartão",
                    10, Money.of("5.00"), Money.zero()));
            var quote = Quote.create(UUID.randomUUID(), CUSTOMER_ID, CREATED_BY, items, NOW);

            assertThatThrownBy(() -> Order.createFromApprovedQuote(quote, DUE_DATE, "30 dias", NOW))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only approved quotes can be converted to orders");
        }
    }

    @Nested
    class WhenApproving {

        @Test
        void should_transition_to_approved_when_draft() {
            var order = draftOrder();
            var later = NOW.plusMinutes(5);

            order.approve(later);

            assertThat(order.status()).isEqualTo(OrderStatus.APPROVED);
            assertThat(order.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_draft() {
            var order = approvedOrder();

            assertThatThrownBy(() -> order.approve(NOW.plusMinutes(5)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only draft orders can be approved");
        }
    }

    @Nested
    class WhenCancelling {

        @Test
        void should_cancel_draft_order() {
            var order = draftOrder();
            order.cancel(NOW.plusMinutes(1));
            assertThat(order.status()).isEqualTo(OrderStatus.CANCELLED);
        }

        @Test
        void should_cancel_approved_order() {
            var order = approvedOrder();
            order.cancel(NOW.plusMinutes(5));
            assertThat(order.status()).isEqualTo(OrderStatus.CANCELLED);
        }

        @Test
        void should_throw_when_in_production() {
            var order = inProductionOrder();

            assertThatThrownBy(() -> order.cancel(NOW.plusMinutes(5)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only draft or approved orders can be cancelled");
        }
    }

    @Nested
    class WhenStartingProduction {

        @Test
        void should_transition_to_in_production_when_approved() {
            var order = approvedOrder();
            var later = NOW.plusMinutes(10);

            order.startProduction(later);

            assertThat(order.status()).isEqualTo(OrderStatus.IN_PRODUCTION);
            assertThat(order.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_approved() {
            var order = draftOrder();

            assertThatThrownBy(() -> order.startProduction(NOW.plusMinutes(1)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only approved orders can enter production");
        }
    }

    @Nested
    class WhenMarkingReady {

        @Test
        void should_transition_to_ready_when_in_production() {
            var order = inProductionOrder();
            var later = NOW.plusMinutes(15);

            order.markReady(later);

            assertThat(order.status()).isEqualTo(OrderStatus.READY);
            assertThat(order.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_in_production() {
            var order = approvedOrder();

            assertThatThrownBy(() -> order.markReady(NOW.plusMinutes(5)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only orders in production can be marked ready");
        }
    }

    @Nested
    class WhenDelivering {

        @Test
        void should_transition_to_delivered_when_ready() {
            var order = readyOrder();
            var later = NOW.plusMinutes(20);

            order.deliver(later);

            assertThat(order.status()).isEqualTo(OrderStatus.DELIVERED);
            assertThat(order.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_ready() {
            var order = inProductionOrder();

            assertThatThrownBy(() -> order.deliver(NOW.plusMinutes(5)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only ready orders can be delivered");
        }
    }

    @Nested
    class WhenCalculatingTotal {

        @Test
        void should_sum_all_items_total_amounts() {
            var items = List.of(
                    new OrderItem(UUID.randomUUID(), UUID.randomUUID(), "Item A",
                            2, Money.of("10.00"), Money.zero()),
                    new OrderItem(UUID.randomUUID(), UUID.randomUUID(), "Item B",
                            3, Money.of("5.00"), Money.of("2.00")));
            var order = Order.createDirect(CUSTOMER_ID, CREATED_BY, DUE_DATE, "à vista", items, NOW);

            // Item A: 10.00 * 2 - 0 = 20.00; Item B: 5.00 * 3 - 2.00 = 13.00
            assertThat(order.totalAmount()).isEqualTo(Money.of("33.00"));
        }
    }

    @Nested
    class WhenRestoring {

        @Test
        void should_restore_order_with_all_fields() {
            var id = UUID.randomUUID();
            var quoteId = UUID.randomUUID();
            var createdAt = NOW.minusDays(1);
            var updatedAt = NOW;
            var items = singleItem();

            var order = Order.restore(
                    id, CUSTOMER_ID, quoteId, CREATED_BY, OrderStatus.APPROVED,
                    DUE_DATE, "30 dias", items, createdAt, updatedAt);

            assertThat(order.id()).isEqualTo(id);
            assertThat(order.quoteId()).isEqualTo(quoteId);
            assertThat(order.status()).isEqualTo(OrderStatus.APPROVED);
            assertThat(order.createdAt()).isEqualTo(createdAt);
        }
    }
}
