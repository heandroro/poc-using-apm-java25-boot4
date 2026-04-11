package br.com.suaempresa.grafica.adapter.in.web.order;

import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.order.dto.CreateOrderCommand;
import br.com.suaempresa.grafica.application.order.dto.CreateOrderItemCommand;
import br.com.suaempresa.grafica.application.order.usecase.ApproveOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.CancelOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.CreateOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.DeliverOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.GetOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ListOrdersUseCase;
import br.com.suaempresa.grafica.application.order.usecase.MarkOrderReadyUseCase;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final ApproveOrderUseCase approveOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final MarkOrderReadyUseCase markOrderReadyUseCase;
    private final DeliverOrderUseCase deliverOrderUseCase;
    private final GetCatalogItemUseCase getCatalogItemUseCase;

    public OrderController(
            CreateOrderUseCase createOrderUseCase,
            GetOrderUseCase getOrderUseCase,
            ListOrdersUseCase listOrdersUseCase,
            ApproveOrderUseCase approveOrderUseCase,
            CancelOrderUseCase cancelOrderUseCase,
            MarkOrderReadyUseCase markOrderReadyUseCase,
            DeliverOrderUseCase deliverOrderUseCase,
            GetCatalogItemUseCase getCatalogItemUseCase) {
        this.createOrderUseCase = createOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
        this.listOrdersUseCase = listOrdersUseCase;
        this.approveOrderUseCase = approveOrderUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
        this.markOrderReadyUseCase = markOrderReadyUseCase;
        this.deliverOrderUseCase = deliverOrderUseCase;
        this.getCatalogItemUseCase = getCatalogItemUseCase;
    }

    @PostMapping
    ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        var order = createOrderUseCase.execute(new CreateOrderCommand(
                request.customerId(),
                request.createdBy(),
                request.dueDate(),
                request.paymentTerms(),
                request.items().stream()
                        .map(item -> new CreateOrderItemCommand(
                                item.catalogItemId(),
                                item.description(),
                                item.quantity(),
                                item.unitPrice(),
                                item.discountAmount()))
                        .toList()));
        return ResponseEntity.created(java.net.URI.create("/api/orders/" + order.id()))
                .body(toOrderResponse(order));
    }

    @GetMapping
    List<OrderResponse> list() {
        return listOrdersUseCase.execute().stream().map(this::toOrderResponse).toList();
    }

    @GetMapping("/{orderId}")
    OrderResponse getById(@PathVariable UUID orderId) {
        return toOrderResponse(getOrderUseCase.execute(orderId));
    }

    @PatchMapping("/{orderId}/approve")
    OrderResponse approve(@PathVariable UUID orderId) {
        return toOrderResponse(approveOrderUseCase.execute(orderId));
    }

    @PatchMapping("/{orderId}/cancel")
    OrderResponse cancel(@PathVariable UUID orderId) {
        return toOrderResponse(cancelOrderUseCase.execute(orderId));
    }

    @PatchMapping("/{orderId}/mark-ready")
    OrderResponse markReady(@PathVariable UUID orderId) {
        return toOrderResponse(markOrderReadyUseCase.execute(orderId));
    }

    @PatchMapping("/{orderId}/deliver")
    OrderResponse deliver(@PathVariable UUID orderId) {
        return toOrderResponse(deliverOrderUseCase.execute(orderId));
    }

    public record CreateOrderRequest(
            @NotNull UUID customerId,
            @NotNull UUID createdBy,
            LocalDate dueDate,
            String paymentTerms,
            @NotEmpty List<@Valid CreateOrderItemRequest> items) {
    }

    public record CreateOrderItemRequest(
            UUID catalogItemId,
            String description,
            int quantity,
            BigDecimal unitPrice,
            @DecimalMin("0.00") BigDecimal discountAmount) {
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