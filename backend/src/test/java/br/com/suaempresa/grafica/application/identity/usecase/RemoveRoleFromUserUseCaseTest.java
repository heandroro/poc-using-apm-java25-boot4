package br.com.suaempresa.grafica.application.identity.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RemoveRoleFromUserUseCaseTest {

  @Mock private UserAccountRepository userAccountRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_remove_role_when_user_has_multiple_roles() {
    var userId = UUID.randomUUID();
    var user =
        UserAccount.create(
            userId,
            "User",
            "user@test.com",
            "$hash",
            Set.of(RoleCode.ADMIN, RoleCode.SALES),
            OffsetDateTime.now(FIXED_CLOCK));
    given(userAccountRepository.findById(userId)).willReturn(Optional.of(user));
    given(userAccountRepository.update(any(UserAccount.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var useCase = new RemoveRoleFromUserUseCase(userAccountRepository, FIXED_CLOCK);

    var result = useCase.execute(userId, RoleCode.SALES);

    assertThat(result.roles()).containsExactly(RoleCode.ADMIN);
  }

  @Test
  void should_throw_when_user_does_not_have_role() {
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
    var useCase = new RemoveRoleFromUserUseCase(userAccountRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(userId, RoleCode.SALES))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("user does not have role");
  }

  @Test
  void should_throw_when_removing_last_role() {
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
    var useCase = new RemoveRoleFromUserUseCase(userAccountRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(userId, RoleCode.ADMIN))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("user must have at least one role");
  }
}
