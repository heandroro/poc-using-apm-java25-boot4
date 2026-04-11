package br.com.suaempresa.grafica.application.catalog.usecase;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class ActivateCatalogItemUseCase {

  private final CatalogItemRepository catalogItemRepository;
  private final Clock clock;

  public ActivateCatalogItemUseCase(CatalogItemRepository catalogItemRepository, Clock clock) {
    this.catalogItemRepository =
        Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
    this.clock = Objects.requireNonNull(clock, "clock must not be null");
  }

  public CatalogItem execute(UUID catalogItemId) {
    Objects.requireNonNull(catalogItemId, "catalogItemId must not be null");
    var catalogItem =
        catalogItemRepository
            .findById(catalogItemId)
            .orElseThrow(() -> new NoSuchElementException("catalog item not found"));
    return catalogItemRepository.update(catalogItem.activate(OffsetDateTime.now(clock)));
  }
}
