package br.com.suaempresa.grafica.application.identity.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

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

@ExtendWith(MockitoExtension.class)
class AssignRoleToUserUseCaseTest {

  @Mock private UserAccountRepository userAccountRepository;
  @Mock private RoleRepository roleRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_assign_role_when_user_does_not_have_it() {
    var userId = UUID.randomUUID();
    var user =
        UserAccount.create(
            userId,
            "User",
            "user@test.com",
            "$hash",
            Set.of(RoleCode.SALES),
            OffsetDateTime.now(FIXED_CLOCK));
    given(userAccountRepository.findById(userId)).willReturn(Optional.of(user));
    given(roleRepository.findByCodes(Set.of(RoleCode.ADMIN)))
        .willReturn(
            Map.of(RoleCode.ADMIN, new SystemRole(UUID.randomUUID(), RoleCode.ADMIN, "Admin")));
    given(userAccountRepository.update(any(UserAccount.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var useCase = new AssignRoleToUserUseCase(userAccountRepository, roleRepository, FIXED_CLOCK);

    var result = useCase.execute(userId, RoleCode.ADMIN);

    assertThat(result.roles()).containsExactlyInAnyOrder(RoleCode.SALES, RoleCode.ADMIN);
  }

  @Test
  void should_throw_when_user_already_has_role() {
    var userId = UUID.randomUUID();
    var user =
        UserAccount.create(
            userId,
            "User",
            "user@test.com",
            "$hash",
            Set.of(RoleCode.ADMIN),
            OffsetDateTime.now(FIXED_CLOCK));
    given(userAccountRepository.findById(userId)).willReturn(Optional.of(user));
    var useCase = new AssignRoleToUserUseCase(userAccountRepository, roleRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(userId, RoleCode.ADMIN))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("user already has role");
  }

  @Test
  void should_throw_when_role_is_invalid() {
    var userId = UUID.randomUUID();
    var user =
        UserAccount.create(
            userId,
            "User",
            "user@test.com",
            "$hash",
            Set.of(RoleCode.SALES),
            OffsetDateTime.now(FIXED_CLOCK));
    given(userAccountRepository.findById(userId)).willReturn(Optional.of(user));
    given(roleRepository.findByCodes(Set.of(RoleCode.ADMIN))).willReturn(Map.of());
    var useCase = new AssignRoleToUserUseCase(userAccountRepository, roleRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(userId, RoleCode.ADMIN))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("role is invalid");
  }
}
