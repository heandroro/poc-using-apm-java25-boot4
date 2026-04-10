package br.com.suaempresa.grafica.application.catalog.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AddCatalogItemMaterialCommand(
        UUID catalogItemId,
        UUID materialId,
        BigDecimal defaultQuantity) {
}