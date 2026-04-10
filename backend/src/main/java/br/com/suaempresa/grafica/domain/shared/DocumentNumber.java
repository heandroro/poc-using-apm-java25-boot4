package br.com.suaempresa.grafica.domain.shared;

import java.util.Objects;

public record DocumentNumber(String value) {

    public DocumentNumber {
        Objects.requireNonNull(value, "value must not be null");
        var normalized = value.replaceAll("\\D", "");
        if (normalized.length() != 11 && normalized.length() != 14) {
            throw new IllegalArgumentException("document must contain 11 or 14 digits");
        }
        value = normalized;
    }
}