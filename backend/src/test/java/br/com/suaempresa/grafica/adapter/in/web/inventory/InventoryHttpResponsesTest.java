package br.com.suaempresa.grafica.adapter.in.web.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovement;
import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovementType;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InventoryHttpResponsesTest {

  @Test
  void should_return_null_when_material_is_null() {
    assertThat(InventoryHttpResponses.toMaterialResponse(null)).isNull();
  }

  @Test
  void should_return_null_when_inventory_movement_is_null() {
    assertThat(InventoryHttpResponses.toInventoryMovementResponse(null)).isNull();
  }

  @Test
  void should_map_material_and_inventory_movement_when_present() {
    var now = OffsetDateTime.parse("2026-04-11T12:00:00Z");
    var material =
        Material.create(
            UUID.randomUUID(),
            "MAT-001",
            "Papel Couché",
            "KG",
            new BigDecimal("10.000"),
            new BigDecimal("2.50"),
            now);
    var movement =
        new InventoryMovement(
            UUID.randomUUID(),
            material.id(),
            InventoryMovementType.IN,
            new BigDecimal("5.000"),
            new BigDecimal("2.50"),
            null,
            null,
            now,
            "Entrada inicial",
            now);

    var materialResponse = InventoryHttpResponses.toMaterialResponse(material);
    var movementResponse = InventoryHttpResponses.toInventoryMovementResponse(movement);

    assertThat(materialResponse).isNotNull();
    assertThat(materialResponse.name()).isEqualTo("Papel Couché");
    assertThat(movementResponse).isNotNull();
    assertThat(movementResponse.type()).isEqualTo(InventoryMovementType.IN);
    assertThat(movementResponse.notes()).isEqualTo("Entrada inicial");
  }
}
