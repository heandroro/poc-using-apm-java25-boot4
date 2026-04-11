package br.com.suaempresa.grafica.adapter.in.web.quote;

import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.order.dto.ConvertQuoteToOrderCommand;
import br.com.suaempresa.grafica.application.order.usecase.ConvertQuoteToOrderUseCase;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quotes")
public class QuoteOrderController {

  private final ConvertQuoteToOrderUseCase convertQuoteToOrderUseCase;
  private final GetCatalogItemUseCase getCatalogItemUseCase;

  public QuoteOrderController(
      ConvertQuoteToOrderUseCase convertQuoteToOrderUseCase,
      GetCatalogItemUseCase getCatalogItemUseCase) {
    this.convertQuoteToOrderUseCase = convertQuoteToOrderUseCase;
    this.getCatalogItemUseCase = getCatalogItemUseCase;
  }

  @PostMapping("/{quoteId}/convert-to-order")
  ResponseEntity<QuoteResponses.OrderResponse> convertToOrder(
      @PathVariable UUID quoteId,
      @Valid @RequestBody QuoteRequests.ConvertQuoteToOrderRequest request) {
    var order =
        convertQuoteToOrderUseCase.execute(
            new ConvertQuoteToOrderCommand(quoteId, request.dueDate(), request.paymentTerms()));
    return ResponseEntity.created(URI.create("/api/orders/" + order.id()))
        .body(toOrderResponse(order));
  }

  private QuoteResponses.OrderResponse toOrderResponse(
      br.com.suaempresa.grafica.domain.order.model.Order order) {
    return QuoteResponses.fromOrder(order, this::resolveCatalogItemSummary);
  }

  private QuoteResponses.CatalogItemSummary resolveCatalogItemSummary(UUID catalogItemId) {
    if (catalogItemId == null) {
      return null;
    }
    return QuoteResponses.CatalogItemSummary.from(getCatalogItemUseCase.execute(catalogItemId));
  }
}
