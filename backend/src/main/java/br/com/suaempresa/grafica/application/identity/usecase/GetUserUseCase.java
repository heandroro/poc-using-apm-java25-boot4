package br.com.suaempresa.grafica.application.identity.usecase;

import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class GetUserUseCase {

    private final UserAccountRepository userAccountRepository;

    public GetUserUseCase(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = Objects.requireNonNull(userAccountRepository, "userAccountRepository must not be null");
    }

    public UserAccount execute(UUID userId) {
        Objects.requireNonNull(userId, "userId must not be null");
        return userAccountRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("user not found"));
    }
}