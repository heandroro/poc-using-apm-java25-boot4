package br.com.suaempresa.grafica.application.catalog.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.application.catalog.dto.AddCatalogItemMaterialCommand;
import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemMaterial;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemMaterialRepository;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Component
public final class AddCatalogItemMaterialUseCase {

    private final CatalogItemRepository catalogItemRepository;
    private final MaterialRepository materialRepository;
    private final CatalogItemMaterialRepository catalogItemMaterialRepository;
    private final Clock clock;

    public AddCatalogItemMaterialUseCase(
            CatalogItemRepository catalogItemRepository,
            MaterialRepository materialRepository,
            CatalogItemMaterialRepository catalogItemMaterialRepository,
            Clock clock) {
        this.catalogItemRepository = Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
        this.materialRepository = Objects.requireNonNull(materialRepository, "materialRepository must not be null");
        this.catalogItemMaterialRepository = Objects.requireNonNull(catalogItemMaterialRepository, "catalogItemMaterialRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public CatalogItemMaterialView execute(AddCatalogItemMaterialCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        catalogItemRepository.findById(command.catalogItemId())
                .orElseThrow(() -> new NoSuchElementException("catalog item not found"));
        var material = materialRepository.findById(command.materialId())
                .orElseThrow(() -> new NoSuchElementException("material not found"));

        catalogItemMaterialRepository.findByCatalogItemIdAndMaterialId(command.catalogItemId(), command.materialId())
                .ifPresent(existing -> {
                    throw new IllegalStateException("material already linked to catalog item");
                });

        var relation = catalogItemMaterialRepository.save(new CatalogItemMaterial(
                UUID.randomUUID(),
                command.catalogItemId(),
                command.materialId(),
                command.defaultQuantity(),
                OffsetDateTime.now(clock)));

        return new CatalogItemMaterialView(
                relation.id(),
                relation.catalogItemId(),
                relation.materialId(),
                material.sku(),
                material.name(),
                material.unit(),
                relation.defaultQuantity(),
                relation.createdAt());
    }
}