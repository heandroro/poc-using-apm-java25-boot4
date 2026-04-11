package br.com.suaempresa.grafica.application.production.usecase;

import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemMaterialsUseCase;
import br.com.suaempresa.grafica.application.inventory.dto.RegisterInventoryMovementCommand;
import br.com.suaempresa.grafica.application.inventory.usecase.RegisterInventoryMovementUseCase;
import br.com.suaempresa.grafica.application.production.dto.RegisterProductionProgressCommand;
import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovementType;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RegisterProductionProgressUseCase {

    private final ProductionJobRepository productionJobRepository;
    private final OrderRepository orderRepository;
    private final ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase;
    private final RegisterInventoryMovementUseCase registerInventoryMovementUseCase;
    private final Clock clock;

    public RegisterProductionProgressUseCase(
            ProductionJobRepository productionJobRepository,
            OrderRepository orderRepository,
            ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase,
            RegisterInventoryMovementUseCase registerInventoryMovementUseCase,
            Clock clock) {
        this.productionJobRepository = Objects.requireNonNull(productionJobRepository, "productionJobRepository must not be null");
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository must not be null");
        this.listCatalogItemMaterialsUseCase = Objects.requireNonNull(listCatalogItemMaterialsUseCase, "listCatalogItemMaterialsUseCase must not be null");
        this.registerInventoryMovementUseCase = Objects.requireNonNull(registerInventoryMovementUseCase, "registerInventoryMovementUseCase must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public ProductionJob execute(RegisterProductionProgressCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        var productionJob = productionJobRepository.findById(command.productionJobId())
                .orElseThrow(() -> new NoSuchElementException("production job not found"));
        var productionJobItem = productionJob.items().stream()
                .filter(item -> item.id().equals(command.productionJobItemId()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("production job item not found"));

        var order = orderRepository.findById(productionJob.orderId())
                .orElseThrow(() -> new NoSuchElementException("order not found"));
        var orderItem = order.items().stream()
                .filter(item -> item.id().equals(productionJobItem.orderItemId()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("order item not found"));

        if (orderItem.catalogItemId() != null) {
            var materialComposition = listCatalogItemMaterialsUseCase.execute(orderItem.catalogItemId());
            registerMaterialConsumption(materialComposition, productionJob, command.quantity(), command.notes());
        }

        var now = OffsetDateTime.now(clock);
        var updatedJob = productionJob.registerProgress(
                command.productionJobItemId(),
                command.quantity(),
                command.notes(),
                now);
        return productionJobRepository.update(updatedJob);
    }

    private void registerMaterialConsumption(
            java.util.List<CatalogItemMaterialView> materialComposition,
            ProductionJob productionJob,
            BigDecimal producedQuantity,
            String notes) {
        for (var composition : materialComposition) {
            var consumedQuantity = composition.defaultQuantity().multiply(producedQuantity);
            registerInventoryMovementUseCase.execute(new RegisterInventoryMovementCommand(
                    composition.materialId(),
                    InventoryMovementType.OUT,
                    consumedQuantity,
                    null,
                    "PRODUCTION_JOB",
                    productionJob.id(),
                    null,
                    notes == null || notes.isBlank()
                            ? "Consumo de material por apontamento de producao"
                            : notes));
        }
    }
}