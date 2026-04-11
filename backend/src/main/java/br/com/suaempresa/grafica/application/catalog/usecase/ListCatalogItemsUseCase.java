package br.com.suaempresa.grafica.application.catalog.usecase;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class ListCatalogItemsUseCase {

  private final CatalogItemRepository catalogItemRepository;

  public ListCatalogItemsUseCase(CatalogItemRepository catalogItemRepository) {
    this.catalogItemRepository =
        Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
  }

  public List<CatalogItem> execute() {
    return catalogItemRepository.findAll();
  }
}
