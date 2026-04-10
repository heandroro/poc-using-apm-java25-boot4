package br.com.suaempresa.grafica.domain.inventory.model;

import java.math.BigDecimal;

public enum InventoryMovementType {
    IN,
    OUT,
    ADJUSTMENT,
    RESERVATION,
    RELEASE;

    public BigDecimal apply(BigDecimal currentStock, BigDecimal quantity) {
        return switch (this) {
            case IN, RELEASE -> currentStock.add(quantity);
            case OUT, RESERVATION -> currentStock.subtract(quantity);
            case ADJUSTMENT -> throw new IllegalArgumentException("adjustment movement is not supported in v0.0.9");
        };
    }
}