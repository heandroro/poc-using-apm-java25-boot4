package br.com.suaempresa.grafica.application.identity.dto;

import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import java.util.Set;

public record CreateUserCommand(
        String name,
        String email,
        String rawPassword,
        Set<RoleCode> roles) {
}