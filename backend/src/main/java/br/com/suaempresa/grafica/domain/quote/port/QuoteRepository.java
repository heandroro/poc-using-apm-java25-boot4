package br.com.suaempresa.grafica.domain.quote.port;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuoteRepository {

    Optional<Quote> findById(UUID id);

    List<Quote> findAll();

    Quote save(Quote quote);
}