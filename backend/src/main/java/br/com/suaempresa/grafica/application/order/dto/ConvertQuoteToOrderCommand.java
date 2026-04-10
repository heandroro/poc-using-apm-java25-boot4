package br.com.suaempresa.grafica.application.order.dto;

import java.time.LocalDate;
import java.util.UUID;

public record ConvertQuoteToOrderCommand(
        UUID quoteId,
        LocalDate dueDate,
        String paymentTerms) {
}