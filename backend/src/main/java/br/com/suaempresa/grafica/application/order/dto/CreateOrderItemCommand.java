package br.com.suaempresa.grafica.application.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateOrderItemCommand(
        UUID catalogItemId,
        String description,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal discountAmount) {
}