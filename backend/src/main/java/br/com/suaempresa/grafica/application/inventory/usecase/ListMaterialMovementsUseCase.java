package br.com.suaempresa.grafica.application.inventory.usecase;

import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovement;
import br.com.suaempresa.grafica.domain.inventory.port.InventoryMovementRepository;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class ListMaterialMovementsUseCase {

    private final MaterialRepository materialRepository;
    private final InventoryMovementRepository inventoryMovementRepository;

    public ListMaterialMovementsUseCase(
            MaterialRepository materialRepository,
            InventoryMovementRepository inventoryMovementRepository) {
        this.materialRepository = Objects.requireNonNull(materialRepository, "materialRepository must not be null");
        this.inventoryMovementRepository = Objects.requireNonNull(inventoryMovementRepository, "inventoryMovementRepository must not be null");
    }

    public List<InventoryMovement> execute(UUID materialId) {
        Objects.requireNonNull(materialId, "materialId must not be null");
        materialRepository.findById(materialId)
                .orElseThrow(() -> new NoSuchElementException("material not found"));
        return inventoryMovementRepository.findByMaterialId(materialId);
    }
}