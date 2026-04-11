package br.com.suaempresa.grafica.application.identity.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.identity.dto.UpdateUserCommand;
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
class UpdateUserUseCaseTest {

  @Mock private UserAccountRepository userAccountRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_update_user_when_valid() {
    var userId = UUID.randomUUID();
    var user =
        UserAccount.create(
            userId,
            "OldName",
            "old@test.com",
            "$hash",
            Set.of(RoleCode.ADMIN),
            OffsetDateTime.now(FIXED_CLOCK));
    given(userAccountRepository.findById(userId)).willReturn(Optional.of(user));
    given(userAccountRepository.findByEmail("new@test.com")).willReturn(Optional.empty());
    given(userAccountRepository.update(any(UserAccount.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var useCase = new UpdateUserUseCase(userAccountRepository, FIXED_CLOCK);
    var command = new UpdateUserCommand(userId, "NewName", "new@test.com");

    var result = useCase.execute(command);

    assertThat(result.name()).isEqualTo("NewName");
    assertThat(result.email()).isEqualTo("new@test.com");
  }

  @Test
  void should_throw_when_user_not_found() {
    var userId = UUID.randomUUID();
    given(userAccountRepository.findById(userId)).willReturn(Optional.empty());
    var useCase = new UpdateUserUseCase(userAccountRepository, FIXED_CLOCK);
    var command = new UpdateUserCommand(userId, "Name", "email@test.com");

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("user not found");
  }

  @Test
  void should_throw_when_email_already_taken() {
    var userId = UUID.randomUUID();
    var user =
        UserAccount.create(
            userId,
            "User",
            "user@test.com",
            "$hash",
            Set.of(RoleCode.ADMIN),
            OffsetDateTime.now(FIXED_CLOCK));
    var other =
        UserAccount.create(
            UUID.randomUUID(),
            "Other",
            "taken@test.com",
            "$hash",
            Set.of(RoleCode.SALES),
            OffsetDateTime.now(FIXED_CLOCK));
    given(userAccountRepository.findById(userId)).willReturn(Optional.of(user));
    given(userAccountRepository.findByEmail("taken@test.com")).willReturn(Optional.of(other));
    var useCase = new UpdateUserUseCase(userAccountRepository, FIXED_CLOCK);
    var command = new UpdateUserCommand(userId, "User", "taken@test.com");

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("user email already exists");
  }
}
