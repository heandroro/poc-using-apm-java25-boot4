package br.com.suaempresa.grafica.domain.customer.model;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class CustomerAddress {

    private final UUID id;
    private final UUID customerId;
    private final String label;
    private final String street;
    private final String number;
    private final String complement;
    private final String district;
    private final String city;
    private final String state;
    private final String zipCode;
    private final boolean primary;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    private CustomerAddress(
            UUID id,
            UUID customerId,
            String label,
            String street,
            String number,
            String complement,
            String district,
            String city,
            String state,
            String zipCode,
            boolean primary,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.customerId = Objects.requireNonNull(customerId, "customerId must not be null");
        this.label = requireNonBlank(label, "label must not be blank");
        this.street = requireNonBlank(street, "street must not be blank");
        this.number = requireNonBlank(number, "number must not be blank");
        this.complement = normalize(complement);
        this.district = requireNonBlank(district, "district must not be blank");
        this.city = requireNonBlank(city, "city must not be blank");
        this.state = requireState(state);
        this.zipCode = requireNonBlank(zipCode, "zipCode must not be blank");
        this.primary = primary;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static CustomerAddress create(
            UUID id,
            UUID customerId,
            String label,
            String street,
            String number,
            String complement,
            String district,
            String city,
            String state,
            String zipCode,
            boolean primary,
            OffsetDateTime now) {
        return new CustomerAddress(
                id,
                customerId,
                label,
                street,
                number,
                complement,
                district,
                city,
                state,
                zipCode,
                primary,
                now,
                now);
    }

    public static CustomerAddress restore(
            UUID id,
            UUID customerId,
            String label,
            String street,
            String number,
            String complement,
            String district,
            String city,
            String state,
            String zipCode,
            boolean primary,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        return new CustomerAddress(
                id,
                customerId,
                label,
                street,
                number,
                complement,
                district,
                city,
                state,
                zipCode,
                primary,
                createdAt,
                updatedAt);
    }

    public CustomerAddress update(
            String newLabel,
            String newStreet,
            String newNumber,
            String newComplement,
            String newDistrict,
            String newCity,
            String newState,
            String newZipCode,
            boolean newPrimary,
            OffsetDateTime now) {
        return new CustomerAddress(
                id,
                customerId,
                newLabel,
                newStreet,
                newNumber,
                newComplement,
                newDistrict,
                newCity,
                newState,
                newZipCode,
                newPrimary,
                createdAt,
                Objects.requireNonNull(now, "now must not be null"));
    }

    public UUID id() {
        return id;
    }

    public UUID customerId() {
        return customerId;
    }

    public String label() {
        return label;
    }

    public String street() {
        return street;
    }

    public String number() {
        return number;
    }

    public Optional<String> complement() {
        return Optional.ofNullable(complement);
    }

    public String district() {
        return district;
    }

    public String city() {
        return city;
    }

    public String state() {
        return state;
    }

    public String zipCode() {
        return zipCode;
    }

    public boolean primary() {
        return primary;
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

    private static String requireState(String value) {
        var normalized = requireNonBlank(value, "state must not be blank").toUpperCase();
        if (normalized.length() != 2) {
            throw new IllegalArgumentException("state must contain exactly 2 characters");
        }
        return normalized;
    }
}