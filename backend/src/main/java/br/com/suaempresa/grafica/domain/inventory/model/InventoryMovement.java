package br.com.suaempresa.grafica.domain.inventory.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public record InventoryMovement(
        UUID id,
        UUID materialId,
        InventoryMovementType type,
        BigDecimal quantity,
        BigDecimal unitCost,
        String referenceType,
        UUID referenceId,
        OffsetDateTime occurredAt,
        String notes,
        OffsetDateTime createdAt) {

    public InventoryMovement {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(materialId, "materialId must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(quantity, "quantity must not be null");
        if (quantity.signum() <= 0) {
            throw new IllegalArgumentException("quantity must be greater than zero");
        }
        if (unitCost != null && unitCost.signum() < 0) {
            throw new IllegalArgumentException("unitCost must not be negative");
        }
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        if (notes != null && notes.isBlank()) {
            notes = null;
        }
        if (referenceType != null && referenceType.isBlank()) {
            referenceType = null;
        }
    }
}