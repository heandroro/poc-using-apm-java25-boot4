package br.com.suaempresa.grafica.domain.production.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public record ProductionJobItem(
        UUID id,
        UUID orderItemId,
        ProductionJobItemStatus status,
        BigDecimal quantityPlanned,
        BigDecimal quantityDone,
        String notes) {

    public ProductionJobItem {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(orderItemId, "orderItemId must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(quantityPlanned, "quantityPlanned must not be null");
        Objects.requireNonNull(quantityDone, "quantityDone must not be null");
        if (quantityPlanned.signum() <= 0) {
            throw new IllegalArgumentException("quantityPlanned must be greater than zero");
        }
        if (quantityDone.signum() < 0) {
            throw new IllegalArgumentException("quantityDone must not be negative");
        }
        if (notes != null && notes.isBlank()) {
            notes = null;
        }
    }
}