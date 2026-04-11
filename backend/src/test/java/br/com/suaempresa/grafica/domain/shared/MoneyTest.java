package br.com.suaempresa.grafica.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void should_add_amounts_when_values_are_valid() {
        var result = Money.of("10.10").add(Money.of("5.15"));

        assertThat(result.amount()).hasToString("15.25");
    }

    @Test
    void should_subtract_amounts_when_result_is_not_negative() {
        var result = Money.of("10.10").subtract(Money.of("5.05"));

        assertThat(result.amount()).hasToString("5.05");
    }

    @Test
    void should_throw_exception_when_amount_is_negative() {
        assertThatThrownBy(() -> Money.of("-1.00"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("amount must be greater than or equal to zero");
    }

    @Test
    void should_throw_exception_when_subtraction_results_in_negative_amount() {
        assertThatThrownBy(() -> Money.of("1.00").subtract(Money.of("2.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("resulting amount must be greater than or equal to zero");
    }

    @Test
    void should_create_zero_money_when_calling_zero_factory() {
        var zero = Money.zero();

        assertThat(zero.amount()).hasToString("0.00");
    }

    @Test
    void should_create_money_from_string_when_calling_of_factory() {
        var money = Money.of("99.99");

        assertThat(money.amount()).hasToString("99.99");
    }

    @Test
    void should_return_true_when_amount_is_positive() {
        assertThat(Money.of("0.01").isPositive()).isTrue();
    }

    @Test
    void should_return_false_when_amount_is_zero() {
        assertThat(Money.zero().isPositive()).isFalse();
    }

    @Test
    void should_throw_exception_when_amount_is_null() {
        assertThatThrownBy(() -> new Money(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_scale_to_two_decimals_when_creating_money() {
        var money = Money.of("10.555");

        assertThat(money.amount()).hasToString("10.56");
    }
}