package br.com.suaempresa.grafica.domain.catalog.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public record CatalogItemMaterial(
        UUID id,
        UUID catalogItemId,
        UUID materialId,
        BigDecimal defaultQuantity,
        OffsetDateTime createdAt) {

    public CatalogItemMaterial {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(catalogItemId, "catalogItemId must not be null");
        Objects.requireNonNull(materialId, "materialId must not be null");
        Objects.requireNonNull(defaultQuantity, "defaultQuantity must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
        if (defaultQuantity.signum() <= 0) {
            throw new IllegalArgumentException("defaultQuantity must be greater than zero");
        }
    }
}