package br.com.suaempresa.grafica.adapter.in.web.identity;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.suaempresa.grafica.adapter.in.web.ApiExceptionHandler;
import br.com.suaempresa.grafica.application.identity.usecase.ActivateUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.AssignRoleToUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.CreateUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.DeactivateUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.GetUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.ListUsersUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.RemoveRoleFromUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.UpdateUserUseCase;
import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
class UserControllerWebMvcTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private MockMvc mockMvc;

    @Mock
    private CreateUserUseCase createUserUseCase;

    @Mock
    private GetUserUseCase getUserUseCase;

    @Mock
    private ListUsersUseCase listUsersUseCase;

    @Mock
    private UpdateUserUseCase updateUserUseCase;

    @Mock
    private ActivateUserUseCase activateUserUseCase;

    @Mock
    private DeactivateUserUseCase deactivateUserUseCase;

    @Mock
    private AssignRoleToUserUseCase assignRoleToUserUseCase;

    @Mock
    private RemoveRoleFromUserUseCase removeRoleFromUserUseCase;

    @BeforeEach
    void setUp() {
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(
                        createUserUseCase,
                        getUserUseCase,
                        listUsersUseCase,
                        updateUserUseCase,
                        activateUserUseCase,
                        deactivateUserUseCase,
                        assignRoleToUserUseCase,
                        removeRoleFromUserUseCase))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void should_create_user_when_payload_is_valid() throws Exception {
        var userId = UUID.randomUUID();
        var now = OffsetDateTime.parse("2026-04-11T10:15:30Z");
        var user = UserAccount.create(
                userId,
                "Ana Silva",
                "ana@example.com",
                "encoded-password",
                Set.of(RoleCode.ADMIN),
                now);
        given(createUserUseCase.execute(org.mockito.ArgumentMatchers.any())).willReturn(user);

        var payload = objectMapper.writeValueAsString(new UserController.CreateUserRequest(
                "Ana Silva",
                "ana@example.com",
                "secret-123",
                Set.of(RoleCode.ADMIN)));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/users/" + userId))
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.roles[0]").value("ADMIN"));
    }

    @Test
    void should_return_problem_detail_when_user_is_not_found() throws Exception {
        var userId = UUID.randomUUID();
        given(getUserUseCase.execute(userId)).willThrow(new java.util.NoSuchElementException("user not found"));

        mockMvc.perform(get("/api/users/{userId}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("user not found"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/404"));
    }

    @Test
    void should_return_problem_detail_when_payload_is_invalid() throws Exception {
        var payload = objectMapper.writeValueAsString(new UserController.CreateUserRequest(
                "",
                "invalid-email",
                "",
                Set.of()));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(anyOf(
                        is("email must be a well-formed email address"),
                        is("name must not be blank"),
                        is("password must not be blank"),
                        is("roles must not be empty"))))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/400"));
    }
}