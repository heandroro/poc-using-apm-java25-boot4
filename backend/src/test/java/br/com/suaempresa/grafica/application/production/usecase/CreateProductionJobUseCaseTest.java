package br.com.suaempresa.grafica.application.production.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.production.dto.CreateProductionJobCommand;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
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
class CreateProductionJobUseCaseTest {

  @Mock private OrderRepository orderRepository;
  @Mock private ProductionJobRepository productionJobRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_create_production_job_for_approved_order() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(
                new OrderItem(
                    UUID.randomUUID(), null, "Item", 2, Money.of("10.00"), Money.of("0.00"))),
            now);
    order.approve(now);
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(productionJobRepository.findByOrderId(order.id())).willReturn(Optional.empty());
    given(productionJobRepository.save(any(ProductionJob.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new CreateProductionJobCommand(order.id(), now.plusDays(1), now.plusDays(2), "notes");
    var useCase =
        new CreateProductionJobUseCase(orderRepository, productionJobRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.orderId()).isEqualTo(order.id());
    assertThat(result.items()).hasSize(1);
  }

  @Test
  void should_throw_when_order_not_found() {
    var orderId = UUID.randomUUID();
    given(orderRepository.findById(orderId)).willReturn(Optional.empty());
    var command =
        new CreateProductionJobCommand(
            orderId, OffsetDateTime.now(), OffsetDateTime.now().plusDays(1), null);
    var useCase =
        new CreateProductionJobUseCase(orderRepository, productionJobRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("order not found");
  }

  @Test
  void should_throw_when_order_not_approved() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(
                new OrderItem(
                    UUID.randomUUID(), null, "Item", 2, Money.of("10.00"), Money.of("0.00"))),
            now);
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    var command =
        new CreateProductionJobCommand(order.id(), now.plusDays(1), now.plusDays(2), null);
    var useCase =
        new CreateProductionJobUseCase(orderRepository, productionJobRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("only approved orders can create production jobs");
  }
}
