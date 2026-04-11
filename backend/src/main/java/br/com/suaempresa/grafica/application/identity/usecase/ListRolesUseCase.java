package br.com.suaempresa.grafica.application.identity.usecase;

import br.com.suaempresa.grafica.domain.identity.model.SystemRole;
import br.com.suaempresa.grafica.domain.identity.port.RoleRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class ListRolesUseCase {

    private final RoleRepository roleRepository;

    public ListRolesUseCase(RoleRepository roleRepository) {
        this.roleRepository = Objects.requireNonNull(roleRepository, "roleRepository must not be null");
    }

    public List<SystemRole> execute() {
        return roleRepository.findAll();
    }
}