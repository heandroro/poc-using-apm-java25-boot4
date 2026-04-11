package br.com.suaempresa.grafica.application.order.usecase;

import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class ListOrdersUseCase {

    private final OrderRepository orderRepository;

    public ListOrdersUseCase(OrderRepository orderRepository) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository must not be null");
    }

    public List<Order> execute() {
        return orderRepository.findAll();
    }
}