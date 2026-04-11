package br.com.suaempresa.grafica.application.order.usecase;

import br.com.suaempresa.grafica.application.order.dto.CreateOrderCommand;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class CreateOrderUseCase {

  private final OrderRepository orderRepository;
  private final CatalogItemRepository catalogItemRepository;
  private final CustomerRepository customerRepository;
  private final Clock clock;

  public CreateOrderUseCase(
      OrderRepository orderRepository,
      CatalogItemRepository catalogItemRepository,
      CustomerRepository customerRepository,
      Clock clock) {
    this.orderRepository =
        Objects.requireNonNull(orderRepository, "orderRepository must not be null");
    this.catalogItemRepository =
        Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
    this.customerRepository =
        Objects.requireNonNull(customerRepository, "customerRepository must not be null");
    this.clock = Objects.requireNonNull(clock, "clock must not be null");
  }

  public Order execute(CreateOrderCommand command) {
    Objects.requireNonNull(command, "command must not be null");

    var customer =
        customerRepository
            .findById(command.customerId())
            .orElseThrow(() -> new NoSuchElementException("customer not found"));
    if (!customer.active()) {
      throw new IllegalStateException("inactive customer cannot receive orders");
    }

    var items =
        command.items().stream()
            .map(
                item -> {
                  var catalogItem =
                      item.catalogItemId() == null
                          ? null
                          : catalogItemRepository
                              .findById(item.catalogItemId())
                              .orElseThrow(
                                  () -> new NoSuchElementException("catalog item not found"));
                  if (catalogItem != null && !catalogItem.active()) {
                    throw new IllegalStateException("inactive catalog item cannot be ordered");
                  }

                  var description = item.description();
                  if ((description == null || description.isBlank()) && catalogItem != null) {
                    description = catalogItem.name();
                  }
                  if (description == null || description.isBlank()) {
                    throw new IllegalArgumentException("description must not be blank");
                  }

                  var unitPrice = item.unitPrice();
                  if (unitPrice == null && catalogItem != null) {
                    unitPrice = catalogItem.basePrice();
                  }
                  if (unitPrice == null) {
                    throw new IllegalArgumentException("unitPrice must not be null");
                  }

                  return new OrderItem(
                      UUID.randomUUID(),
                      item.catalogItemId(),
                      description,
                      item.quantity(),
                      new Money(unitPrice),
                      new Money(
                          item.discountAmount() == null
                              ? java.math.BigDecimal.ZERO
                              : item.discountAmount()));
                })
            .toList();

    var order =
        Order.createDirect(
            command.customerId(),
            command.createdBy(),
            command.dueDate(),
            command.paymentTerms(),
            items,
            OffsetDateTime.now(clock));
    return orderRepository.save(order);
  }
}
