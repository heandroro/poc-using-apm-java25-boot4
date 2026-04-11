package br.com.suaempresa.grafica.domain.finance.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ReceivableTest {

    private static final UUID ID = UUID.randomUUID();
    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final OffsetDateTime NOW = OffsetDateTime.now();
    private static final LocalDate ISSUE_DATE = LocalDate.now();
    private static final LocalDate DUE_DATE = ISSUE_DATE.plusDays(30);

    private Receivable pendingReceivable() {
        return Receivable.create(ID, ORDER_ID, 1, ISSUE_DATE, DUE_DATE, Money.of("100.00"), "Parcela 1", NOW);
    }

    @Nested
    class WhenCreating {

        @Test
        void should_create_pending_receivable_when_valid_data() {
            var receivable = pendingReceivable();

            assertThat(receivable.id()).isEqualTo(ID);
            assertThat(receivable.orderId()).isEqualTo(ORDER_ID);
            assertThat(receivable.installmentNumber()).isEqualTo(1);
            assertThat(receivable.status()).isEqualTo(ReceivableStatus.PENDING);
            assertThat(receivable.amount()).isEqualTo(Money.of("100.00"));
            assertThat(receivable.paidAmount()).isEqualTo(Money.zero());
            assertThat(receivable.paidAt()).isNull();
            assertThat(receivable.paymentMethod()).isNull();
        }

        @Test
        void should_throw_when_installment_number_is_zero() {
            assertThatThrownBy(() -> Receivable.create(
                    ID, ORDER_ID, 0, ISSUE_DATE, DUE_DATE, Money.of("100.00"), null, NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("installmentNumber must be greater than zero");
        }

        @Test
        void should_throw_when_installment_number_is_negative() {
            assertThatThrownBy(() -> Receivable.create(
                    ID, ORDER_ID, -1, ISSUE_DATE, DUE_DATE, Money.of("100.00"), null, NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("installmentNumber must be greater than zero");
        }

        @Test
        void should_throw_when_due_date_is_before_issue_date() {
            assertThatThrownBy(() -> Receivable.create(
                    ID, ORDER_ID, 1, ISSUE_DATE, ISSUE_DATE.minusDays(1), Money.of("100.00"), null, NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("dueDate must not be before issueDate");
        }

        @Test
        void should_normalize_blank_notes_to_null() {
            var receivable = Receivable.create(ID, ORDER_ID, 1, ISSUE_DATE, DUE_DATE, Money.of("50.00"), "  ", NOW);
            assertThat(receivable.notes()).isNull();
        }
    }

    @Nested
    class WhenRegisteringPayment {

        @Test
        void should_transition_to_paid_when_full_payment() {
            var receivable = pendingReceivable();
            var paymentTime = NOW.plusDays(1);

            var paid = receivable.registerPayment(
                    Money.of("100.00"), paymentTime, "PIX", "Pago via PIX", NOW.plusDays(1));

            assertThat(paid.status()).isEqualTo(ReceivableStatus.PAID);
            assertThat(paid.paidAmount()).isEqualTo(Money.of("100.00"));
            assertThat(paid.paidAt()).isEqualTo(paymentTime);
            assertThat(paid.paymentMethod()).isEqualTo("PIX");
        }

        @Test
        void should_transition_to_partially_paid_when_partial_payment() {
            var receivable = pendingReceivable();

            var partial = receivable.registerPayment(
                    Money.of("40.00"), NOW.plusDays(1), "Boleto", null, NOW.plusDays(1));

            assertThat(partial.status()).isEqualTo(ReceivableStatus.PARTIALLY_PAID);
            assertThat(partial.paidAmount()).isEqualTo(Money.of("40.00"));
            assertThat(partial.outstandingAmount()).isEqualTo(Money.of("60.00"));
        }

        @Test
        void should_allow_second_payment_to_complete() {
            var receivable = pendingReceivable();
            var partial = receivable.registerPayment(
                    Money.of("60.00"), NOW.plusDays(1), "Boleto", null, NOW.plusDays(1));

            var paid = partial.registerPayment(
                    Money.of("40.00"), NOW.plusDays(2), "PIX", null, NOW.plusDays(2));

            assertThat(paid.status()).isEqualTo(ReceivableStatus.PAID);
            assertThat(paid.paidAmount()).isEqualTo(Money.of("100.00"));
        }

        @Test
        void should_throw_when_payment_exceeds_amount() {
            var receivable = pendingReceivable();

            assertThatThrownBy(() -> receivable.registerPayment(
                    Money.of("150.00"), NOW.plusDays(1), "PIX", null, NOW.plusDays(1)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("payment exceeds receivable amount");
        }

        @Test
        void should_throw_when_payment_is_not_positive() {
            var receivable = pendingReceivable();

            assertThatThrownBy(() -> receivable.registerPayment(
                    Money.zero(), NOW.plusDays(1), "PIX", null, NOW.plusDays(1)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("payment must be greater than zero");
        }

        @Test
        void should_throw_when_already_paid() {
            var receivable = pendingReceivable();
            var paid = receivable.registerPayment(
                    Money.of("100.00"), NOW.plusDays(1), "PIX", null, NOW.plusDays(1));

            assertThatThrownBy(() -> paid.registerPayment(
                    Money.of("10.00"), NOW.plusDays(2), "PIX", null, NOW.plusDays(2)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("receivable cannot receive payment in current status");
        }
    }

    @Nested
    class WhenCancelling {

        @Test
        void should_cancel_pending_receivable() {
            var receivable = pendingReceivable();

            var cancelled = receivable.cancel(NOW.plusDays(1));

            assertThat(cancelled.status()).isEqualTo(ReceivableStatus.CANCELLED);
        }

        @Test
        void should_throw_when_cancelling_non_pending() {
            var receivable = pendingReceivable();
            var partial = receivable.registerPayment(
                    Money.of("30.00"), NOW.plusDays(1), "Boleto", null, NOW.plusDays(1));

            assertThatThrownBy(() -> partial.cancel(NOW.plusDays(2)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only pending receivables can be cancelled");
        }
    }

    @Nested
    class WhenCalculatingOutstanding {

        @Test
        void should_return_full_amount_when_no_payment() {
            var receivable = pendingReceivable();
            assertThat(receivable.outstandingAmount()).isEqualTo(Money.of("100.00"));
        }
    }

    @Nested
    class WhenRestoring {

        @Test
        void should_restore_with_all_fields() {
            var paidAt = NOW.plusDays(1);
            var receivable = Receivable.restore(
                    ID, ORDER_ID, 2, ReceivableStatus.PAID, ISSUE_DATE, DUE_DATE,
                    paidAt, Money.of("200.00"), Money.of("200.00"), "PIX", "Pago",
                    NOW, NOW.plusDays(1));

            assertThat(receivable.installmentNumber()).isEqualTo(2);
            assertThat(receivable.status()).isEqualTo(ReceivableStatus.PAID);
            assertThat(receivable.paidAt()).isEqualTo(paidAt);
        }
    }
}
