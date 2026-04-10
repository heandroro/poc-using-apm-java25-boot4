package br.com.suaempresa.grafica.application.quote.dto;

import java.util.List;
import java.util.UUID;

public record CreateQuoteCommand(
        UUID customerId,
        UUID createdBy,
        List<CreateQuoteItemCommand> items) {
}