package br.com.suaempresa.grafica.application.finance.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.finance.dto.CreateReceivablesCommand;
import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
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
class CreateReceivablesForOrderUseCaseTest {

  @Mock private ReceivableRepository receivableRepository;
  @Mock private OrderRepository orderRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_create_receivables_when_installments_match_order_total() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(
                new OrderItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("100.00"), Money.of("0.00"))),
            now);
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(receivableRepository.findByOrderId(order.id())).willReturn(List.of());
    given(receivableRepository.saveAll(any())).willAnswer(inv -> inv.getArgument(0));
    var command =
        new CreateReceivablesCommand(
            order.id(),
            LocalDate.of(2026, 4, 10),
            List.of(
                new CreateReceivablesCommand.InstallmentCommand(
                    1, LocalDate.of(2026, 5, 10), new BigDecimal("60.00")),
                new CreateReceivablesCommand.InstallmentCommand(
                    2, LocalDate.of(2026, 6, 10), new BigDecimal("40.00"))),
            "notes");
    var useCase =
        new CreateReceivablesForOrderUseCase(receivableRepository, orderRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result).hasSize(2);
  }

  @Test
  void should_throw_when_order_not_found() {
    var orderId = UUID.randomUUID();
    given(orderRepository.findById(orderId)).willReturn(Optional.empty());
    var command =
        new CreateReceivablesCommand(
            orderId,
            LocalDate.of(2026, 4, 10),
            List.of(
                new CreateReceivablesCommand.InstallmentCommand(
                    1, LocalDate.of(2026, 5, 10), new BigDecimal("100.00"))),
            null);
    var useCase =
        new CreateReceivablesForOrderUseCase(receivableRepository, orderRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("order not found");
  }

  @Test
  void should_throw_when_order_already_has_receivables() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(
                new OrderItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("100.00"), Money.of("0.00"))),
            now);
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(receivableRepository.findByOrderId(order.id()))
        .willReturn(
            List.of(
                Receivable.create(
                    UUID.randomUUID(),
                    order.id(),
                    1,
                    LocalDate.of(2026, 4, 10),
                    LocalDate.of(2026, 5, 10),
                    Money.of("100.00"),
                    null,
                    now)));
    var command =
        new CreateReceivablesCommand(
            order.id(),
            LocalDate.of(2026, 4, 10),
            List.of(
                new CreateReceivablesCommand.InstallmentCommand(
                    1, LocalDate.of(2026, 5, 10), new BigDecimal("100.00"))),
            null);
    var useCase =
        new CreateReceivablesForOrderUseCase(receivableRepository, orderRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("order already has receivables");
  }

  @Test
  void should_throw_when_installment_total_does_not_match_order_total() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(
                new OrderItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("100.00"), Money.of("0.00"))),
            now);
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(receivableRepository.findByOrderId(order.id())).willReturn(List.of());
    var command =
        new CreateReceivablesCommand(
            order.id(),
            LocalDate.of(2026, 4, 10),
            List.of(
                new CreateReceivablesCommand.InstallmentCommand(
                    1, LocalDate.of(2026, 5, 10), new BigDecimal("90.00"))),
            null);
    var useCase =
        new CreateReceivablesForOrderUseCase(receivableRepository, orderRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("installment total must match order total amount");
  }

  @Test
  void should_throw_when_installments_are_empty() {
    var command =
        new CreateReceivablesCommand(UUID.randomUUID(), LocalDate.of(2026, 4, 10), List.of(), null);
    var useCase =
        new CreateReceivablesForOrderUseCase(receivableRepository, orderRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("installments must not be empty");
  }

  @Test
  void should_throw_when_installment_number_is_duplicated() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(
                new OrderItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("100.00"), Money.of("0.00"))),
            now);
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(receivableRepository.findByOrderId(order.id())).willReturn(List.of());
    var command =
        new CreateReceivablesCommand(
            order.id(),
            LocalDate.of(2026, 4, 10),
            List.of(
                new CreateReceivablesCommand.InstallmentCommand(
                    1, LocalDate.of(2026, 5, 10), new BigDecimal("50.00")),
                new CreateReceivablesCommand.InstallmentCommand(
                    1, LocalDate.of(2026, 6, 10), new BigDecimal("50.00"))),
            null);
    var useCase =
        new CreateReceivablesForOrderUseCase(receivableRepository, orderRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("duplicated installment number");
  }

  @Test
  void should_use_current_date_when_issue_date_is_null() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var order =
        Order.createDirect(
            UUID.randomUUID(),
            UUID.randomUUID(),
            LocalDate.of(2026, 5, 1),
            "30 dias",
            List.of(
                new OrderItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("100.00"), Money.of("0.00"))),
            now);
    given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
    given(receivableRepository.findByOrderId(order.id())).willReturn(List.of());
    given(receivableRepository.saveAll(any())).willAnswer(inv -> inv.getArgument(0));
    var command =
        new CreateReceivablesCommand(
            order.id(),
            null,
            List.of(
                new CreateReceivablesCommand.InstallmentCommand(
                    1, LocalDate.of(2026, 5, 10), new BigDecimal("100.00"))),
            null);
    var useCase =
        new CreateReceivablesForOrderUseCase(receivableRepository, orderRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.getFirst().issueDate()).isEqualTo(now.toLocalDate());
  }
}
