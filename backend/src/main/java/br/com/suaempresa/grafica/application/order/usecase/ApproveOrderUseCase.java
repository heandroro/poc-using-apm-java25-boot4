package br.com.suaempresa.grafica.application.order.usecase;

import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class ApproveOrderUseCase {

    private final OrderRepository orderRepository;
    private final Clock clock;

    public ApproveOrderUseCase(OrderRepository orderRepository, Clock clock) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Order execute(UUID orderId) {
        Objects.requireNonNull(orderId, "orderId must not be null");
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("order not found"));
        order.approve(OffsetDateTime.now(clock));
        return orderRepository.save(order);
    }
}