package br.com.suaempresa.grafica.domain.order.model;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteStatus;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Order {

    private final UUID id;
    private final UUID customerId;
    private final UUID quoteId;
    private final UUID createdBy;
    private OrderStatus status;
    private final LocalDate dueDate;
    private final String paymentTerms;
    private final List<OrderItem> items;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private Order(
            UUID id,
            UUID customerId,
            UUID quoteId,
            UUID createdBy,
            OrderStatus status,
            LocalDate dueDate,
            String paymentTerms,
            List<OrderItem> items,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.customerId = Objects.requireNonNull(customerId, "customerId must not be null");
        this.quoteId = quoteId;
        this.createdBy = Objects.requireNonNull(createdBy, "createdBy must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.dueDate = dueDate;
        this.paymentTerms = paymentTerms;
        this.items = List.copyOf(items);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Order createFromApprovedQuote(Quote quote, LocalDate dueDate, String paymentTerms, OffsetDateTime now) {
        if (quote.status() != QuoteStatus.APPROVED) {
            throw new IllegalStateException("only approved quotes can be converted to orders");
        }
        var items = quote.items().stream()
                .map(OrderItem::fromQuoteItem)
                .toList();
        return new Order(
            UUID.randomUUID(),
            quote.customerId(),
            quote.id(),
            quote.createdBy(),
            OrderStatus.DRAFT,
            dueDate,
            paymentTerms,
            items,
            now,
            now);
    }

    public static Order createDirect(
            UUID customerId,
            UUID createdBy,
            LocalDate dueDate,
            String paymentTerms,
            List<OrderItem> items,
            OffsetDateTime now) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("order must contain at least one item");
        }
        return new Order(
                UUID.randomUUID(),
                customerId,
                null,
                createdBy,
                OrderStatus.DRAFT,
                dueDate,
                paymentTerms,
                items,
                now,
                now);
    }

    public static Order restore(
            UUID id,
            UUID customerId,
            UUID quoteId,
            UUID createdBy,
            OrderStatus status,
            LocalDate dueDate,
            String paymentTerms,
            List<OrderItem> items,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        return new Order(id, customerId, quoteId, createdBy, status, dueDate, paymentTerms, items, createdAt, updatedAt);
    }

    public void approve(OffsetDateTime now) {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("only draft orders can be approved");
        }
        status = OrderStatus.APPROVED;
        updatedAt = now;
    }

    public void cancel(OffsetDateTime now) {
        if (status != OrderStatus.DRAFT && status != OrderStatus.APPROVED) {
            throw new IllegalStateException("only draft or approved orders can be cancelled");
        }
        status = OrderStatus.CANCELLED;
        updatedAt = now;
    }

    public void startProduction(OffsetDateTime now) {
        if (status != OrderStatus.APPROVED) {
            throw new IllegalStateException("only approved orders can enter production");
        }
        status = OrderStatus.IN_PRODUCTION;
        updatedAt = now;
    }

    public void markReady(OffsetDateTime now) {
        if (status != OrderStatus.IN_PRODUCTION) {
            throw new IllegalStateException("only orders in production can be marked ready");
        }
        status = OrderStatus.READY;
        updatedAt = now;
    }

    public void deliver(OffsetDateTime now) {
        if (status != OrderStatus.READY) {
            throw new IllegalStateException("only ready orders can be delivered");
        }
        status = OrderStatus.DELIVERED;
        updatedAt = now;
    }

    public UUID quoteId() {
        return quoteId;
    }

    public UUID id() {
        return id;
    }

    public UUID customerId() {
        return customerId;
    }

    public UUID createdBy() {
        return createdBy;
    }

    public OrderStatus status() {
        return status;
    }

    public List<OrderItem> items() {
        return items;
    }

    public LocalDate dueDate() {
        return dueDate;
    }

    public String paymentTerms() {
        return paymentTerms;
    }

    public OffsetDateTime createdAt() {
        return createdAt;
    }

    public OffsetDateTime updatedAt() {
        return updatedAt;
    }

    public Money totalAmount() {
        return items.stream()
                .map(OrderItem::totalAmount)
                .reduce(Money.zero(), Money::add);
    }
}