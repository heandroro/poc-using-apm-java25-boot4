package br.com.suaempresa.grafica.application.inventory.usecase;

import br.com.suaempresa.grafica.application.inventory.dto.RegisterInventoryMovementCommand;
import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovement;
import br.com.suaempresa.grafica.domain.inventory.port.InventoryMovementRepository;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RegisterInventoryMovementUseCase {

    private final MaterialRepository materialRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final Clock clock;

    public RegisterInventoryMovementUseCase(
            MaterialRepository materialRepository,
            InventoryMovementRepository inventoryMovementRepository,
            Clock clock) {
        this.materialRepository = Objects.requireNonNull(materialRepository, "materialRepository must not be null");
        this.inventoryMovementRepository = Objects.requireNonNull(inventoryMovementRepository, "inventoryMovementRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public InventoryMovement execute(RegisterInventoryMovementCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        var material = materialRepository.findById(command.materialId())
                .orElseThrow(() -> new NoSuchElementException("material not found"));

        var now = OffsetDateTime.now(clock);
        material.applyMovement(command.type(), command.quantity(), command.unitCost(), now);
        materialRepository.update(material);

        var movement = new InventoryMovement(
                UUID.randomUUID(),
                material.id(),
                command.type(),
                command.quantity(),
                command.unitCost(),
                command.referenceType(),
                command.referenceId(),
                command.occurredAt() == null ? now : command.occurredAt(),
                command.notes(),
                now);
        return inventoryMovementRepository.save(movement);
    }
}