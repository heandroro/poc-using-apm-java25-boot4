package br.com.suaempresa.grafica.application.order.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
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
class DeliverOrderUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

    @Test
    void should_deliver_ready_order() {
        var now = OffsetDateTime.now(FIXED_CLOCK);
        var items = List.of(new OrderItem(UUID.randomUUID(), null, "Item", 1,
                Money.of("10.00"), Money.of("0.00")));
        var order = Order.createDirect(UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.of(2026, 5, 1), "30 dias", items, now);
        order.approve(now);
        order.startProduction(now);
        order.markReady(now);
        given(orderRepository.findById(order.id())).willReturn(Optional.of(order));
        given(orderRepository.save(any(Order.class))).willAnswer(inv -> inv.getArgument(0));
        var useCase = new DeliverOrderUseCase(orderRepository, FIXED_CLOCK);

        var result = useCase.execute(order.id());

        assertThat(result.status()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    void should_throw_when_order_not_found() {
        var orderId = UUID.randomUUID();
        given(orderRepository.findById(orderId)).willReturn(Optional.empty());
        var useCase = new DeliverOrderUseCase(orderRepository, FIXED_CLOCK);

        assertThatThrownBy(() -> useCase.execute(orderId))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("order not found");
    }
}
