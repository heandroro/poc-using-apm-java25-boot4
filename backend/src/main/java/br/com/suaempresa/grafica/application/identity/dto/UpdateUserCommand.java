package br.com.suaempresa.grafica.application.identity.dto;

import java.util.UUID;

public record UpdateUserCommand(
        UUID userId,
        String name,
        String email) {
}