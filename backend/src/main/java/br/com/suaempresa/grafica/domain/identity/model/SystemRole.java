package br.com.suaempresa.grafica.domain.identity.model;

import java.util.Objects;
import java.util.UUID;

public record SystemRole(
        UUID id,
        RoleCode code,
        String description) {

    public SystemRole {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(code, "code must not be null");
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
        description = description.trim();
    }
}