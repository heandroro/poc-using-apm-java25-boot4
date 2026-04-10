package br.com.suaempresa.grafica.adapter.in.web.identity;

import br.com.suaempresa.grafica.application.identity.usecase.ListRolesUseCase;
import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.SystemRole;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final ListRolesUseCase listRolesUseCase;

    public RoleController(ListRolesUseCase listRolesUseCase) {
        this.listRolesUseCase = listRolesUseCase;
    }

    @GetMapping
    List<RoleResponse> list() {
        return listRolesUseCase.execute().stream().map(RoleResponse::from).toList();
    }

    public record RoleResponse(UUID id, RoleCode code, String description) {

        static RoleResponse from(SystemRole role) {
            return new RoleResponse(role.id(), role.code(), role.description());
        }
    }
}