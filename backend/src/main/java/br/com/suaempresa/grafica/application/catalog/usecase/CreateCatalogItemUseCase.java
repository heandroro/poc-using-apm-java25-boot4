package br.com.suaempresa.grafica.application.catalog.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.application.catalog.dto.CreateCatalogItemCommand;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Component
public final class CreateCatalogItemUseCase {

    private final CatalogItemRepository catalogItemRepository;
    private final Clock clock;

    public CreateCatalogItemUseCase(CatalogItemRepository catalogItemRepository, Clock clock) {
        this.catalogItemRepository = Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public CatalogItem execute(CreateCatalogItemCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        if (command.sku() != null && !command.sku().isBlank()) {
            catalogItemRepository.findBySku(command.sku().trim())
                    .ifPresent(existing -> {
                        throw new IllegalStateException("catalog item sku already exists");
                    });
        }

        var now = OffsetDateTime.now(clock);
        var catalogItem = CatalogItem.create(
                UUID.randomUUID(),
                command.type(),
                command.sku(),
                command.name(),
                command.description(),
                command.unit(),
                command.basePrice(),
                command.productionLeadDays(),
                now);
        return catalogItemRepository.save(catalogItem);
    }
}