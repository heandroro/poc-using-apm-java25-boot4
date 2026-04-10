package br.com.suaempresa.grafica.domain.inventory.port;

import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovement;
import java.util.List;
import java.util.UUID;

public interface InventoryMovementRepository {

    InventoryMovement save(InventoryMovement inventoryMovement);

    List<InventoryMovement> findByMaterialId(UUID materialId);
}