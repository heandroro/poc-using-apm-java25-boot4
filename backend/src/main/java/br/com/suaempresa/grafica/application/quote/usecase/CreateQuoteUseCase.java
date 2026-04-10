package br.com.suaempresa.grafica.application.quote.usecase;

import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteCommand;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

public final class CreateQuoteUseCase {

    private final QuoteRepository quoteRepository;
    private final CustomerRepository customerRepository;
    private final Clock clock;

    public CreateQuoteUseCase(
            QuoteRepository quoteRepository,
            CustomerRepository customerRepository,
            Clock clock) {
        this.quoteRepository = Objects.requireNonNull(quoteRepository, "quoteRepository must not be null");
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Quote execute(CreateQuoteCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        var customer = customerRepository.findById(command.customerId())
                .orElseThrow(() -> new NoSuchElementException("customer not found"));
        if (!customer.active()) {
            throw new IllegalStateException("inactive customer cannot receive quotes");
        }

        var now = OffsetDateTime.now(clock);
        var items = command.items().stream()
                .map(item -> new QuoteItem(
                        UUID.randomUUID(),
                        item.catalogItemId(),
                        item.description(),
                        item.quantity(),
                        new Money(item.unitPrice()),
                        new Money(item.discountAmount() == null ? java.math.BigDecimal.ZERO : item.discountAmount())))
                .toList();

        var quote = Quote.create(UUID.randomUUID(), command.customerId(), command.createdBy(), items, now);
        return quoteRepository.save(quote);
    }
}