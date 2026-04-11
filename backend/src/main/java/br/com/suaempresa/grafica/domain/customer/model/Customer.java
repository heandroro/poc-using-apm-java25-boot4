package br.com.suaempresa.grafica.domain.customer.model;

import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class Customer {

    private final UUID id;
    private final CustomerType type;
    private final String name;
    private final String tradeName;
    private final DocumentNumber documentNumber;
    private boolean active;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private Customer(
            UUID id,
            CustomerType type,
            String name,
            String tradeName,
            DocumentNumber documentNumber,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.name = requireNonBlank(name, "name must not be blank");
        this.tradeName = normalize(tradeName);
        this.documentNumber = documentNumber;
        this.active = active;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static Customer create(
            UUID id,
            CustomerType type,
            String name,
            String tradeName,
            DocumentNumber documentNumber,
            OffsetDateTime now) {
        return new Customer(id, type, name, tradeName, documentNumber, true, now, now);
    }

    public static Customer restore(
            UUID id,
            CustomerType type,
            String name,
            String tradeName,
            DocumentNumber documentNumber,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        return new Customer(id, type, name, tradeName, documentNumber, active, createdAt, updatedAt);
    }

    public Customer update(
            CustomerType newType,
            String newName,
            String newTradeName,
            DocumentNumber newDocumentNumber,
            OffsetDateTime now) {
        return new Customer(
                id,
                newType,
                newName,
                newTradeName,
                newDocumentNumber,
                active,
                createdAt,
                Objects.requireNonNull(now, "now must not be null"));
    }

    public void deactivate(OffsetDateTime now) {
        if (!active) {
            throw new IllegalStateException("customer is already inactive");
        }
        active = false;
        updatedAt = now;
    }

    public void activate(OffsetDateTime now) {
        if (active) {
            throw new IllegalStateException("customer is already active");
        }
        active = true;
        updatedAt = now;
    }

    public UUID id() {
        return id;
    }

    public CustomerType type() {
        return type;
    }

    public String name() {
        return name;
    }

    public Optional<String> tradeName() {
        return Optional.ofNullable(tradeName);
    }

    public Optional<DocumentNumber> documentNumber() {
        return Optional.ofNullable(documentNumber);
    }

    public boolean active() {
        return active;
    }

    public OffsetDateTime createdAt() {
        return createdAt;
    }

    public OffsetDateTime updatedAt() {
        return updatedAt;
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}