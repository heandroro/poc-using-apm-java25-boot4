package br.com.suaempresa.grafica.application.order.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateOrderCommand(
        UUID customerId,
        UUID createdBy,
        LocalDate dueDate,
        String paymentTerms,
        List<CreateOrderItemCommand> items) {
}