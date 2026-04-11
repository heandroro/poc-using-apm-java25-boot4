package br.com.suaempresa.grafica.application.catalog.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.util.List;
import java.util.Objects;

@Component
public final class ListCatalogItemsUseCase {

    private final CatalogItemRepository catalogItemRepository;

    public ListCatalogItemsUseCase(CatalogItemRepository catalogItemRepository) {
        this.catalogItemRepository = Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
    }

    public List<CatalogItem> execute() {
        return catalogItemRepository.findAll();
    }
}