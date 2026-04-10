package br.com.suaempresa.grafica.application.inventory.dto;

import java.math.BigDecimal;

public record CreateMaterialCommand(
        String sku,
        String name,
        String unit,
        BigDecimal minimumStock,
        BigDecimal averageCost) {
}