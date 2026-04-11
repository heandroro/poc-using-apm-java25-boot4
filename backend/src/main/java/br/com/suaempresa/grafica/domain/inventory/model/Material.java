package br.com.suaempresa.grafica.domain.inventory.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public final class Material {

    private final UUID id;
    private final String sku;
    private final String name;
    private final String unit;
    private BigDecimal currentStock;
    private final BigDecimal minimumStock;
    private BigDecimal averageCost;
    private final boolean active;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private Material(
            UUID id,
            String sku,
            String name,
            String unit,
            BigDecimal currentStock,
            BigDecimal minimumStock,
            BigDecimal averageCost,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.sku = normalizeNullable(sku);
        this.name = requireNonBlank(name, "name must not be blank");
        this.unit = requireNonBlank(unit, "unit must not be blank");
        this.currentStock = requireNonNegative(currentStock, "currentStock must not be negative");
        this.minimumStock = requireNonNegative(minimumStock, "minimumStock must not be negative");
        this.averageCost = requireNonNegative(averageCost, "averageCost must not be negative");
        this.active = active;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Material create(
            UUID id,
            String sku,
            String name,
            String unit,
            BigDecimal minimumStock,
            BigDecimal averageCost,
            OffsetDateTime now) {
        return new Material(id, sku, name, unit, BigDecimal.ZERO, minimumStock, averageCost, true, now, now);
    }

    public static Material restore(
            UUID id,
            String sku,
            String name,
            String unit,
            BigDecimal currentStock,
            BigDecimal minimumStock,
            BigDecimal averageCost,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        return new Material(id, sku, name, unit, currentStock, minimumStock, averageCost, active, createdAt, updatedAt);
    }

    public Material updateDetails(
            String newSku,
            String newName,
            String newUnit,
            BigDecimal newMinimumStock,
            BigDecimal newAverageCost,
            OffsetDateTime now) {
        return new Material(
                id,
                newSku,
                newName,
                newUnit,
                currentStock,
                newMinimumStock,
                newAverageCost,
                active,
                createdAt,
                Objects.requireNonNull(now, "now must not be null"));
    }

    public void applyMovement(InventoryMovementType type, BigDecimal quantity, BigDecimal unitCost, OffsetDateTime now) {
        Objects.requireNonNull(type, "type must not be null");
        var normalizedQuantity = requirePositive(quantity, "quantity must be greater than zero");
        var resultingStock = type.apply(currentStock, normalizedQuantity);
        if (resultingStock.signum() < 0) {
            throw new IllegalStateException("inventory movement would result in negative stock");
        }
        currentStock = resultingStock;
        if (type == InventoryMovementType.IN && unitCost != null) {
            averageCost = requireNonNegative(unitCost, "unitCost must not be negative");
        }
        updatedAt = Objects.requireNonNull(now, "now must not be null");
    }

    public UUID id() {
        return id;
    }

    public String sku() {
        return sku;
    }

    public String name() {
        return name;
    }

    public String unit() {
        return unit;
    }

    public BigDecimal currentStock() {
        return currentStock;
    }

    public BigDecimal minimumStock() {
        return minimumStock;
    }

    public BigDecimal averageCost() {
        return averageCost;
    }

    public boolean active() {
        return active;
    }

    public OffsetDateTime createdAt() {
        return createdAt;
    }

    public OffsetDateTime updatedAt() {
        return updatedAt;
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static BigDecimal requireNonNegative(BigDecimal value, String message) {
        Objects.requireNonNull(value, message);
        if (value.signum() < 0) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static BigDecimal requirePositive(BigDecimal value, String message) {
        Objects.requireNonNull(value, message);
        if (value.signum() <= 0) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}