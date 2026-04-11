package br.com.suaempresa.grafica.adapter.in.web.inventory;

import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovement;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
import java.util.List;

public final class InventoryHttpResponses {

  private InventoryHttpResponses() {}

  static MaterialController.MaterialResponse toMaterialResponse(Material material) {
    if (material == null) {
      return null;
    }
    return new MaterialController.MaterialResponse(
        material.id(),
        material.sku(),
        material.name(),
        material.unit(),
        material.currentStock(),
        material.minimumStock(),
        material.averageCost(),
        material.active(),
        material.createdAt(),
        material.updatedAt());
  }

  static List<MaterialController.MaterialResponse> toMaterialResponses(List<Material> materials) {
    return materials.stream().map(InventoryHttpResponses::toMaterialResponse).toList();
  }

  static MaterialController.InventoryMovementResponse toInventoryMovementResponse(
      InventoryMovement movement) {
    if (movement == null) {
      return null;
    }
    return new MaterialController.InventoryMovementResponse(
        movement.id(),
        movement.materialId(),
        movement.type(),
        movement.quantity(),
        movement.unitCost(),
        movement.occurredAt(),
        movement.notes());
  }

  static List<MaterialController.InventoryMovementResponse> toInventoryMovementResponses(
      List<InventoryMovement> movements) {
    return movements.stream().map(InventoryHttpResponses::toInventoryMovementResponse).toList();
  }
}
