package br.com.suaempresa.grafica.adapter.in.web.identity;

import br.com.suaempresa.grafica.application.identity.dto.CreateUserCommand;
import br.com.suaempresa.grafica.application.identity.usecase.CreateUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.GetUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.ListUsersUseCase;
import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final ListUsersUseCase listUsersUseCase;

    public UserController(
            CreateUserUseCase createUserUseCase,
            GetUserUseCase getUserUseCase,
            ListUsersUseCase listUsersUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.getUserUseCase = getUserUseCase;
        this.listUsersUseCase = listUsersUseCase;
    }

    @PostMapping
    ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        var user = createUserUseCase.execute(new CreateUserCommand(
                request.name(),
                request.email(),
                request.password(),
                request.roles()));
        return ResponseEntity.created(URI.create("/api/users/" + user.id()))
                .body(UserResponse.from(user));
    }

    @GetMapping
    List<UserResponse> list() {
        return listUsersUseCase.execute().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/{userId}")
    UserResponse getById(@PathVariable UUID userId) {
        return UserResponse.from(getUserUseCase.execute(userId));
    }

    public record CreateUserRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank String password,
            @NotEmpty Set<RoleCode> roles) {
    }

    public record UserResponse(
            UUID id,
            String name,
            String email,
            boolean active,
            Set<RoleCode> roles,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {

        static UserResponse from(UserAccount userAccount) {
            return new UserResponse(
                    userAccount.id(),
                    userAccount.name(),
                    userAccount.email(),
                    userAccount.active(),
                    userAccount.roles(),
                    userAccount.createdAt(),
                    userAccount.updatedAt());
        }
    }
}