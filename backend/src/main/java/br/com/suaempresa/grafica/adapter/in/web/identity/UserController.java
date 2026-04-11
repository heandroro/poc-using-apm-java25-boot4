package br.com.suaempresa.grafica.adapter.in.web.identity;

import br.com.suaempresa.grafica.application.identity.dto.CreateUserCommand;
import br.com.suaempresa.grafica.application.identity.dto.UpdateUserCommand;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final ListUsersUseCase listUsersUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final ActivateUserUseCase activateUserUseCase;
    private final DeactivateUserUseCase deactivateUserUseCase;
    private final AssignRoleToUserUseCase assignRoleToUserUseCase;
    private final RemoveRoleFromUserUseCase removeRoleFromUserUseCase;

    public UserController(
            CreateUserUseCase createUserUseCase,
            GetUserUseCase getUserUseCase,
            ListUsersUseCase listUsersUseCase,
            UpdateUserUseCase updateUserUseCase,
            ActivateUserUseCase activateUserUseCase,
            DeactivateUserUseCase deactivateUserUseCase,
            AssignRoleToUserUseCase assignRoleToUserUseCase,
            RemoveRoleFromUserUseCase removeRoleFromUserUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.getUserUseCase = getUserUseCase;
        this.listUsersUseCase = listUsersUseCase;
        this.updateUserUseCase = updateUserUseCase;
        this.activateUserUseCase = activateUserUseCase;
        this.deactivateUserUseCase = deactivateUserUseCase;
        this.assignRoleToUserUseCase = assignRoleToUserUseCase;
        this.removeRoleFromUserUseCase = removeRoleFromUserUseCase;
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

    @PutMapping("/{userId}")
    UserResponse update(@PathVariable UUID userId, @Valid @RequestBody UpdateUserRequest request) {
        return UserResponse.from(updateUserUseCase.execute(new UpdateUserCommand(
                userId,
                request.name(),
                request.email())));
    }

    @PatchMapping("/{userId}/activate")
    UserResponse activate(@PathVariable UUID userId) {
        return UserResponse.from(activateUserUseCase.execute(userId));
    }

    @PatchMapping("/{userId}/deactivate")
    UserResponse deactivate(@PathVariable UUID userId) {
        return UserResponse.from(deactivateUserUseCase.execute(userId));
    }

    @PostMapping("/{userId}/roles/{roleCode}")
    UserResponse assignRole(@PathVariable UUID userId, @PathVariable RoleCode roleCode) {
        return UserResponse.from(assignRoleToUserUseCase.execute(userId, roleCode));
    }

    @DeleteMapping("/{userId}/roles/{roleCode}")
    UserResponse removeRole(@PathVariable UUID userId, @PathVariable RoleCode roleCode) {
        return UserResponse.from(removeRoleFromUserUseCase.execute(userId, roleCode));
    }

    public record CreateUserRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank String password,
            @NotEmpty Set<RoleCode> roles) {
    }

        public record UpdateUserRequest(
            @NotBlank String name,
            @NotBlank @Email String email) {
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