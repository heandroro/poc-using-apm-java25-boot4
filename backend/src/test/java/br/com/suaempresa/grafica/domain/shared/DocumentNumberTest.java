package br.com.suaempresa.grafica.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DocumentNumberTest {

    @Test
    void should_normalize_cpf_when_value_contains_formatting() {
        var doc = new DocumentNumber("123.456.789-09");

        assertThat(doc.value()).isEqualTo("12345678909");
    }

    @Test
    void should_normalize_cnpj_when_value_contains_formatting() {
        var doc = new DocumentNumber("12.345.678/0001-99");

        assertThat(doc.value()).isEqualTo("12345678000199");
    }

    @Test
    void should_accept_cpf_when_value_has_11_digits() {
        var doc = new DocumentNumber("12345678909");

        assertThat(doc.value()).hasSize(11);
    }

    @Test
    void should_accept_cnpj_when_value_has_14_digits() {
        var doc = new DocumentNumber("12345678000199");

        assertThat(doc.value()).hasSize(14);
    }

    @Test
    void should_throw_exception_when_value_is_null() {
        assertThatThrownBy(() -> new DocumentNumber(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_throw_exception_when_digit_count_is_invalid() {
        assertThatThrownBy(() -> new DocumentNumber("12345"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("document must contain 11 or 14 digits");
    }
}
