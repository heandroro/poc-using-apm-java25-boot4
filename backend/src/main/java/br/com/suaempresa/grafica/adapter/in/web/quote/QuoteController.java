package br.com.suaempresa.grafica.adapter.in.web.quote;

import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.order.dto.ConvertQuoteToOrderCommand;
import br.com.suaempresa.grafica.application.order.usecase.ConvertQuoteToOrderUseCase;
import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteCommand;
import br.com.suaempresa.grafica.application.quote.dto.CreateQuoteItemCommand;
import br.com.suaempresa.grafica.application.quote.dto.UpdateQuoteCommand;
import br.com.suaempresa.grafica.application.quote.usecase.ApproveQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.CreateQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ExpireQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.GetQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ListQuotesUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.RejectQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.SendQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.UpdateQuoteUseCase;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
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
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
    private final SendQuoteUseCase sendQuoteUseCase;
    private final ApproveQuoteUseCase approveQuoteUseCase;
        private final ExpireQuoteUseCase expireQuoteUseCase;
        private final RejectQuoteUseCase rejectQuoteUseCase;
        private final UpdateQuoteUseCase updateQuoteUseCase;
    private final ConvertQuoteToOrderUseCase convertQuoteToOrderUseCase;

    public QuoteController(
            CreateQuoteUseCase createQuoteUseCase,
            GetQuoteUseCase getQuoteUseCase,
                        ListQuotesUseCase listQuotesUseCase,
            GetCatalogItemUseCase getCatalogItemUseCase,
            SendQuoteUseCase sendQuoteUseCase,
            ApproveQuoteUseCase approveQuoteUseCase,
            ExpireQuoteUseCase expireQuoteUseCase,
                        RejectQuoteUseCase rejectQuoteUseCase,
                        UpdateQuoteUseCase updateQuoteUseCase,
            ConvertQuoteToOrderUseCase convertQuoteToOrderUseCase) {
        this.createQuoteUseCase = createQuoteUseCase;
        this.getQuoteUseCase = getQuoteUseCase;
                this.listQuotesUseCase = listQuotesUseCase;
        this.getCatalogItemUseCase = getCatalogItemUseCase;
        this.sendQuoteUseCase = sendQuoteUseCase;
        this.approveQuoteUseCase = approveQuoteUseCase;
        this.expireQuoteUseCase = expireQuoteUseCase;
                this.rejectQuoteUseCase = rejectQuoteUseCase;
                this.updateQuoteUseCase = updateQuoteUseCase;
        this.convertQuoteToOrderUseCase = convertQuoteToOrderUseCase;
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
                .body(toQuoteResponse(quote));
    }

        @GetMapping
        List<QuoteResponse> list() {
                return listQuotesUseCase.execute().stream().map(this::toQuoteResponse).toList();
        }

    @GetMapping("/{quoteId}")
    QuoteResponse getById(@PathVariable UUID quoteId) {
        return toQuoteResponse(getQuoteUseCase.execute(quoteId));
    }

        @PutMapping("/{quoteId}")
        QuoteResponse update(@PathVariable UUID quoteId, @Valid @RequestBody UpdateQuoteRequest request) {
                return toQuoteResponse(updateQuoteUseCase.execute(new UpdateQuoteCommand(
                                quoteId,
                                request.customerId(),
                                request.items().stream()
                                                .map(item -> new CreateQuoteItemCommand(
                                                                item.catalogItemId(),
                                                                item.description(),
                                                                item.quantity(),
                                                                item.unitPrice(),
                                                                item.discountAmount()))
                                                .toList())));
        }

    @PostMapping("/{quoteId}/send")
    QuoteResponse send(@PathVariable UUID quoteId) {
        return toQuoteResponse(sendQuoteUseCase.execute(quoteId));
    }

    @PostMapping("/{quoteId}/approve")
    QuoteResponse approve(@PathVariable UUID quoteId) {
        return toQuoteResponse(approveQuoteUseCase.execute(quoteId));
    }

        @PatchMapping("/{quoteId}/expire")
        QuoteResponse expire(@PathVariable UUID quoteId) {
                return toQuoteResponse(expireQuoteUseCase.execute(quoteId));
        }

        @PatchMapping("/{quoteId}/reject")
        QuoteResponse reject(@PathVariable UUID quoteId) {
                return toQuoteResponse(rejectQuoteUseCase.execute(quoteId));
        }

    @PostMapping("/{quoteId}/convert-to-order")
    ResponseEntity<OrderResponse> convertToOrder(
            @PathVariable UUID quoteId,
            @Valid @RequestBody ConvertQuoteToOrderRequest request) {
        var order = convertQuoteToOrderUseCase.execute(new ConvertQuoteToOrderCommand(
                quoteId,
                request.dueDate(),
                request.paymentTerms()));
        return ResponseEntity
                .created(URI.create("/api/orders/" + order.id()))
            .body(toOrderResponse(order));
    }

    public record CreateQuoteRequest(
            @NotNull UUID customerId,
            @NotNull UUID createdBy,
            @NotEmpty List<@Valid CreateQuoteItemRequest> items) {
    }

    public record CreateQuoteItemRequest(
            UUID catalogItemId,
            String description,
            @Positive int quantity,
            @DecimalMin("0.00") BigDecimal unitPrice,
            @DecimalMin("0.00") BigDecimal discountAmount) {
    }

    public record UpdateQuoteRequest(
            @NotNull UUID customerId,
            @NotEmpty List<@Valid CreateQuoteItemRequest> items) {
    }

    public record ConvertQuoteToOrderRequest(
            LocalDate dueDate,
            String paymentTerms) {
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

    }

    public record QuoteItemResponse(
            UUID id,
            UUID catalogItemId,
            CatalogItemSummary catalogItem,
            String description,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal discountAmount,
            BigDecimal totalAmount) {
    }

    public record OrderResponse(
            UUID id,
            UUID customerId,
            UUID quoteId,
            UUID createdBy,
            OrderStatus status,
            LocalDate dueDate,
            String paymentTerms,
            BigDecimal totalAmount,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            List<OrderItemResponse> items) {

    }

    public record OrderItemResponse(
            UUID id,
            UUID catalogItemId,
            CatalogItemSummary catalogItem,
            String description,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal discountAmount,
            BigDecimal totalAmount) {

    }

    public record CatalogItemSummary(
            UUID id,
            String sku,
            String name,
            String unit,
            BigDecimal basePrice) {

        static CatalogItemSummary from(CatalogItem catalogItem) {
            return new CatalogItemSummary(
                    catalogItem.id(),
                    catalogItem.sku(),
                    catalogItem.name(),
                    catalogItem.unit(),
                    catalogItem.basePrice());
        }
    }

    private QuoteResponse toQuoteResponse(Quote quote) {
        return new QuoteResponse(
                quote.id(),
                quote.customerId(),
                quote.createdBy(),
                quote.status(),
                quote.totalAmount().amount(),
                quote.createdAt(),
                quote.updatedAt(),
                quote.items().stream().map(this::toQuoteItemResponse).toList());
    }

    private QuoteItemResponse toQuoteItemResponse(QuoteItem item) {
        return new QuoteItemResponse(
                item.id(),
                item.catalogItemId(),
                resolveCatalogItemSummary(item.catalogItemId()),
                item.description(),
                item.quantity(),
                item.unitPrice().amount(),
                item.discountAmount().amount(),
                item.totalAmount().amount());
    }

    private OrderResponse toOrderResponse(Order order) {
        return new OrderResponse(
                order.id(),
                order.customerId(),
                order.quoteId(),
                order.createdBy(),
                order.status(),
                order.dueDate(),
                order.paymentTerms(),
                order.totalAmount().amount(),
                order.createdAt(),
                order.updatedAt(),
                order.items().stream().map(this::toOrderItemResponse).toList());
    }

    private OrderItemResponse toOrderItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.id(),
                item.catalogItemId(),
                resolveCatalogItemSummary(item.catalogItemId()),
                item.description(),
                item.quantity(),
                item.unitPrice().amount(),
                item.discountAmount().amount(),
                item.totalAmount().amount());
    }

    private CatalogItemSummary resolveCatalogItemSummary(UUID catalogItemId) {
        if (catalogItemId == null) {
            return null;
        }
        return CatalogItemSummary.from(getCatalogItemUseCase.execute(catalogItemId));
    }
}