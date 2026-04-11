package br.com.suaempresa.grafica.application.order.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListOrdersUseCaseTest {

    @Mock
    private OrderRepository orderRepository;

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

    @Test
    void should_return_all_orders() {
        var now = OffsetDateTime.now(FIXED_CLOCK);
        var items = List.of(new OrderItem(UUID.randomUUID(), null, "Item", 1,
                Money.of("10.00"), Money.of("0.00")));
        var order = Order.createDirect(UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.of(2026, 5, 1), "30 dias", items, now);
        given(orderRepository.findAll()).willReturn(List.of(order));
        var useCase = new ListOrdersUseCase(orderRepository);

        var result = useCase.execute();

        assertThat(result).hasSize(1);
    }

    @Test
    void should_return_empty_list_when_no_orders() {
        given(orderRepository.findAll()).willReturn(List.of());
        var useCase = new ListOrdersUseCase(orderRepository);

        var result = useCase.execute();

        assertThat(result).isEmpty();
    }
}
