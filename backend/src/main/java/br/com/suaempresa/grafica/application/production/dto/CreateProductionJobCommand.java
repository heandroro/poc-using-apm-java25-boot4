package br.com.suaempresa.grafica.application.production.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CreateProductionJobCommand(
        UUID orderId,
        OffsetDateTime plannedStartAt,
        OffsetDateTime plannedEndAt,
        String notes) {
}