package br.com.suaempresa.grafica.application.inventory.dto;

import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovementType;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record RegisterInventoryMovementCommand(
        UUID materialId,
        InventoryMovementType type,
        BigDecimal quantity,
        BigDecimal unitCost,
        String referenceType,
        UUID referenceId,
        OffsetDateTime occurredAt,
        String notes) {
}