package br.com.suaempresa.grafica.application.identity.usecase;

import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.RoleRepository;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class AssignRoleToUserUseCase {

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final Clock clock;

    public AssignRoleToUserUseCase(UserAccountRepository userAccountRepository, RoleRepository roleRepository, Clock clock) {
        this.userAccountRepository = Objects.requireNonNull(userAccountRepository, "userAccountRepository must not be null");
        this.roleRepository = Objects.requireNonNull(roleRepository, "roleRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public UserAccount execute(UUID userId, RoleCode roleCode) {
        Objects.requireNonNull(userId, "userId must not be null");
        Objects.requireNonNull(roleCode, "roleCode must not be null");
        var user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("user not found"));
        if (user.roles().contains(roleCode)) {
            throw new IllegalStateException("user already has role");
        }
        var roles = roleRepository.findByCodes(java.util.Set.of(roleCode));
        if (!roles.containsKey(roleCode)) {
            throw new IllegalArgumentException("role is invalid");
        }
        var updatedRoles = EnumSet.copyOf(user.roles());
        updatedRoles.add(roleCode);
        var updated = user.withRoles(updatedRoles, OffsetDateTime.now(clock));
        return userAccountRepository.update(updated);
    }
}