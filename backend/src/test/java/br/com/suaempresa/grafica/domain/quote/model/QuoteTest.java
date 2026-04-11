package br.com.suaempresa.grafica.domain.quote.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class QuoteTest {

    private static final UUID ID = UUID.randomUUID();
    private static final UUID CUSTOMER_ID = UUID.randomUUID();
    private static final UUID CREATED_BY = UUID.randomUUID();
    private static final OffsetDateTime NOW = OffsetDateTime.now();

    private List<QuoteItem> singleItem() {
        return List.of(new QuoteItem(
                UUID.randomUUID(), UUID.randomUUID(), "Cartão de Visita",
                100, Money.of("1.50"), Money.zero()));
    }

    private Quote draftQuote() {
        return Quote.create(ID, CUSTOMER_ID, CREATED_BY, singleItem(), NOW);
    }

    private Quote sentQuote() {
        var quote = draftQuote();
        quote.send(NOW.plusMinutes(1));
        return quote;
    }

    @Nested
    class WhenCreating {

        @Test
        void should_create_draft_quote_when_valid_data() {
            var quote = draftQuote();

            assertThat(quote.id()).isEqualTo(ID);
            assertThat(quote.customerId()).isEqualTo(CUSTOMER_ID);
            assertThat(quote.createdBy()).isEqualTo(CREATED_BY);
            assertThat(quote.status()).isEqualTo(QuoteStatus.DRAFT);
            assertThat(quote.items()).hasSize(1);
        }

        @Test
        void should_throw_when_items_are_empty() {
            assertThatThrownBy(() -> Quote.create(ID, CUSTOMER_ID, CREATED_BY, List.of(), NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("quote must contain at least one item");
        }

        @Test
        void should_throw_when_items_are_null() {
            assertThatThrownBy(() -> Quote.create(ID, CUSTOMER_ID, CREATED_BY, null, NOW))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class WhenSending {

        @Test
        void should_transition_to_sent_when_draft() {
            var quote = draftQuote();
            var later = NOW.plusMinutes(5);

            quote.send(later);

            assertThat(quote.status()).isEqualTo(QuoteStatus.SENT);
            assertThat(quote.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_draft() {
            var quote = sentQuote();

            assertThatThrownBy(() -> quote.send(NOW.plusMinutes(2)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only draft quotes can be sent");
        }
    }

    @Nested
    class WhenApproving {

        @Test
        void should_transition_to_approved_when_sent() {
            var quote = sentQuote();
            var later = NOW.plusMinutes(10);

            quote.approve(later);

            assertThat(quote.status()).isEqualTo(QuoteStatus.APPROVED);
            assertThat(quote.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_sent() {
            var quote = draftQuote();

            assertThatThrownBy(() -> quote.approve(NOW.plusMinutes(1)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only sent quotes can be approved");
        }
    }

    @Nested
    class WhenRejecting {

        @Test
        void should_transition_to_rejected_when_sent() {
            var quote = sentQuote();
            var later = NOW.plusMinutes(10);

            quote.reject(later);

            assertThat(quote.status()).isEqualTo(QuoteStatus.REJECTED);
            assertThat(quote.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_sent() {
            var quote = draftQuote();

            assertThatThrownBy(() -> quote.reject(NOW.plusMinutes(1)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only sent quotes can be rejected");
        }
    }

    @Nested
    class WhenExpiring {

        @Test
        void should_transition_to_expired_when_sent() {
            var quote = sentQuote();
            var later = NOW.plusMinutes(10);

            quote.expire(later);

            assertThat(quote.status()).isEqualTo(QuoteStatus.EXPIRED);
            assertThat(quote.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_sent() {
            var quote = draftQuote();

            assertThatThrownBy(() -> quote.expire(NOW.plusMinutes(1)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only sent quotes can be expired");
        }
    }

    @Nested
    class WhenUpdating {

        @Test
        void should_update_items_when_draft() {
            var quote = draftQuote();
            var newItems = List.of(new QuoteItem(
                    UUID.randomUUID(), UUID.randomUUID(), "Banner",
                    5, Money.of("50.00"), Money.zero()));
            var later = NOW.plusMinutes(5);

            var updated = quote.update(CUSTOMER_ID, newItems, later);

            assertThat(updated.items()).hasSize(1);
            assertThat(updated.items().getFirst().description()).isEqualTo("Banner");
            assertThat(updated.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_draft() {
            var quote = sentQuote();

            assertThatThrownBy(() -> quote.update(CUSTOMER_ID, singleItem(), NOW.plusMinutes(5)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only draft quotes can be updated");
        }

        @Test
        void should_throw_when_empty_items_on_update() {
            var quote = draftQuote();

            assertThatThrownBy(() -> quote.update(CUSTOMER_ID, List.of(), NOW.plusMinutes(5)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("quote must contain at least one item");
        }
    }

    @Nested
    class WhenCalculatingTotal {

        @Test
        void should_sum_all_items_total_amounts() {
            var items = List.of(
                    new QuoteItem(UUID.randomUUID(), UUID.randomUUID(), "Item A",
                            2, Money.of("10.00"), Money.zero()),
                    new QuoteItem(UUID.randomUUID(), UUID.randomUUID(), "Item B",
                            3, Money.of("5.00"), Money.of("2.00")));
            var quote = Quote.create(UUID.randomUUID(), CUSTOMER_ID, CREATED_BY, items, NOW);

            // Item A: 10.00 * 2 - 0 = 20.00
            // Item B: 5.00 * 3 - 2.00 = 13.00
            assertThat(quote.totalAmount()).isEqualTo(Money.of("33.00"));
        }
    }
}
