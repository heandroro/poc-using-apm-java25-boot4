package br.com.suaempresa.grafica.adapter.out.persistence.jpa.quote;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class QuoteJpaRepositoryAdapter implements QuoteRepository {

    private final SpringDataQuoteJpaRepository repository;

    public QuoteJpaRepositoryAdapter(SpringDataQuoteJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Quote> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    private Quote toDomain(QuoteJpaEntity entity) {
        var items = entity.getItems().stream()
                .map(item -> new QuoteItem(
                        item.getId(),
                        item.getCatalogItemId(),
                        item.getDescription(),
                        item.getQuantity().intValueExact(),
                        new Money(item.getUnitPrice()),
                        new Money(item.getDiscountAmount())))
                .toList();
        return new Quote(
                entity.getId(),
                entity.getCustomerId(),
                entity.getCreatedBy(),
                entity.getStatus(),
                items,
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}