package br.com.suaempresa.grafica.application.identity.usecase;

import br.com.suaempresa.grafica.application.identity.dto.CreateUserCommand;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.RoleRepository;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public final class CreateUserUseCase {

    private final UserAccountRepository userAccountRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public CreateUserUseCase(
            UserAccountRepository userAccountRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            Clock clock) {
        this.userAccountRepository = Objects.requireNonNull(userAccountRepository, "userAccountRepository must not be null");
        this.roleRepository = Objects.requireNonNull(roleRepository, "roleRepository must not be null");
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder, "passwordEncoder must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public UserAccount execute(CreateUserCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        userAccountRepository.findByEmail(command.email())
                .ifPresent(existing -> {
                    throw new IllegalStateException("user email already exists");
                });

        var roles = roleRepository.findByCodes(command.roles());
        if (roles.size() != command.roles().size()) {
            throw new IllegalArgumentException("one or more roles are invalid");
        }

        var now = OffsetDateTime.now(clock);
        var user = UserAccount.create(
                UUID.randomUUID(),
                command.name(),
                command.email(),
                passwordEncoder.encode(command.rawPassword()),
                command.roles(),
                now);
        return userAccountRepository.save(user);
    }
}