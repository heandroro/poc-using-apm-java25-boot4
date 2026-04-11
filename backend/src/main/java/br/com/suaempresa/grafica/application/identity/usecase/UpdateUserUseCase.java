package br.com.suaempresa.grafica.application.identity.usecase;

import br.com.suaempresa.grafica.application.identity.dto.UpdateUserCommand;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class UpdateUserUseCase {

    private final UserAccountRepository userAccountRepository;
    private final Clock clock;

    public UpdateUserUseCase(UserAccountRepository userAccountRepository, Clock clock) {
        this.userAccountRepository = Objects.requireNonNull(userAccountRepository, "userAccountRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public UserAccount execute(UpdateUserCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        var user = userAccountRepository.findById(command.userId())
                .orElseThrow(() -> new NoSuchElementException("user not found"));
        userAccountRepository.findByEmail(command.email())
                .filter(found -> !found.id().equals(user.id()))
                .ifPresent(found -> {
                    throw new IllegalStateException("user email already exists");
                });
        var updated = user.updateProfile(command.name(), command.email(), OffsetDateTime.now(clock));
        return userAccountRepository.update(updated);
    }
}