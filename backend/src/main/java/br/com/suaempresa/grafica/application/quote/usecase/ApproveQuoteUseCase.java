package br.com.suaempresa.grafica.application.quote.usecase;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class ApproveQuoteUseCase {

    private final QuoteRepository quoteRepository;
    private final Clock clock;

    public ApproveQuoteUseCase(QuoteRepository quoteRepository, Clock clock) {
        this.quoteRepository = Objects.requireNonNull(quoteRepository, "quoteRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Quote execute(UUID quoteId) {
        Objects.requireNonNull(quoteId, "quoteId must not be null");
        var quote = quoteRepository.findById(quoteId)
                .orElseThrow(() -> new NoSuchElementException("quote not found"));
        quote.approve(OffsetDateTime.now(clock));
        return quoteRepository.save(quote);
    }
}