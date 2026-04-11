package br.com.suaempresa.grafica.adapter.out.persistence.jpa.quote;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.math.BigDecimal;
import java.util.List;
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

    @Override
    public List<Quote> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public Quote save(Quote quote) {
        var entity = new QuoteJpaEntity(
                quote.id(),
                quote.customerId(),
                quote.createdBy(),
                quote.status(),
                null,
                subtotalOf(quote),
                discountOf(quote),
                quote.totalAmount().amount(),
                null,
                quote.createdAt(),
                quote.updatedAt());
        var items = quote.items().stream()
                .map(item -> new QuoteItemJpaEntity(
                        item.id(),
                        entity,
                        item.catalogItemId(),
                        item.description(),
                        BigDecimal.valueOf(item.quantity()),
                        item.unitPrice().amount(),
                        item.discountAmount().amount(),
                        item.totalAmount().amount(),
                        null))
                .toList();
        entity.setItems(items);
        return toDomain(repository.save(entity));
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

    private BigDecimal subtotalOf(Quote quote) {
        return quote.items().stream()
                .map(item -> item.unitPrice().amount().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal discountOf(Quote quote) {
        return quote.items().stream()
                .map(item -> item.discountAmount().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}