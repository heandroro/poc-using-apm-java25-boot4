package br.com.suaempresa.grafica.application.quote.dto;

import java.util.List;
import java.util.UUID;

public record UpdateQuoteCommand(
        UUID quoteId,
        UUID customerId,
        List<CreateQuoteItemCommand> items) {
}