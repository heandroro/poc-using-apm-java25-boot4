package br.com.suaempresa.grafica.application.identity.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.SystemRole;
import br.com.suaempresa.grafica.domain.identity.port.RoleRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListRolesUseCaseTest {

    @Mock
    private RoleRepository roleRepository;

    @Test
    void should_return_all_roles() {
        var role = new SystemRole(java.util.UUID.randomUUID(), RoleCode.ADMIN, "Administrator");
        given(roleRepository.findAll()).willReturn(List.of(role));
        var useCase = new ListRolesUseCase(roleRepository);

        var result = useCase.execute();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().code()).isEqualTo(RoleCode.ADMIN);
    }

    @Test
    void should_return_empty_list_when_no_roles() {
        given(roleRepository.findAll()).willReturn(List.of());
        var useCase = new ListRolesUseCase(roleRepository);

        var result = useCase.execute();

        assertThat(result).isEmpty();
    }
}
