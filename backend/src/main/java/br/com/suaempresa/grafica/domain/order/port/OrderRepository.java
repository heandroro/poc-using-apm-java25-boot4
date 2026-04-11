package br.com.suaempresa.grafica.domain.order.port;

import br.com.suaempresa.grafica.domain.order.model.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    Optional<Order> findById(UUID id);

    Optional<Order> findByQuoteId(UUID quoteId);

    List<Order> findAll();

    Order save(Order order);
}