package br.com.suaempresa.grafica.adapter.out.persistence.jpa.order;

import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class OrderJpaRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderJpaRepository repository;

    public OrderJpaRepositoryAdapter(SpringDataOrderJpaRepository repository) {
        this.repository = repository;
    }

        @Override
        public Optional<Order> findById(UUID id) {
                return repository.findById(id).map(this::toDomain);
        }

    @Override
    public Optional<Order> findByQuoteId(UUID quoteId) {
        return repository.findByQuoteId(quoteId).map(this::toDomain);
    }

        @Override
        public List<Order> findAll() {
                return repository.findAll().stream().map(this::toDomain).toList();
        }

    @Override
    public Order save(Order order) {
        var entity = new OrderJpaEntity(
                order.id(),
                order.customerId(),
                order.quoteId(),
                order.createdBy(),
                order.status(),
                order.dueDate(),
                subtotalOf(order),
                discountOf(order),
                order.totalAmount().amount(),
                order.paymentTerms(),
                null,
                order.createdAt(),
                order.updatedAt());
        var items = order.items().stream()
                .map(item -> new OrderItemJpaEntity(
                        item.id(),
                        entity,
                        item.catalogItemId(),
                        item.description(),
                        BigDecimal.valueOf(item.quantity()),
                        item.unitPrice().amount(),
                        item.discountAmount().amount(),
                        item.totalAmount().amount()))
                .toList();
        entity.setItems(items);

        return toDomain(repository.save(entity));
    }

    private Order toDomain(OrderJpaEntity entity) {
        var items = entity.getItems().stream()
                .map(item -> new OrderItem(
                        item.getId(),
                        item.getCatalogItemId(),
                        item.getDescription(),
                        item.getQuantity().intValueExact(),
                        new Money(item.getUnitPrice()),
                        new Money(item.getDiscountAmount())))
                .toList();

        return Order.restore(
                entity.getId(),
                entity.getCustomerId(),
                entity.getQuoteId(),
                entity.getCreatedBy(),
                entity.getStatus(),
                entity.getDueDate(),
                entity.getPaymentTerms(),
                items,
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    private BigDecimal subtotalOf(Order order) {
        return order.items().stream()
                .map(item -> item.unitPrice().amount().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal discountOf(Order order) {
        return order.items().stream()
                .map(item -> item.discountAmount().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}