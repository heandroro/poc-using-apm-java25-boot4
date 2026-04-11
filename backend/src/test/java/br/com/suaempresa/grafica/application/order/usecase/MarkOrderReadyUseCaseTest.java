package br.com.suaempresa.grafica.application.order.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItem;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItemStatus;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobStatus;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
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
class MarkOrderReadyUseCaseTest {

  @Mock private OrderRepository orderRepository;
  @Mock private ProductionJobRepository productionJobRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_mark_ready_when_production_finished() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var orderItemId = UUID.randomUUID();
    var items =
        List.of(new OrderItem(orderItemId, null, "Item", 1, Money.of("10.00"), Money.of("0.00")));
    var order =
        Order.createDirect(
            UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items, now);
    order.approve(now);
    order.startProduction(now);

    var jobItems =
        List.of(
            new ProductionJobItem(
                UUID.randomUUID(),
                orderItemId,
                ProductionJobItemStatus.DONE,
                BigDecimal.ONE,
                BigDecimal.ONE,
                null));
    var job =
        ProductionJob.restore(
            UUID.randomUUID(),
            order.id(),
            ProductionJobStatus.FINISHED,
            now,
            now,
            now,
            now,
            "notes",
            now,
            now,
            jobItems);

    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(productionJobRepository.findByOrderId(order.id())).willReturn(Optional.of(job));
    given(orderRepository.save(any(Order.class))).willAnswer(inv -> inv.getArgument(0));
    var useCase = new MarkOrderReadyUseCase(orderRepository, productionJobRepository, FIXED_CLOCK);

    var result = useCase.execute(order.id());

    assertThat(result.status()).isEqualTo(OrderStatus.READY);
  }

  @Test
  void should_throw_when_production_not_finished() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var orderItemId = UUID.randomUUID();
    var items =
        List.of(new OrderItem(orderItemId, null, "Item", 1, Money.of("10.00"), Money.of("0.00")));
    var order =
        Order.createDirect(
            UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2026, 5, 1), "30 dias", items, now);
    order.approve(now);
    order.startProduction(now);

    var jobItems =
        List.of(
            new ProductionJobItem(
                UUID.randomUUID(),
                orderItemId,
                ProductionJobItemStatus.PENDING,
                BigDecimal.ONE,
                BigDecimal.ZERO,
                null));
    var job =
        ProductionJob.restore(
            UUID.randomUUID(),
            order.id(),
            ProductionJobStatus.STARTED,
            now,
            now,
            now,
            null,
            "notes",
            now,
            now,
            jobItems);

    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(productionJobRepository.findByOrderId(order.id())).willReturn(Optional.of(job));
    var useCase = new MarkOrderReadyUseCase(orderRepository, productionJobRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(order.id()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("order can only be marked ready after production is finished");
  }

  @Test
  void should_throw_when_order_not_found() {
    var orderId = UUID.randomUUID();
    given(orderRepository.findById(orderId)).willReturn(Optional.empty());
    var useCase = new MarkOrderReadyUseCase(orderRepository, productionJobRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(orderId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("order not found");
  }
}
