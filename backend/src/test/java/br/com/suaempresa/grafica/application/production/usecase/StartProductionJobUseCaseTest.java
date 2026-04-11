package br.com.suaempresa.grafica.application.production.usecase;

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
class StartProductionJobUseCaseTest {

  @Mock private ProductionJobRepository productionJobRepository;
  @Mock private OrderRepository orderRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_start_job_and_update_order_when_order_approved() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(
                new OrderItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("10.00"), Money.of("0.00"))),
            now);
    order.approve(now);
    var job =
        ProductionJob.create(
            UUID.randomUUID(),
            order.id(),
            now,
            now.plusDays(1),
            null,
            now,
            List.of(
                new ProductionJobItem(
                    UUID.randomUUID(),
                    order.items().getFirst().id(),
                    ProductionJobItemStatus.PENDING,
                    BigDecimal.ONE,
                    BigDecimal.ZERO,
                    null)));
    given(productionJobRepository.findById(job.id())).willReturn(Optional.of(job));
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(orderRepository.save(any(Order.class))).willAnswer(inv -> inv.getArgument(0));
    given(productionJobRepository.update(any(ProductionJob.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var useCase =
        new StartProductionJobUseCase(productionJobRepository, orderRepository, FIXED_CLOCK);

    var result = useCase.execute(job.id());

    assertThat(result.status()).isEqualTo(ProductionJobStatus.STARTED);
    assertThat(order.status()).isEqualTo(OrderStatus.IN_PRODUCTION);
  }

  @Test
  void should_throw_when_job_not_found() {
    var jobId = UUID.randomUUID();
    given(productionJobRepository.findById(jobId)).willReturn(Optional.empty());
    var useCase =
        new StartProductionJobUseCase(productionJobRepository, orderRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(jobId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("production job not found");
  }
}
