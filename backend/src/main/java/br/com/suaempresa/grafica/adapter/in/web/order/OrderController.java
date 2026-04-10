package br.com.suaempresa.grafica.adapter.in.web.order;

import br.com.suaempresa.grafica.application.order.usecase.GetOrderUseCase;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final GetOrderUseCase getOrderUseCase;

    public OrderController(GetOrderUseCase getOrderUseCase) {
        this.getOrderUseCase = getOrderUseCase;
    }

    @GetMapping("/{orderId}")
    OrderResponse getById(@PathVariable UUID orderId) {
        return OrderResponse.from(getOrderUseCase.execute(orderId));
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

        static OrderResponse from(Order order) {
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
                    order.items().stream().map(OrderItemResponse::from).toList());
        }
    }

    public record OrderItemResponse(
            UUID id,
            UUID catalogItemId,
            String description,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal discountAmount,
            BigDecimal totalAmount) {

        static OrderItemResponse from(OrderItem item) {
            return new OrderItemResponse(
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