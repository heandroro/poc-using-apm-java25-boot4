package br.com.suaempresa.grafica.application.catalog.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemMaterialRepository;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Component
public final class ListCatalogItemMaterialsUseCase {

    private final CatalogItemRepository catalogItemRepository;
    private final CatalogItemMaterialRepository catalogItemMaterialRepository;
    private final MaterialRepository materialRepository;

    public ListCatalogItemMaterialsUseCase(
            CatalogItemRepository catalogItemRepository,
            CatalogItemMaterialRepository catalogItemMaterialRepository,
            MaterialRepository materialRepository) {
        this.catalogItemRepository = Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
        this.catalogItemMaterialRepository = Objects.requireNonNull(catalogItemMaterialRepository, "catalogItemMaterialRepository must not be null");
        this.materialRepository = Objects.requireNonNull(materialRepository, "materialRepository must not be null");
    }

    public List<CatalogItemMaterialView> execute(UUID catalogItemId) {
        Objects.requireNonNull(catalogItemId, "catalogItemId must not be null");
        catalogItemRepository.findById(catalogItemId)
                .orElseThrow(() -> new NoSuchElementException("catalog item not found"));

        return catalogItemMaterialRepository.findByCatalogItemId(catalogItemId).stream()
                .map(relation -> {
                    var material = materialRepository.findById(relation.materialId())
                            .orElseThrow(() -> new NoSuchElementException("material not found"));
                    return new CatalogItemMaterialView(
                            relation.id(),
                            relation.catalogItemId(),
                            relation.materialId(),
                            material.sku(),
                            material.name(),
                            material.unit(),
                            relation.defaultQuantity(),
                            relation.createdAt());
                })
                .toList();
    }
}