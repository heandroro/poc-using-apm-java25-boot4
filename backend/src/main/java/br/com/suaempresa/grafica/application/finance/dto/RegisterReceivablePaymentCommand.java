package br.com.suaempresa.grafica.application.finance.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RegisterReceivablePaymentCommand(
        UUID receivableId,
        BigDecimal amountPaid,
        OffsetDateTime paidAt,
        String paymentMethod,
        String notes) {
}