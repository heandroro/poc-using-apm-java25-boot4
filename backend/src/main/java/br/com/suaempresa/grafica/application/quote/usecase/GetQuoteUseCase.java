package br.com.suaempresa.grafica.application.quote.usecase;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class GetQuoteUseCase {

    private final QuoteRepository quoteRepository;

    public GetQuoteUseCase(QuoteRepository quoteRepository) {
        this.quoteRepository = Objects.requireNonNull(quoteRepository, "quoteRepository must not be null");
    }

    public Quote execute(UUID quoteId) {
        Objects.requireNonNull(quoteId, "quoteId must not be null");
        return quoteRepository.findById(quoteId)
                .orElseThrow(() -> new NoSuchElementException("quote not found"));
    }
}