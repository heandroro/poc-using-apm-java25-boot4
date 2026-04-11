package br.com.suaempresa.grafica.adapter.in.web.quote;

import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.order.dto.ConvertQuoteToOrderCommand;
import br.com.suaempresa.grafica.application.order.usecase.ConvertQuoteToOrderUseCase;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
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

    public record ConvertQuoteToOrderRequest(
            LocalDate dueDate,
            String paymentTerms) {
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