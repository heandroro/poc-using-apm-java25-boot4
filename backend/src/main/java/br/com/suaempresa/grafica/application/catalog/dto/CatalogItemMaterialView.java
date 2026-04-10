package br.com.suaempresa.grafica.application.catalog.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record CatalogItemMaterialView(
        UUID id,
        UUID catalogItemId,
        UUID materialId,
        String materialSku,
        String materialName,
        String materialUnit,
        BigDecimal defaultQuantity,
        OffsetDateTime createdAt) {
}