package br.com.suaempresa.grafica.application.order.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.order.dto.CreateOrderCommand;
import br.com.suaempresa.grafica.application.order.dto.CreateOrderItemCommand;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

  @Mock private OrderRepository orderRepository;
  @Mock private CatalogItemRepository catalogItemRepository;
  @Mock private CustomerRepository customerRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_create_order_when_valid() {
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(orderRepository.save(any(Order.class))).willAnswer(inv -> inv.getArgument(0));

    var items =
        List.of(
            new CreateOrderItemCommand(
                null, "Folder A4", 100, new BigDecimal("5.00"), BigDecimal.ZERO));
    var command =
        new CreateOrderCommand(
            customerId, UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items);
    var useCase =
        new CreateOrderUseCase(
            orderRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.items()).hasSize(1);
    assertThat(result.customerId()).isEqualTo(customerId);
  }

  @Test
  void should_resolve_description_from_catalog() {
    var customerId = UUID.randomUUID();
    var catalogItemId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    var catalogItem =
        CatalogItem.create(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-001",
            "Banner Roll",
            "Desc",
            "un",
            new BigDecimal("80.00"),
            3,
            now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    given(orderRepository.save(any(Order.class))).willAnswer(inv -> inv.getArgument(0));

    var items = List.of(new CreateOrderItemCommand(catalogItemId, null, 10, null, null));
    var command =
        new CreateOrderCommand(
            customerId, UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items);
    var useCase =
        new CreateOrderUseCase(
            orderRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.items().getFirst().description()).isEqualTo("Banner Roll");
  }

  @Test
  void should_throw_when_customer_not_found() {
    var customerId = UUID.randomUUID();
    given(customerRepository.findById(customerId)).willReturn(Optional.empty());
    var items =
        List.of(
            new CreateOrderItemCommand(null, "Item", 1, new BigDecimal("10.00"), BigDecimal.ZERO));
    var command =
        new CreateOrderCommand(
            customerId, UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items);
    var useCase =
        new CreateOrderUseCase(
            orderRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("customer not found");
  }

  @Test
  void should_throw_when_customer_inactive() {
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    customer.deactivate(now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var items =
        List.of(
            new CreateOrderItemCommand(null, "Item", 1, new BigDecimal("10.00"), BigDecimal.ZERO));
    var command =
        new CreateOrderCommand(
            customerId, UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items);
    var useCase =
        new CreateOrderUseCase(
            orderRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("inactive customer cannot receive orders");
  }

  @Test
  void should_throw_when_catalog_item_not_found() {
    var customerId = UUID.randomUUID();
    var catalogItemId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.empty());
    var items = List.of(new CreateOrderItemCommand(catalogItemId, null, 1, null, null));
    var command =
        new CreateOrderCommand(
            customerId, UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items);
    var useCase =
        new CreateOrderUseCase(
            orderRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("catalog item not found");
  }

  @Test
  void should_throw_when_catalog_item_inactive() {
    var customerId = UUID.randomUUID();
    var catalogItemId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    var catalogItem =
        CatalogItem.create(
                catalogItemId,
                CatalogItemType.PRODUCT,
                "SKU-001",
                "Banner Roll",
                "Desc",
                "un",
                new BigDecimal("80.00"),
                3,
                now)
            .deactivate(now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    var items = List.of(new CreateOrderItemCommand(catalogItemId, null, 1, null, null));
    var command =
        new CreateOrderCommand(
            customerId, UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items);
    var useCase =
        new CreateOrderUseCase(
            orderRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("inactive catalog item cannot be ordered");
  }

  @Test
  void should_throw_when_description_is_blank_without_catalog_item() {
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var items =
        List.of(new CreateOrderItemCommand(null, " ", 1, new BigDecimal("10.00"), BigDecimal.ZERO));
    var command =
        new CreateOrderCommand(
            customerId, UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items);
    var useCase =
        new CreateOrderUseCase(
            orderRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("description must not be blank");
  }

  @Test
  void should_throw_when_unit_price_is_null_without_catalog_item() {
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var items = List.of(new CreateOrderItemCommand(null, "Item", 1, null, BigDecimal.ZERO));
    var command =
        new CreateOrderCommand(
            customerId, UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items);
    var useCase =
        new CreateOrderUseCase(
            orderRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("unitPrice must not be null");
  }
}
