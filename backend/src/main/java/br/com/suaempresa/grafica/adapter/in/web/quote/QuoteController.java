package br.com.suaempresa.grafica.adapter.in.web.quote;

import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteCommand;
import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteItemCommand;
import br.com.suaempresa.grafica.application.quote.usecase.CreateQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.GetQuoteUseCase;
import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.model.QuoteStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final CreateQuoteUseCase createQuoteUseCase;
    private final GetQuoteUseCase getQuoteUseCase;

    public QuoteController(CreateQuoteUseCase createQuoteUseCase, GetQuoteUseCase getQuoteUseCase) {
        this.createQuoteUseCase = createQuoteUseCase;
        this.getQuoteUseCase = getQuoteUseCase;
    }

    @PostMapping
    ResponseEntity<QuoteResponse> create(@Valid @RequestBody CreateQuoteRequest request) {
        var quote = createQuoteUseCase.execute(new CreateQuoteCommand(
                request.customerId(),
                request.createdBy(),
                request.items().stream()
                        .map(item -> new CreateQuoteItemCommand(
                                item.catalogItemId(),
                                item.description(),
                                item.quantity(),
                                item.unitPrice(),
                                item.discountAmount()))
                        .toList()));
        return ResponseEntity
                .created(URI.create("/api/quotes/" + quote.id()))
                .body(QuoteResponse.from(quote));
    }

    @GetMapping("/{quoteId}")
    QuoteResponse getById(@PathVariable UUID quoteId) {
        return QuoteResponse.from(getQuoteUseCase.execute(quoteId));
    }

    public record CreateQuoteRequest(
            @NotNull UUID customerId,
            @NotNull UUID createdBy,
            @NotEmpty List<@Valid CreateQuoteItemRequest> items) {
    }

    public record CreateQuoteItemRequest(
            UUID catalogItemId,
            @NotBlank String description,
            @Positive int quantity,
            @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
            @DecimalMin("0.00") BigDecimal discountAmount) {
    }

    public record QuoteResponse(
            UUID id,
            UUID customerId,
            UUID createdBy,
            QuoteStatus status,
            BigDecimal totalAmount,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            List<QuoteItemResponse> items) {

        static QuoteResponse from(Quote quote) {
            return new QuoteResponse(
                    quote.id(),
                    quote.customerId(),
                    quote.createdBy(),
                    quote.status(),
                    quote.totalAmount().amount(),
                    quote.createdAt(),
                    quote.updatedAt(),
                    quote.items().stream().map(QuoteItemResponse::from).toList());
        }
    }

    public record QuoteItemResponse(
            UUID id,
            UUID catalogItemId,
            String description,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal discountAmount,
            BigDecimal totalAmount) {

        static QuoteItemResponse from(QuoteItem item) {
            return new QuoteItemResponse(
                    item.id(),
                    item.catalogItemId(),
                    item.description(),
                    item.quantity(),
                    item.unitPrice().amount(),
                    item.discountAmount().amount(),
                    item.totalAmount().amount());
        }
    }
}