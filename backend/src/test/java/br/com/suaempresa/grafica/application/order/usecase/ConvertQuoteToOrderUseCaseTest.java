package br.com.suaempresa.grafica.application.order.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import br.com.suaempresa.grafica.application.order.dto.ConvertQuoteToOrderCommand;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.model.QuoteStatus;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConvertQuoteToOrderUseCaseTest {

  @Mock private QuoteRepository quoteRepository;

  @Mock private OrderRepository orderRepository;

  @Test
  void should_convert_approved_quote_to_order_when_quote_was_not_converted() {
    var quoteId = UUID.randomUUID();
    var quote = approvedQuote(quoteId);
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
    given(orderRepository.findByQuoteId(quoteId)).willReturn(Optional.empty());
    given(orderRepository.save(any(Order.class)))
        .willAnswer(invocation -> invocation.getArgument(0));
    var useCase = new ConvertQuoteToOrderUseCase(quoteRepository, orderRepository, fixedClock());

    var result =
        useCase.execute(
            new ConvertQuoteToOrderCommand(quoteId, LocalDate.of(2026, 4, 20), "30/70"));

    assertThat(result.quoteId()).isEqualTo(quoteId);
    assertThat(result.items()).hasSize(1);
    assertThat(result.totalAmount().amount()).hasToString("100.00");
    verify(orderRepository).save(any(Order.class));
  }

  @Test
  void should_throw_exception_when_quote_was_already_converted() {
    var quoteId = UUID.randomUUID();
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(approvedQuote(quoteId)));
    given(orderRepository.findByQuoteId(quoteId)).willReturn(Optional.of(anyOrder()));
    var useCase = new ConvertQuoteToOrderUseCase(quoteRepository, orderRepository, fixedClock());

    assertThatThrownBy(
            () ->
                useCase.execute(
                    new ConvertQuoteToOrderCommand(quoteId, LocalDate.of(2026, 4, 20), "30/70")))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("quote already converted to order");
  }

  private Quote approvedQuote(UUID quoteId) {
    var now = OffsetDateTime.now(fixedClock());
    var item =
        new QuoteItem(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "Cartao de visita",
            10,
            Money.of("10.00"),
            Money.zero());
    return new Quote(
        quoteId,
        UUID.randomUUID(),
        UUID.randomUUID(),
        QuoteStatus.APPROVED,
        List.of(item),
        now,
        now);
  }

  private Order anyOrder() {
    return Order.createFromApprovedQuote(
        approvedQuote(UUID.randomUUID()),
        LocalDate.of(2026, 4, 20),
        "30/70",
        OffsetDateTime.now(fixedClock()));
  }

  private Clock fixedClock() {
    return Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);
  }
}
