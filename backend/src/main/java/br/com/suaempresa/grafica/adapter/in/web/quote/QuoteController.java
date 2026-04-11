package br.com.suaempresa.grafica.adapter.in.web.quote;

import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteCommand;
import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteItemCommand;
import br.com.suaempresa.grafica.application.quote.dto.UpdateQuoteCommand;
import br.com.suaempresa.grafica.application.quote.usecase.CreateQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.GetQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ListQuotesUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.UpdateQuoteUseCase;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

  private final CreateQuoteUseCase createQuoteUseCase;
  private final GetQuoteUseCase getQuoteUseCase;
  private final ListQuotesUseCase listQuotesUseCase;
  private final GetCatalogItemUseCase getCatalogItemUseCase;
  private final UpdateQuoteUseCase updateQuoteUseCase;

  public QuoteController(
      CreateQuoteUseCase createQuoteUseCase,
      GetQuoteUseCase getQuoteUseCase,
      ListQuotesUseCase listQuotesUseCase,
      GetCatalogItemUseCase getCatalogItemUseCase,
      UpdateQuoteUseCase updateQuoteUseCase) {
    this.createQuoteUseCase = createQuoteUseCase;
    this.getQuoteUseCase = getQuoteUseCase;
    this.listQuotesUseCase = listQuotesUseCase;
    this.getCatalogItemUseCase = getCatalogItemUseCase;
    this.updateQuoteUseCase = updateQuoteUseCase;
  }

  @PostMapping
  ResponseEntity<QuoteResponses.QuoteResponse> create(
      @Valid @RequestBody QuoteRequests.CreateQuoteRequest request) {
    var quote =
        createQuoteUseCase.execute(
            new CreateQuoteCommand(
                request.customerId(),
                request.createdBy(),
                request.items().stream()
                    .map(
                        item ->
                            new CreateQuoteItemCommand(
                                item.catalogItemId(),
                                item.description(),
                                item.quantity(),
                                item.unitPrice(),
                                item.discountAmount()))
                    .toList()));
    return ResponseEntity.created(URI.create("/api/quotes/" + quote.id()))
        .body(toQuoteResponse(quote));
  }

  @GetMapping
  List<QuoteResponses.QuoteResponse> list() {
    return listQuotesUseCase.execute().stream().map(this::toQuoteResponse).toList();
  }

  @GetMapping("/{quoteId}")
  QuoteResponses.QuoteResponse getById(@PathVariable UUID quoteId) {
    return toQuoteResponse(getQuoteUseCase.execute(quoteId));
  }

  @PutMapping("/{quoteId}")
  QuoteResponses.QuoteResponse update(
      @PathVariable UUID quoteId, @Valid @RequestBody QuoteRequests.UpdateQuoteRequest request) {
    return toQuoteResponse(
        updateQuoteUseCase.execute(
            new UpdateQuoteCommand(
                quoteId,
                request.customerId(),
                request.items().stream()
                    .map(
                        item ->
                            new CreateQuoteItemCommand(
                                item.catalogItemId(),
                                item.description(),
                                item.quantity(),
                                item.unitPrice(),
                                item.discountAmount()))
                    .toList())));
  }

  private QuoteResponses.QuoteResponse toQuoteResponse(
      br.com.suaempresa.grafica.domain.quote.model.Quote quote) {
    return QuoteResponses.fromQuote(quote, this::resolveCatalogItemSummary);
  }

  private QuoteResponses.CatalogItemSummary resolveCatalogItemSummary(UUID catalogItemId) {
    if (catalogItemId == null) {
      return null;
    }
    return QuoteResponses.CatalogItemSummary.from(getCatalogItemUseCase.execute(catalogItemId));
  }
}
