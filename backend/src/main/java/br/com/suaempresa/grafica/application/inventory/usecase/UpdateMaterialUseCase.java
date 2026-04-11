package br.com.suaempresa.grafica.application.inventory.usecase;

import br.com.suaempresa.grafica.application.inventory.dto.UpdateMaterialCommand;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class UpdateMaterialUseCase {

    private final MaterialRepository materialRepository;
    private final Clock clock;

    public UpdateMaterialUseCase(MaterialRepository materialRepository, Clock clock) {
        this.materialRepository = Objects.requireNonNull(materialRepository, "materialRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Material execute(UpdateMaterialCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        var material = materialRepository.findById(command.materialId())
                .orElseThrow(() -> new NoSuchElementException("material not found"));
        var updated = material.updateDetails(
                command.sku(),
                command.name(),
                command.unit(),
                command.minimumStock(),
                command.averageCost(),
                OffsetDateTime.now(clock));
        return materialRepository.update(updated);
    }
}