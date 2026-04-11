package br.com.suaempresa.grafica.application.identity.usecase;

import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class DeactivateUserUseCase {

    private final UserAccountRepository userAccountRepository;
    private final Clock clock;

    public DeactivateUserUseCase(UserAccountRepository userAccountRepository, Clock clock) {
        this.userAccountRepository = Objects.requireNonNull(userAccountRepository, "userAccountRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public UserAccount execute(UUID userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        var user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("user not found"));
        user.deactivate(OffsetDateTime.now(clock));
        return userAccountRepository.update(user);
    }
}