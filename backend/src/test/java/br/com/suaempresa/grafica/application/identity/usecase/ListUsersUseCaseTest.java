package br.com.suaempresa.grafica.application.identity.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListUsersUseCaseTest {

  @Mock private UserAccountRepository userAccountRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_return_all_users() {
    var user =
        UserAccount.create(
            UUID.randomUUID(),
            "User",
            "user@test.com",
            "$hash",
            Set.of(RoleCode.ADMIN),
            OffsetDateTime.now(FIXED_CLOCK));
    given(userAccountRepository.findAll()).willReturn(List.of(user));
    var useCase = new ListUsersUseCase(userAccountRepository);

    var result = useCase.execute();

    assertThat(result).hasSize(1);
  }

  @Test
  void should_return_empty_list_when_no_users() {
    given(userAccountRepository.findAll()).willReturn(List.of());
    var useCase = new ListUsersUseCase(userAccountRepository);

    var result = useCase.execute();

    assertThat(result).isEmpty();
  }
}
