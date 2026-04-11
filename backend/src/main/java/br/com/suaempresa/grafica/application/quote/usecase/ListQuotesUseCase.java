package br.com.suaempresa.grafica.application.quote.usecase;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class ListQuotesUseCase {

    private final QuoteRepository quoteRepository;

    public ListQuotesUseCase(QuoteRepository quoteRepository) {
        this.quoteRepository = Objects.requireNonNull(quoteRepository, "quoteRepository must not be null");
    }

    public List<Quote> execute() {
        return quoteRepository.findAll();
    }
}