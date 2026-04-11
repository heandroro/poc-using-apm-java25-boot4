package br.com.suaempresa.grafica.domain.production.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class ProductionJob {

    private final UUID id;
    private final UUID orderId;
    private final ProductionJobStatus status;
    private final OffsetDateTime plannedStartAt;
    private final OffsetDateTime plannedEndAt;
    private final OffsetDateTime startedAt;
    private final OffsetDateTime finishedAt;
    private final String notes;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;
    private final List<ProductionJobItem> items;

    private ProductionJob(
            UUID id,
            UUID orderId,
            ProductionJobStatus status,
            OffsetDateTime plannedStartAt,
            OffsetDateTime plannedEndAt,
            OffsetDateTime startedAt,
            OffsetDateTime finishedAt,
            String notes,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            List<ProductionJobItem> items) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.orderId = Objects.requireNonNull(orderId, "orderId must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.plannedStartAt = plannedStartAt;
        this.plannedEndAt = plannedEndAt;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
        this.notes = notes == null || notes.isBlank() ? null : notes.trim();
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
        this.items = List.copyOf(items);
        if (this.items.isEmpty()) {
            throw new IllegalArgumentException("production job must contain at least one item");
        }
    }

    public static ProductionJob create(
            UUID id,
            UUID orderId,
            OffsetDateTime plannedStartAt,
            OffsetDateTime plannedEndAt,
            String notes,
            OffsetDateTime now,
            List<ProductionJobItem> items) {
        return new ProductionJob(
                id,
                orderId,
                ProductionJobStatus.PENDING,
                plannedStartAt,
                plannedEndAt,
                null,
                null,
                notes,
                now,
                now,
                items);
    }

    public static ProductionJob restore(
            UUID id,
            UUID orderId,
            ProductionJobStatus status,
            OffsetDateTime plannedStartAt,
            OffsetDateTime plannedEndAt,
            OffsetDateTime startedAt,
            OffsetDateTime finishedAt,
            String notes,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            List<ProductionJobItem> items) {
        return new ProductionJob(
                id,
                orderId,
                status,
                plannedStartAt,
                plannedEndAt,
                startedAt,
                finishedAt,
                notes,
                createdAt,
                updatedAt,
                items);
    }

    public UUID id() {
        return id;
    }

    public UUID orderId() {
        return orderId;
    }

    public ProductionJobStatus status() {
        return status;
    }

    public OffsetDateTime plannedStartAt() {
        return plannedStartAt;
    }

    public OffsetDateTime plannedEndAt() {
        return plannedEndAt;
    }

    public OffsetDateTime startedAt() {
        return startedAt;
    }

    public OffsetDateTime finishedAt() {
        return finishedAt;
    }

    public String notes() {
        return notes;
    }

    public OffsetDateTime createdAt() {
        return createdAt;
    }

    public OffsetDateTime updatedAt() {
        return updatedAt;
    }

    public List<ProductionJobItem> items() {
        return items;
    }

    public ProductionJob start(OffsetDateTime now) {
        Objects.requireNonNull(now, "now must not be null");
        if (status != ProductionJobStatus.PENDING && status != ProductionJobStatus.PAUSED) {
            throw new IllegalStateException("production job cannot be started in current status");
        }
        return new ProductionJob(
                id,
                orderId,
                ProductionJobStatus.STARTED,
                plannedStartAt,
                plannedEndAt,
                startedAt == null ? now : startedAt,
                null,
                notes,
                createdAt,
                now,
                items);
    }

    public ProductionJob pause(OffsetDateTime now) {
        Objects.requireNonNull(now, "now must not be null");
        if (status != ProductionJobStatus.STARTED) {
            throw new IllegalStateException("only started production jobs can be paused");
        }
        return new ProductionJob(
                id,
                orderId,
                ProductionJobStatus.PAUSED,
                plannedStartAt,
                plannedEndAt,
                startedAt,
                null,
                notes,
                createdAt,
                now,
                items);
    }

    public ProductionJob finish(OffsetDateTime now) {
        Objects.requireNonNull(now, "now must not be null");
        if (status != ProductionJobStatus.STARTED && status != ProductionJobStatus.PAUSED) {
            throw new IllegalStateException("only active production jobs can be finished");
        }
        var allDone = items.stream().allMatch(item -> item.status() == ProductionJobItemStatus.DONE);
        if (!allDone) {
            throw new IllegalStateException("production job cannot be finished before all items are done");
        }
        return new ProductionJob(
                id,
                orderId,
                ProductionJobStatus.FINISHED,
                plannedStartAt,
                plannedEndAt,
                startedAt,
                now,
                notes,
                createdAt,
                now,
                items);
    }

    public ProductionJob registerProgress(
            UUID productionJobItemId,
            java.math.BigDecimal quantity,
            String progressNotes,
            OffsetDateTime now) {
        Objects.requireNonNull(productionJobItemId, "productionJobItemId must not be null");
        Objects.requireNonNull(now, "now must not be null");
        if (status != ProductionJobStatus.STARTED) {
            throw new IllegalStateException("production job must be started before receiving progress");
        }

        var itemFound = false;
        var updatedItems = new java.util.ArrayList<ProductionJobItem>(items.size());
        for (var item : items) {
            if (item.id().equals(productionJobItemId)) {
                updatedItems.add(item.registerProgress(quantity, progressNotes));
                itemFound = true;
                continue;
            }
            updatedItems.add(item);
        }

        if (!itemFound) {
            throw new IllegalArgumentException("production job item not found");
        }

        return new ProductionJob(
                id,
                orderId,
            status,
                plannedStartAt,
                plannedEndAt,
            startedAt,
            finishedAt,
                notes,
                createdAt,
                now,
                updatedItems);
    }
}