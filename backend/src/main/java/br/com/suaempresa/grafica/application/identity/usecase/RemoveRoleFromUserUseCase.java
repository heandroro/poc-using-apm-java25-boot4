package br.com.suaempresa.grafica.application.identity.usecase;

import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class RemoveRoleFromUserUseCase {

    private final UserAccountRepository userAccountRepository;
    private final Clock clock;

    public RemoveRoleFromUserUseCase(UserAccountRepository userAccountRepository, Clock clock) {
        this.userAccountRepository = Objects.requireNonNull(userAccountRepository, "userAccountRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public UserAccount execute(UUID userId, RoleCode roleCode) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(roleCode, "roleCode must not be null");
        var user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("user not found"));
        if (!user.roles().contains(roleCode)) {
            throw new IllegalStateException("user does not have role");
        }
        if (user.roles().size() == 1) {
            throw new IllegalStateException("user must have at least one role");
        }
        var updatedRoles = EnumSet.copyOf(user.roles());
        updatedRoles.remove(roleCode);
        var updated = user.withRoles(updatedRoles, OffsetDateTime.now(clock));
        return userAccountRepository.update(updated);
    }
}