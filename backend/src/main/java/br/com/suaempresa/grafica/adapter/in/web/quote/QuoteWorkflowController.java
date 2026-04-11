package br.com.suaempresa.grafica.adapter.in.web.quote;

import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ApproveQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ExpireQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.RejectQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.SendQuoteUseCase;
import java.util.UUID;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quotes")
public class QuoteWorkflowController {

  private final SendQuoteUseCase sendQuoteUseCase;
  private final ApproveQuoteUseCase approveQuoteUseCase;
  private final ExpireQuoteUseCase expireQuoteUseCase;
  private final RejectQuoteUseCase rejectQuoteUseCase;
  private final GetCatalogItemUseCase getCatalogItemUseCase;

  public QuoteWorkflowController(
      SendQuoteUseCase sendQuoteUseCase,
      ApproveQuoteUseCase approveQuoteUseCase,
      ExpireQuoteUseCase expireQuoteUseCase,
      RejectQuoteUseCase rejectQuoteUseCase,
      GetCatalogItemUseCase getCatalogItemUseCase) {
    this.sendQuoteUseCase = sendQuoteUseCase;
    this.approveQuoteUseCase = approveQuoteUseCase;
    this.expireQuoteUseCase = expireQuoteUseCase;
    this.rejectQuoteUseCase = rejectQuoteUseCase;
    this.getCatalogItemUseCase = getCatalogItemUseCase;
  }

  @PostMapping("/{quoteId}/send")
  QuoteResponses.QuoteResponse send(@PathVariable UUID quoteId) {
    return toQuoteResponse(sendQuoteUseCase.execute(quoteId));
  }

  @PostMapping("/{quoteId}/approve")
  QuoteResponses.QuoteResponse approve(@PathVariable UUID quoteId) {
    return toQuoteResponse(approveQuoteUseCase.execute(quoteId));
  }

  @PatchMapping("/{quoteId}/expire")
  QuoteResponses.QuoteResponse expire(@PathVariable UUID quoteId) {
    return toQuoteResponse(expireQuoteUseCase.execute(quoteId));
  }

  @PatchMapping("/{quoteId}/reject")
  QuoteResponses.QuoteResponse reject(@PathVariable UUID quoteId) {
    return toQuoteResponse(rejectQuoteUseCase.execute(quoteId));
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
