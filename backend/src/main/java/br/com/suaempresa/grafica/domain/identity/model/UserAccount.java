package br.com.suaempresa.grafica.domain.identity.model;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class UserAccount {

    private final UUID id;
    private final String name;
    private final String email;
    private final String passwordHash;
    private final Set<RoleCode> roles;
    private boolean active;
    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private UserAccount(
            UUID id,
            String name,
            String email,
            String passwordHash,
            Set<RoleCode> roles,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = requireNonBlank(name, "name must not be blank");
        this.email = normalizeEmail(email);
        this.passwordHash = requireNonBlank(passwordHash, "passwordHash must not be blank");
        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("user must have at least one role");
        }
        this.roles = Set.copyOf(roles);
        this.active = active;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static UserAccount create(
            UUID id,
            String name,
            String email,
            String passwordHash,
            Set<RoleCode> roles,
            OffsetDateTime now) {
        return new UserAccount(id, name, email, passwordHash, roles, true, now, now);
    }

    public static UserAccount restore(
            UUID id,
            String name,
            String email,
            String passwordHash,
            Set<RoleCode> roles,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        return new UserAccount(id, name, email, passwordHash, roles, active, createdAt, updatedAt);
    }

    public UserAccount updateProfile(String newName, String newEmail, OffsetDateTime now) {
        return new UserAccount(
                id,
                newName,
                newEmail,
                passwordHash,
                roles,
                active,
                createdAt,
                Objects.requireNonNull(now, "now must not be null"));
    }

    public UserAccount withRoles(Set<RoleCode> newRoles, OffsetDateTime now) {
        return new UserAccount(
                id,
                name,
                email,
                passwordHash,
                newRoles,
                active,
                createdAt,
                Objects.requireNonNull(now, "now must not be null"));
    }

    public void deactivate(OffsetDateTime now) {
        if (!active) {
            throw new IllegalStateException("user is already inactive");
        }
        active = false;
        updatedAt = Objects.requireNonNull(now, "now must not be null");
    }

    public void activate(OffsetDateTime now) {
        if (active) {
            throw new IllegalStateException("user is already active");
        }
        active = true;
        updatedAt = Objects.requireNonNull(now, "now must not be null");
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public Set<RoleCode> roles() {
        return roles;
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

    private static String normalizeEmail(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        return value.trim().toLowerCase(java.util.Locale.ROOT);
    }
}