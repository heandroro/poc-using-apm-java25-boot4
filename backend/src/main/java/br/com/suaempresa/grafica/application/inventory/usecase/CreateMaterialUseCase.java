package br.com.suaempresa.grafica.application.inventory.usecase;

import br.com.suaempresa.grafica.application.inventory.dto.CreateMaterialCommand;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class CreateMaterialUseCase {

    private final MaterialRepository materialRepository;
    private final Clock clock;

    public CreateMaterialUseCase(MaterialRepository materialRepository, Clock clock) {
        this.materialRepository = Objects.requireNonNull(materialRepository, "materialRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Material execute(CreateMaterialCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        if (command.sku() != null && !command.sku().isBlank()) {
            materialRepository.findBySku(command.sku().trim())
                    .ifPresent(existing -> {
                        throw new IllegalStateException("material sku already exists");
                    });
        }

        var now = OffsetDateTime.now(clock);
        var material = Material.create(
                UUID.randomUUID(),
                command.sku(),
                command.name(),
                command.unit(),
                command.minimumStock(),
                command.averageCost(),
                now);
        return materialRepository.save(material);
    }
}