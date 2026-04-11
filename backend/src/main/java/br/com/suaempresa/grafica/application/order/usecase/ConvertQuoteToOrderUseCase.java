package br.com.suaempresa.grafica.application.order.usecase;

import br.com.suaempresa.grafica.application.order.dto.ConvertQuoteToOrderCommand;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class ConvertQuoteToOrderUseCase {

    private final QuoteRepository quoteRepository;
    private final OrderRepository orderRepository;
    private final Clock clock;

    public ConvertQuoteToOrderUseCase(QuoteRepository quoteRepository, OrderRepository orderRepository, Clock clock) {
        this.quoteRepository = Objects.requireNonNull(quoteRepository, "quoteRepository must not be null");
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Order execute(ConvertQuoteToOrderCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        var quote = quoteRepository.findById(command.quoteId())
                .orElseThrow(() -> new NoSuchElementException("quote not found"));

        orderRepository.findByQuoteId(command.quoteId())
                .ifPresent(existing -> {
                    throw new IllegalStateException("quote already converted to order");
                });

        var order = Order.createFromApprovedQuote(
                quote,
                command.dueDate(),
                command.paymentTerms(),
                OffsetDateTime.now(clock));
        return orderRepository.save(order);
    }
}