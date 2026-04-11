package br.com.suaempresa.grafica.application.production.usecase;

import br.com.suaempresa.grafica.application.production.dto.CreateProductionJobCommand;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItem;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItemStatus;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateProductionJobUseCase {

    private final OrderRepository orderRepository;
    private final ProductionJobRepository productionJobRepository;
    private final Clock clock;

    public CreateProductionJobUseCase(
            OrderRepository orderRepository,
            ProductionJobRepository productionJobRepository,
            Clock clock) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository must not be null");
        this.productionJobRepository = Objects.requireNonNull(productionJobRepository, "productionJobRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public ProductionJob execute(CreateProductionJobCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        var order = orderRepository.findById(command.orderId())
                .orElseThrow(() -> new NoSuchElementException("order not found"));
                if (order.status() != OrderStatus.APPROVED) {
                        throw new IllegalStateException("only approved orders can create production jobs");
                }

        productionJobRepository.findByOrderId(command.orderId())
                .ifPresent(existing -> {
                    throw new IllegalStateException("production job already exists for order");
                });

        var now = OffsetDateTime.now(clock);
        var items = order.items().stream()
                .map(orderItem -> new ProductionJobItem(
                        UUID.randomUUID(),
                        orderItem.id(),
                        ProductionJobItemStatus.PENDING,
                        BigDecimal.valueOf(orderItem.quantity()),
                        BigDecimal.ZERO,
                        null))
                .toList();

        var productionJob = ProductionJob.create(
                UUID.randomUUID(),
                command.orderId(),
                command.plannedStartAt(),
                command.plannedEndAt(),
                command.notes(),
                now,
                items);
        return productionJobRepository.save(productionJob);
    }
}