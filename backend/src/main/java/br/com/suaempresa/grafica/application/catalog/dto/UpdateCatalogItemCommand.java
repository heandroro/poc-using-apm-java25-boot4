package br.com.suaempresa.grafica.application.catalog.dto;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import java.math.BigDecimal;
import java.util.UUID;

public record UpdateCatalogItemCommand(
        UUID catalogItemId,
        CatalogItemType type,
        String sku,
        String name,
        String description,
        String unit,
        BigDecimal basePrice,
        int productionLeadDays) {
}