package br.com.suaempresa.grafica.application.production.usecase;

import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class StartProductionJobUseCase {

    private final ProductionJobRepository productionJobRepository;
    private final OrderRepository orderRepository;
    private final Clock clock;

    public StartProductionJobUseCase(
            ProductionJobRepository productionJobRepository,
            OrderRepository orderRepository,
            Clock clock) {
        this.productionJobRepository = Objects.requireNonNull(productionJobRepository, "productionJobRepository must not be null");
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public ProductionJob execute(UUID productionJobId) {
        Objects.requireNonNull(productionJobId, "productionJobId must not be null");
        var now = OffsetDateTime.now(clock);
        var productionJob = productionJobRepository.findById(productionJobId)
                .orElseThrow(() -> new NoSuchElementException("production job not found"));
        var order = orderRepository.findById(productionJob.orderId())
                .orElseThrow(() -> new NoSuchElementException("order not found"));

        var updatedJob = productionJob.start(now);
        if (order.status() == br.com.suaempresa.grafica.domain.order.model.OrderStatus.APPROVED) {
            order.startProduction(now);
            orderRepository.save(order);
        }
        return productionJobRepository.update(updatedJob);
    }
}