package br.com.suaempresa.grafica.application.catalog.usecase;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class GetCatalogItemUseCase {

  private final CatalogItemRepository catalogItemRepository;

  public GetCatalogItemUseCase(CatalogItemRepository catalogItemRepository) {
    this.catalogItemRepository =
        Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
  }

  public CatalogItem execute(UUID catalogItemId) {
    Objects.requireNonNull(catalogItemId, "catalogItemId must not be null");
    return catalogItemRepository
        .findById(catalogItemId)
        .orElseThrow(() -> new NoSuchElementException("catalog item not found"));
  }
}
