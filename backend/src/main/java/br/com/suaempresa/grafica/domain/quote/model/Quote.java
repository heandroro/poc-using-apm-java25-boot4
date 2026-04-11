package br.com.suaempresa.grafica.domain.quote.model;

import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Quote {

    private final UUID id;
    private final UUID customerId;
    private final UUID createdBy;
    private QuoteStatus status;
    private final List<QuoteItem> items;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public Quote(
            UUID id,
            UUID customerId,
            UUID createdBy,
            QuoteStatus status,
            List<QuoteItem> items,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.customerId = Objects.requireNonNull(customerId, "customerId must not be null");
        this.createdBy = Objects.requireNonNull(createdBy, "createdBy must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.items = List.copyOf(items);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Quote create(
            UUID id,
            UUID customerId,
            UUID createdBy,
            List<QuoteItem> items,
            OffsetDateTime now) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("quote must contain at least one item");
        }
        return new Quote(id, customerId, createdBy, QuoteStatus.DRAFT, items, now, now);
    }

    public void send(OffsetDateTime now) {
        if (status != QuoteStatus.DRAFT) {
            throw new IllegalStateException("only draft quotes can be sent");
        }
        status = QuoteStatus.SENT;
        updatedAt = now;
    }

    public void approve(OffsetDateTime now) {
        if (status != QuoteStatus.SENT) {
            throw new IllegalStateException("only sent quotes can be approved");
        }
        status = QuoteStatus.APPROVED;
        updatedAt = now;
    }

    public void reject(OffsetDateTime now) {
        if (status != QuoteStatus.SENT) {
            throw new IllegalStateException("only sent quotes can be rejected");
        }
        status = QuoteStatus.REJECTED;
        updatedAt = now;
    }

    public void expire(OffsetDateTime now) {
        if (status != QuoteStatus.SENT) {
            throw new IllegalStateException("only sent quotes can be expired");
        }
        status = QuoteStatus.EXPIRED;
        updatedAt = now;
    }

    public Quote update(UUID newCustomerId, List<QuoteItem> newItems, OffsetDateTime now) {
        if (status != QuoteStatus.DRAFT) {
            throw new IllegalStateException("only draft quotes can be updated");
        }
        if (newItems == null || newItems.isEmpty()) {
            throw new IllegalArgumentException("quote must contain at least one item");
        }
        return new Quote(
                id,
                newCustomerId,
                createdBy,
                status,
                newItems,
                createdAt,
                Objects.requireNonNull(now, "now must not be null"));
    }

    public UUID id() {
        return id;
    }

    public UUID customerId() {
        return customerId;
    }

    public QuoteStatus status() {
        return status;
    }

    public UUID createdBy() {
        return createdBy;
    }

    public List<QuoteItem> items() {
        return items;
    }

    public OffsetDateTime createdAt() {
        return createdAt;
    }

    public OffsetDateTime updatedAt() {
        return updatedAt;
    }

    public Money totalAmount() {
        return items.stream()
                .map(QuoteItem::totalAmount)
                .reduce(Money.zero(), Money::add);
    }
}