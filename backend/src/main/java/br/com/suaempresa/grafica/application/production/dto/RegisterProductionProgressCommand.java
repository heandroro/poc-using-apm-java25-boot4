package br.com.suaempresa.grafica.application.production.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record RegisterProductionProgressCommand(
        UUID productionJobId,
        UUID productionJobItemId,
        BigDecimal quantity,
        String notes) {
}