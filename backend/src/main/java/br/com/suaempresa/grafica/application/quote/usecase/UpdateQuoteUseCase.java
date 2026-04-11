package br.com.suaempresa.grafica.application.quote.usecase;

import br.com.suaempresa.grafica.application.quote.dto.UpdateQuoteCommand;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class UpdateQuoteUseCase {

  private final QuoteRepository quoteRepository;
  private final CatalogItemRepository catalogItemRepository;
  private final CustomerRepository customerRepository;
  private final Clock clock;

  public UpdateQuoteUseCase(
      QuoteRepository quoteRepository,
      CatalogItemRepository catalogItemRepository,
      CustomerRepository customerRepository,
      Clock clock) {
    this.quoteRepository =
        Objects.requireNonNull(quoteRepository, "quoteRepository must not be null");
    this.catalogItemRepository =
        Objects.requireNonNull(catalogItemRepository, "catalogItemRepository must not be null");
    this.customerRepository =
        Objects.requireNonNull(customerRepository, "customerRepository must not be null");
    this.clock = Objects.requireNonNull(clock, "clock must not be null");
  }

  public br.com.suaempresa.grafica.domain.quote.model.Quote execute(UpdateQuoteCommand command) {
    Objects.requireNonNull(command, "command must not be null");
    var quote =
        quoteRepository
            .findById(command.quoteId())
            .orElseThrow(() -> new NoSuchElementException("quote not found"));

    var customer =
        customerRepository
            .findById(command.customerId())
            .orElseThrow(() -> new NoSuchElementException("customer not found"));
    if (!customer.active()) {
      throw new IllegalStateException("inactive customer cannot receive quotes");
    }

    var items =
        command.items().stream()
            .map(
                item -> {
                  var catalogItem =
                      item.catalogItemId() == null
                          ? null
                          : catalogItemRepository
                              .findById(item.catalogItemId())
                              .orElseThrow(
                                  () -> new NoSuchElementException("catalog item not found"));
                  if (catalogItem != null && !catalogItem.active()) {
                    throw new IllegalStateException("inactive catalog item cannot be quoted");
                  }

                  var description = item.description();
                  if ((description == null || description.isBlank()) && catalogItem != null) {
                    description = catalogItem.name();
                  }
                  if (description == null || description.isBlank()) {
                    throw new IllegalArgumentException("description must not be blank");
                  }

                  var unitPrice = item.unitPrice();
                  if (unitPrice == null && catalogItem != null) {
                    unitPrice = catalogItem.basePrice();
                  }
                  if (unitPrice == null) {
                    throw new IllegalArgumentException("unitPrice must not be null");
                  }

                  return new QuoteItem(
                      UUID.randomUUID(),
                      item.catalogItemId(),
                      description,
                      item.quantity(),
                      new Money(unitPrice),
                      new Money(
                          item.discountAmount() == null
                              ? java.math.BigDecimal.ZERO
                              : item.discountAmount()));
                })
            .toList();

    var updated = quote.update(command.customerId(), items, OffsetDateTime.now(clock));
    return quoteRepository.save(updated);
  }
}
