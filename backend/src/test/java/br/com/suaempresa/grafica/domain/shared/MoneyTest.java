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
}