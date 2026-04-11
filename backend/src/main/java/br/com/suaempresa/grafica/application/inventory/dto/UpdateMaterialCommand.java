package br.com.suaempresa.grafica.application.inventory.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateMaterialCommand(
        UUID materialId,
        String sku,
        String name,
        String unit,
        BigDecimal minimumStock,
        BigDecimal averageCost) {
}