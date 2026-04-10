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

    public ProductionJobItem registerProgress(BigDecimal quantity, String progressNotes) {
        Objects.requireNonNull(quantity, "quantity must not be null");
        if (quantity.signum() <= 0) {
            throw new IllegalArgumentException("quantity must be greater than zero");
        }
        if (status == ProductionJobItemStatus.DONE || status == ProductionJobItemStatus.CANCELLED) {
            throw new IllegalStateException("production job item cannot receive progress in current status");
        }

        var updatedQuantityDone = quantityDone.add(quantity);
        if (updatedQuantityDone.compareTo(quantityPlanned) > 0) {
            throw new IllegalStateException("production progress exceeds planned quantity");
        }

        var updatedStatus = updatedQuantityDone.compareTo(quantityPlanned) == 0
                ? ProductionJobItemStatus.DONE
                : ProductionJobItemStatus.IN_PROGRESS;

        return new ProductionJobItem(
                id,
                orderItemId,
                updatedStatus,
                quantityPlanned,
                updatedQuantityDone,
                progressNotes == null || progressNotes.isBlank() ? notes : progressNotes);
    }
}