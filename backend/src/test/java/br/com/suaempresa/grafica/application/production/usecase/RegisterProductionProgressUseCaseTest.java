package br.com.suaempresa.grafica.application.production.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemMaterialsUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.RegisterInventoryMovementUseCase;
import br.com.suaempresa.grafica.application.production.dto.RegisterProductionProgressCommand;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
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
class RegisterProductionProgressUseCaseTest {

  @Mock private ProductionJobRepository productionJobRepository;
  @Mock private OrderRepository orderRepository;
  @Mock private ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase;
  @Mock private RegisterInventoryMovementUseCase registerInventoryMovementUseCase;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_register_progress_and_consume_materials_when_order_item_has_catalog_item() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var catalogItemId = UUID.randomUUID();
    var orderItem =
        new OrderItem(
            UUID.randomUUID(), catalogItemId, "Item", 10, Money.of("10.00"), Money.of("0.00"));
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(orderItem),
            now);
    var jobItem =
        new ProductionJobItem(
            UUID.randomUUID(),
            orderItem.id(),
            ProductionJobItemStatus.PENDING,
            BigDecimal.TEN,
            BigDecimal.ZERO,
            null);
    var job =
        ProductionJob.restore(
            UUID.randomUUID(),
            order.id(),
            ProductionJobStatus.STARTED,
            now,
            now.plusDays(1),
            now,
            null,
            null,
            now,
            now,
            List.of(jobItem));
    given(productionJobRepository.findById(job.id())).willReturn(Optional.of(job));
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(listCatalogItemMaterialsUseCase.execute(catalogItemId))
        .willReturn(
            List.of(
                new CatalogItemMaterialView(
                    UUID.randomUUID(),
                    catalogItemId,
                    UUID.randomUUID(),
                    "MAT-1",
                    "Papel",
                    "kg",
                    new BigDecimal("0.50"),
                    now)));
    given(productionJobRepository.update(any(ProductionJob.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new RegisterProductionProgressCommand(
            job.id(), jobItem.id(), new BigDecimal("2"), "progress");
    var useCase =
        new RegisterProductionProgressUseCase(
            productionJobRepository,
            orderRepository,
            listCatalogItemMaterialsUseCase,
            registerInventoryMovementUseCase,
            FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.items().getFirst().quantityDone()).isEqualByComparingTo(new BigDecimal("2"));
  }

  @Test
  void should_throw_when_job_not_found() {
    var jobId = UUID.randomUUID();
    given(productionJobRepository.findById(jobId)).willReturn(Optional.empty());
    var command =
        new RegisterProductionProgressCommand(jobId, UUID.randomUUID(), BigDecimal.ONE, null);
    var useCase =
        new RegisterProductionProgressUseCase(
            productionJobRepository,
            orderRepository,
            listCatalogItemMaterialsUseCase,
            registerInventoryMovementUseCase,
            FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("production job not found");
  }

  @Test
  void should_register_progress_without_consuming_materials_when_order_item_has_no_catalog_item() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var orderItem =
        new OrderItem(UUID.randomUUID(), null, "Item", 10, Money.of("10.00"), Money.of("0.00"));
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(orderItem),
            now);
    var jobItem =
        new ProductionJobItem(
            UUID.randomUUID(),
            orderItem.id(),
            ProductionJobItemStatus.PENDING,
            BigDecimal.TEN,
            BigDecimal.ZERO,
            null);
    var job =
        ProductionJob.restore(
            UUID.randomUUID(),
            order.id(),
            ProductionJobStatus.STARTED,
            now,
            now.plusDays(1),
            now,
            null,
            null,
            now,
            now,
            List.of(jobItem));
    given(productionJobRepository.findById(job.id())).willReturn(Optional.of(job));
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(productionJobRepository.update(any(ProductionJob.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new RegisterProductionProgressCommand(job.id(), jobItem.id(), BigDecimal.ONE, null);
    var useCase =
        new RegisterProductionProgressUseCase(
            productionJobRepository,
            orderRepository,
            listCatalogItemMaterialsUseCase,
            registerInventoryMovementUseCase,
            FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.items().getFirst().quantityDone()).isEqualByComparingTo(BigDecimal.ONE);
  }
}
