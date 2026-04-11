package br.com.suaempresa.grafica.domain.catalog.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public final class CatalogItem {

    private final UUID id;
    private final CatalogItemType type;
    private final String sku;
    private final String name;
    private final String description;
    private final String unit;
    private final BigDecimal basePrice;
    private final int productionLeadDays;
    private final boolean active;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    private CatalogItem(
            UUID id,
            CatalogItemType type,
            String sku,
            String name,
            String description,
            String unit,
            BigDecimal basePrice,
            int productionLeadDays,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.sku = normalizeNullable(sku);
        this.name = requireNonBlank(name, "name must not be blank");
        this.description = normalizeNullable(description);
        this.unit = requireNonBlank(unit, "unit must not be blank");
        this.basePrice = requireNonNegative(basePrice, "basePrice must not be negative");
        if (productionLeadDays < 0) {
            throw new IllegalArgumentException("productionLeadDays must not be negative");
        }
        this.productionLeadDays = productionLeadDays;
        this.active = active;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static CatalogItem create(
            UUID id,
            CatalogItemType type,
            String sku,
            String name,
            String description,
            String unit,
            BigDecimal basePrice,
            int productionLeadDays,
            OffsetDateTime now) {
        return new CatalogItem(id, type, sku, name, description, unit, basePrice, productionLeadDays, true, now, now);
    }

    public static CatalogItem restore(
            UUID id,
            CatalogItemType type,
            String sku,
            String name,
            String description,
            String unit,
            BigDecimal basePrice,
            int productionLeadDays,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        return new CatalogItem(
                id,
                type,
                sku,
                name,
                description,
                unit,
                basePrice,
                productionLeadDays,
                active,
                createdAt,
                updatedAt);
    }

    public CatalogItem update(
            CatalogItemType newType,
            String newSku,
            String newName,
            String newDescription,
            String newUnit,
            BigDecimal newBasePrice,
            int newProductionLeadDays,
            OffsetDateTime now) {
        return new CatalogItem(
                id,
                newType,
                newSku,
                newName,
                newDescription,
                newUnit,
                newBasePrice,
                newProductionLeadDays,
                active,
                createdAt,
                Objects.requireNonNull(now, "now must not be null"));
    }

    public CatalogItem activate(OffsetDateTime now) {
        if (active) {
            throw new IllegalStateException("catalog item is already active");
        }
        return new CatalogItem(
                id,
                type,
                sku,
                name,
                description,
                unit,
                basePrice,
                productionLeadDays,
                true,
                createdAt,
                Objects.requireNonNull(now, "now must not be null"));
    }

    public CatalogItem deactivate(OffsetDateTime now) {
        if (!active) {
            throw new IllegalStateException("catalog item is already inactive");
        }
        return new CatalogItem(
                id,
                type,
                sku,
                name,
                description,
                unit,
                basePrice,
                productionLeadDays,
                false,
                createdAt,
                Objects.requireNonNull(now, "now must not be null"));
    }

    public UUID id() {
        return id;
    }

    public CatalogItemType type() {
        return type;
    }

    public String sku() {
        return sku;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public String unit() {
        return unit;
    }

    public BigDecimal basePrice() {
        return basePrice;
    }

    public int productionLeadDays() {
        return productionLeadDays;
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

    private static String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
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
}