package br.com.suaempresa.grafica.application.quote.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteCommand;
import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteItemCommand;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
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
class CreateQuoteUseCaseTest {

  @Mock private QuoteRepository quoteRepository;
  @Mock private CatalogItemRepository catalogItemRepository;
  @Mock private CustomerRepository customerRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_create_quote_when_valid() {
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(quoteRepository.save(any(Quote.class))).willAnswer(inv -> inv.getArgument(0));

    var items =
        List.of(
            new CreateQuoteItemCommand(
                null, "Cartão de Visita", 100, new BigDecimal("50.00"), BigDecimal.ZERO));
    var command = new CreateQuoteCommand(customerId, UUID.randomUUID(), items);
    var useCase =
        new CreateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.items()).hasSize(1);
    assertThat(result.customerId()).isEqualTo(customerId);
  }

  @Test
  void should_resolve_description_from_catalog_when_blank() {
    var customerId = UUID.randomUUID();
    var catalogItemId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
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
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    given(quoteRepository.save(any(Quote.class))).willAnswer(inv -> inv.getArgument(0));

    var items = List.of(new CreateQuoteItemCommand(catalogItemId, null, 50, null, null));
    var command = new CreateQuoteCommand(customerId, UUID.randomUUID(), items);
    var useCase =
        new CreateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.items().getFirst().description()).isEqualTo("Folder A4");
  }

  @Test
  void should_throw_when_customer_not_found() {
    var customerId = UUID.randomUUID();
    given(customerRepository.findById(customerId)).willReturn(Optional.empty());
    var items =
        List.of(
            new CreateQuoteItemCommand(null, "Item", 1, new BigDecimal("10.00"), BigDecimal.ZERO));
    var command = new CreateQuoteCommand(customerId, UUID.randomUUID(), items);
    var useCase =
        new CreateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("customer not found");
  }

  @Test
  void should_throw_when_customer_inactive() {
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    customer.deactivate(now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var items =
        List.of(
            new CreateQuoteItemCommand(null, "Item", 1, new BigDecimal("10.00"), BigDecimal.ZERO));
    var command = new CreateQuoteCommand(customerId, UUID.randomUUID(), items);
    var useCase =
        new CreateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("inactive customer cannot receive quotes");
  }

  @Test
  void should_throw_when_inactive_catalog_item() {
    var customerId = UUID.randomUUID();
    var catalogItemId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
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
    catalogItem = catalogItem.deactivate(now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    var items =
        List.of(
            new CreateQuoteItemCommand(
                catalogItemId, "Item", 1, new BigDecimal("10.00"), BigDecimal.ZERO));
    var command = new CreateQuoteCommand(customerId, UUID.randomUUID(), items);
    var useCase =
        new CreateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("inactive catalog item cannot be quoted");
  }

  @Test
  void should_throw_when_catalog_item_not_found() {
    var customerId = UUID.randomUUID();
    var catalogItemId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.empty());
    var items = List.of(new CreateQuoteItemCommand(catalogItemId, null, 1, null, null));
    var command = new CreateQuoteCommand(customerId, UUID.randomUUID(), items);
    var useCase =
        new CreateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("catalog item not found");
  }

  @Test
  void should_throw_when_description_is_blank_without_catalog_item() {
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var items =
        List.of(new CreateQuoteItemCommand(null, " ", 1, new BigDecimal("10.00"), BigDecimal.ZERO));
    var command = new CreateQuoteCommand(customerId, UUID.randomUUID(), items);
    var useCase =
        new CreateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("description must not be blank");
  }

  @Test
  void should_throw_when_unit_price_is_null_without_catalog_item() {
    var customerId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var customer =
        Customer.create(
            customerId,
            CustomerType.PERSON,
            "Customer",
            null,
            new DocumentNumber("12345678901"),
            now);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var items = List.of(new CreateQuoteItemCommand(null, "Item", 1, null, BigDecimal.ZERO));
    var command = new CreateQuoteCommand(customerId, UUID.randomUUID(), items);
    var useCase =
        new CreateQuoteUseCase(
            quoteRepository, catalogItemRepository, customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("unitPrice must not be null");
  }
}
