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
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeactivateUserUseCaseTest {

  @Mock private UserAccountRepository userAccountRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_deactivate_active_user() {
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
    given(userAccountRepository.update(any(UserAccount.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var useCase = new DeactivateUserUseCase(userAccountRepository, FIXED_CLOCK);

    var result = useCase.execute(userId);

    assertThat(result.active()).isFalse();
  }

  @Test
  void should_throw_when_user_not_found() {
    var userId = UUID.randomUUID();
    given(userAccountRepository.findById(userId)).willReturn(Optional.empty());
    var useCase = new DeactivateUserUseCase(userAccountRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(userId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("user not found");
  }

  @Test
  void should_throw_when_user_already_inactive() {
    var userId = UUID.randomUUID();
    var user =
        UserAccount.create(
            userId,
            "User",
            "user@test.com",
            "$hash",
            Set.of(RoleCode.ADMIN),
            OffsetDateTime.now(FIXED_CLOCK));
    user.deactivate(OffsetDateTime.now(FIXED_CLOCK));
    given(userAccountRepository.findById(userId)).willReturn(Optional.of(user));
    var useCase = new DeactivateUserUseCase(userAccountRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(userId)).isInstanceOf(IllegalStateException.class);
  }
}
