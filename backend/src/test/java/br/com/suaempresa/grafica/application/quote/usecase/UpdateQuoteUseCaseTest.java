package br.com.suaempresa.grafica.application.quote.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteItemCommand;
import br.com.suaempresa.grafica.application.quote.dto.UpdateQuoteCommand;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpdateQuoteUseCaseTest {

  @Mock private QuoteRepository quoteRepository;
  @Mock private CatalogItemRepository catalogItemRepository;
  @Mock private CustomerRepository customerRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_update_quote_when_valid() {
    var quoteId = UUID.randomUUID();
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var items =
        List.of(
            new QuoteItem(
                UUID.randomUUID(), null, "OldItem", 1, Money.of("10.00"), Money.of("0.00")));
    var quote = Quote.create(quoteId, customerId, UUID.randomUUID(), items, now);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(quoteRepository.save(any(Quote.class))).willAnswer(inv -> inv.getArgument(0));
    var newItems =
        List.of(
            new CreateQuoteItemCommand(
                null, "NewItem", 5, new BigDecimal("20.00"), BigDecimal.ZERO));
    var command = new UpdateQuoteCommand(quoteId, customerId, newItems);
    var useCase =
        new UpdateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.items()).hasSize(1);
    assertThat(result.items().getFirst().description()).isEqualTo("NewItem");
  }

  @Test
  void should_throw_when_quote_not_found() {
    var quoteId = UUID.randomUUID();
    given(quoteRepository.findById(quoteId)).willReturn(Optional.empty());
    var command =
        new UpdateQuoteCommand(
            quoteId,
            UUID.randomUUID(),
            List.of(
                new CreateQuoteItemCommand(
                    null, "Item", 1, new BigDecimal("10.00"), BigDecimal.ZERO)));
    var useCase =
        new UpdateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("quote not found");
  }

  @Test
  void should_throw_when_customer_inactive() {
    var quoteId = UUID.randomUUID();
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var items =
        List.of(
            new QuoteItem(UUID.randomUUID(), null, "Item", 1, Money.of("10.00"), Money.of("0.00")));
    var quote = Quote.create(quoteId, customerId, UUID.randomUUID(), items, now);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    customer.deactivate(now);
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var command =
        new UpdateQuoteCommand(
            quoteId,
            customerId,
            List.of(
                new CreateQuoteItemCommand(
                    null, "Item", 1, new BigDecimal("10.00"), BigDecimal.ZERO)));
    var useCase =
        new UpdateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("inactive customer cannot receive quotes");
  }

  @Test
  void should_throw_when_customer_not_found() {
    var quoteId = UUID.randomUUID();
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var quote =
        Quote.create(
            quoteId,
            customerId,
            UUID.randomUUID(),
            List.of(
                new QuoteItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("10.00"), Money.of("0.00"))),
            now);
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
    given(customerRepository.findById(customerId)).willReturn(Optional.empty());
    var command =
        new UpdateQuoteCommand(
            quoteId,
            customerId,
            List.of(
                new CreateQuoteItemCommand(
                    null, "Item", 1, new BigDecimal("10.00"), BigDecimal.ZERO)));
    var useCase =
        new UpdateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("customer not found");
  }

  @Test
  void should_throw_when_catalog_item_not_found() {
    var quoteId = UUID.randomUUID();
    var customerId = UUID.randomUUID();
    var catalogItemId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var quote =
        Quote.create(
            quoteId,
            customerId,
            UUID.randomUUID(),
            List.of(
                new QuoteItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("10.00"), Money.of("0.00"))),
            now);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.empty());
    var command =
        new UpdateQuoteCommand(
            quoteId,
            customerId,
            List.of(new CreateQuoteItemCommand(catalogItemId, null, 1, null, BigDecimal.ZERO)));
    var useCase =
        new UpdateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("catalog item not found");
  }

  @Test
  void should_throw_when_catalog_item_inactive() {
    var quoteId = UUID.randomUUID();
    var customerId = UUID.randomUUID();
    var catalogItemId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var quote =
        Quote.create(
            quoteId,
            customerId,
            UUID.randomUUID(),
            List.of(
                new QuoteItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("10.00"), Money.of("0.00"))),
            now);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    var catalogItem =
        CatalogItem.create(
                catalogItemId,
                CatalogItemType.PRODUCT,
                "SKU-001",
                "Folder A4",
                "Desc",
                "un",
                new BigDecimal("25.00"),
                5,
                now)
            .deactivate(now);
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    var command =
        new UpdateQuoteCommand(
            quoteId,
            customerId,
            List.of(new CreateQuoteItemCommand(catalogItemId, null, 1, null, BigDecimal.ZERO)));
    var useCase =
        new UpdateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("inactive catalog item cannot be quoted");
  }

  @Test
  void should_throw_when_description_is_blank_without_catalog_item() {
    var quoteId = UUID.randomUUID();
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var quote =
        Quote.create(
            quoteId,
            customerId,
            UUID.randomUUID(),
            List.of(
                new QuoteItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("10.00"), Money.of("0.00"))),
            now);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var command =
        new UpdateQuoteCommand(
            quoteId,
            customerId,
            List.of(
                new CreateQuoteItemCommand(
                    null, " ", 1, new BigDecimal("10.00"), BigDecimal.ZERO)));
    var useCase =
        new UpdateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("description must not be blank");
  }

  @Test
  void should_throw_when_unit_price_is_null_without_catalog_item() {
    var quoteId = UUID.randomUUID();
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var quote =
        Quote.create(
            quoteId,
            customerId,
            UUID.randomUUID(),
            List.of(
                new QuoteItem(
                    UUID.randomUUID(), null, "Item", 1, Money.of("10.00"), Money.of("0.00"))),
            now);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var command =
        new UpdateQuoteCommand(
            quoteId,
            customerId,
            List.of(new CreateQuoteItemCommand(null, "Item", 1, null, BigDecimal.ZERO)));
    var useCase =
        new UpdateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("unitPrice must not be null");
  }

  @Test
  void should_resolve_description_and_price_from_catalog_item() {
    var quoteId = UUID.randomUUID();
    var customerId = UUID.randomUUID();
    var catalogItemId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var quote =
        Quote.create(
            quoteId,
            customerId,
            UUID.randomUUID(),
            List.of(
                new QuoteItem(
                    UUID.randomUUID(), null, "OldItem", 1, Money.of("10.00"), Money.of("0.00"))),
            now);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    var catalogItem =
        CatalogItem.create(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-001",
            "Folder A4",
            "Desc",
            "un",
            new BigDecimal("25.00"),
            5,
            now);
    given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    given(quoteRepository.save(any(Quote.class))).willAnswer(inv -> inv.getArgument(0));
    var command =
        new UpdateQuoteCommand(
            quoteId,
            customerId,
            List.of(new CreateQuoteItemCommand(catalogItemId, null, 2, null, null)));
    var useCase =
        new UpdateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.items().getFirst().description()).isEqualTo("Folder A4");
    assertThat(result.items().getFirst().unitPrice().amount())
        .isEqualByComparingTo(new BigDecimal("25.00"));
    assertThat(result.items().getFirst().discountAmount().amount())
        .isEqualByComparingTo(BigDecimal.ZERO);
  }
}
