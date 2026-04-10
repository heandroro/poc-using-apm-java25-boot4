package br.com.suaempresa.grafica.application.quote.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateQuoteItemCommand(
        UUID catalogItemId,
        String description,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal discountAmount) {
}