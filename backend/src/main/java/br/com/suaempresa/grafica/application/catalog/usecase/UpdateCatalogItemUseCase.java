package br.com.suaempresa.grafica.application.catalog.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.application.catalog.dto.UpdateCatalogItemCommand;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;

@Component
public final class UpdateCatalogItemUseCase {

    private final CatalogItemRepository catalogItemRepository;
    private final Clock clock;

    public UpdateCatalogItemUseCase(CatalogItemRepository catalogItemRepository, Clock clock) {
        this.catalogItemRepository = Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public CatalogItem execute(UpdateCatalogItemCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        var existingCatalogItem = catalogItemRepository.findById(command.catalogItemId())
                .orElseThrow(() -> new NoSuchElementException("catalog item not found"));

        if (command.sku() != null && !command.sku().isBlank()) {
            catalogItemRepository.findBySku(command.sku().trim())
                    .filter(found -> !found.id().equals(existingCatalogItem.id()))
                    .ifPresent(found -> {
                        throw new IllegalStateException("catalog item sku already exists");
                    });
        }

        var updatedCatalogItem = existingCatalogItem.update(
                command.type(),
                command.sku(),
                command.name(),
                command.description(),
                command.unit(),
                command.basePrice(),
                command.productionLeadDays(),
                OffsetDateTime.now(clock));
        return catalogItemRepository.update(updatedCatalogItem);
    }
}