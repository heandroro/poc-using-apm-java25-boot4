package br.com.suaempresa.grafica.domain.identity.port;

import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository {

    Optional<UserAccount> findById(UUID id);

    Optional<UserAccount> findByEmail(String email);

    List<UserAccount> findAll();

    UserAccount save(UserAccount userAccount);

    UserAccount update(UserAccount userAccount);
}