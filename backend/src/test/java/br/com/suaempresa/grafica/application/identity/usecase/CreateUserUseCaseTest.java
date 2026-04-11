package br.com.suaempresa.grafica.application.identity.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import br.com.suaempresa.grafica.application.identity.dto.CreateUserCommand;
import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.SystemRole;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.RoleRepository;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class CreateUserUseCaseTest {

    @Mock
    private UserAccountRepository userAccountRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

    @Test
    void should_create_user_when_email_is_unique_and_roles_valid() {
        var command = new CreateUserCommand("Admin", "admin@test.com", "secret123", Set.of(RoleCode.ADMIN));
        given(userAccountRepository.findByEmail("admin@test.com")).willReturn(Optional.empty());
        given(roleRepository.findByCodes(Set.of(RoleCode.ADMIN)))
                .willReturn(Map.of(RoleCode.ADMIN, new SystemRole(UUID.randomUUID(), RoleCode.ADMIN, "Admin")));
        given(passwordEncoder.encode("secret123")).willReturn("$2a$10$encoded");
        given(userAccountRepository.save(any(UserAccount.class))).willAnswer(inv -> inv.getArgument(0));
        var useCase = new CreateUserUseCase(userAccountRepository, roleRepository, passwordEncoder, FIXED_CLOCK);

        var result = useCase.execute(command);

        assertThat(result.name()).isEqualTo("Admin");
        assertThat(result.email()).isEqualTo("admin@test.com");
        assertThat(result.passwordHash()).isEqualTo("$2a$10$encoded");
        assertThat(result.roles()).containsExactly(RoleCode.ADMIN);
        verify(userAccountRepository).save(any(UserAccount.class));
    }

    @Test
    void should_throw_when_email_already_exists() {
        var command = new CreateUserCommand("User", "existing@test.com", "pass", Set.of(RoleCode.SALES));
        var existing = UserAccount.create(UUID.randomUUID(), "Existing", "existing@test.com",
                "$hash", Set.of(RoleCode.SALES), OffsetDateTime.now(FIXED_CLOCK));
        given(userAccountRepository.findByEmail("existing@test.com")).willReturn(Optional.of(existing));
        var useCase = new CreateUserUseCase(userAccountRepository, roleRepository, passwordEncoder, FIXED_CLOCK);

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("user email already exists");
    }

    @Test
    void should_throw_when_roles_are_invalid() {
        var command = new CreateUserCommand("User", "new@test.com", "pass", Set.of(RoleCode.ADMIN, RoleCode.SALES));
        given(userAccountRepository.findByEmail("new@test.com")).willReturn(Optional.empty());
        given(roleRepository.findByCodes(any())).willReturn(Map.of(RoleCode.ADMIN,
                new SystemRole(UUID.randomUUID(), RoleCode.ADMIN, "Admin"))); // only 1 instead of 2
        var useCase = new CreateUserUseCase(userAccountRepository, roleRepository, passwordEncoder, FIXED_CLOCK);

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("one or more roles are invalid");
    }
}
