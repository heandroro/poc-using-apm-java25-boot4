package br.com.suaempresa.grafica.application.order.usecase;

import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobStatus;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class MarkOrderReadyUseCase {

    private final OrderRepository orderRepository;
    private final ProductionJobRepository productionJobRepository;
    private final Clock clock;

    public MarkOrderReadyUseCase(
            OrderRepository orderRepository,
            ProductionJobRepository productionJobRepository,
            Clock clock) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository must not be null");
        this.productionJobRepository = Objects.requireNonNull(productionJobRepository, "productionJobRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Order execute(UUID orderId) {
        Objects.requireNonNull(orderId, "orderId must not be null");
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("order not found"));
        var productionJob = productionJobRepository.findByOrderId(orderId)
                .orElseThrow(() -> new NoSuchElementException("production job not found"));
        if (productionJob.status() != ProductionJobStatus.FINISHED) {
            throw new IllegalStateException("order can only be marked ready after production is finished");
        }
        order.markReady(OffsetDateTime.now(clock));
        return orderRepository.save(order);
    }
}