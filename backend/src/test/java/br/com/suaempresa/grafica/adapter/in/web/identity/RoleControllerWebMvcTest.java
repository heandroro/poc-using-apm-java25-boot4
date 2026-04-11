package br.com.suaempresa.grafica.adapter.in.web.identity;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.suaempresa.grafica.adapter.in.web.ApiExceptionHandler;
import br.com.suaempresa.grafica.application.identity.usecase.ListRolesUseCase;
import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.SystemRole;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class RoleControllerWebMvcTest {

    private MockMvc mockMvc;

    @Mock
    private ListRolesUseCase listRolesUseCase;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new RoleController(listRolesUseCase))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void should_return_roles() throws Exception {
        given(listRolesUseCase.execute()).willReturn(List.of(
                new SystemRole(UUID.randomUUID(), RoleCode.ADMIN, "Administrador")));

        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("ADMIN"));
    }

    @Test
    void should_map_domain_error_with_problem_detail() throws Exception {
        given(listRolesUseCase.execute()).willThrow(new IllegalArgumentException("roles not available"));

        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("roles not available"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/400"));
    }
}