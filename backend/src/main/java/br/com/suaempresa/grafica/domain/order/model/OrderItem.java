package br.com.suaempresa.grafica.domain.order.model;

import br.com.suaempresa.grafica.domain.shared.Money;
import java.util.Objects;
import java.util.UUID;

public final class OrderItem {

    private final UUID id;
    private final UUID catalogItemId;
    private final String description;
    private final int quantity;
    private final Money unitPrice;
    private final Money discountAmount;

    public OrderItem(
            UUID id,
            UUID catalogItemId,
            String description,
            int quantity,
            Money unitPrice,
            Money discountAmount) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.catalogItemId = catalogItemId;
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than zero");
        }
        this.description = description.trim();
        this.quantity = quantity;
        this.unitPrice = Objects.requireNonNull(unitPrice, "unitPrice must not be null");
        this.discountAmount = Objects.requireNonNull(discountAmount, "discountAmount must not be null");
    }

    public static OrderItem fromQuoteItem(br.com.suaempresa.grafica.domain.quote.model.QuoteItem quoteItem) {
        return new OrderItem(
                UUID.randomUUID(),
                quoteItem.catalogItemId(),
                quoteItem.description(),
                quoteItem.quantity(),
                quoteItem.unitPrice(),
                quoteItem.discountAmount());
    }

    public UUID id() {
        return id;
    }

    public UUID catalogItemId() {
        return catalogItemId;
    }

    public String description() {
        return description;
    }

    public int quantity() {
        return quantity;
    }

    public Money unitPrice() {
        return unitPrice;
    }

    public Money discountAmount() {
        return discountAmount;
    }

    public Money totalAmount() {
        return new Money(unitPrice.amount().multiply(java.math.BigDecimal.valueOf(quantity)))
                .subtract(discountAmount);
    }
}