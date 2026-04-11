package br.com.suaempresa.grafica.application.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateReceivablesCommand(
        UUID orderId,
        LocalDate issueDate,
        List<InstallmentCommand> installments,
        String notes) {

    public record InstallmentCommand(
            int installmentNumber,
            LocalDate dueDate,
            BigDecimal amount) {
    }
}