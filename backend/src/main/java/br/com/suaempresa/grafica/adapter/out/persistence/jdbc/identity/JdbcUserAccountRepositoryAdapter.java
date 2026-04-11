package br.com.suaempresa.grafica.adapter.out.persistence.jdbc.identity;

import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.UserAccount;
import br.com.suaempresa.grafica.domain.identity.port.RoleRepository;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcUserAccountRepositoryAdapter implements UserAccountRepository {

    private final JdbcTemplate jdbcTemplate;
    private final RoleRepository roleRepository;

    public JdbcUserAccountRepositoryAdapter(JdbcTemplate jdbcTemplate, RoleRepository roleRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.roleRepository = roleRepository;
    }

    @Override
    public Optional<UserAccount> findById(UUID id) {
        var users = jdbcTemplate.query(
                """
                select id, name, email, password_hash, active, created_at, updated_at
                from users
                where id = ?
                """,
                (resultSet, rowNum) -> UserAccount.restore(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getString("password_hash"),
                        loadRoles(resultSet.getObject("id", UUID.class)),
                        resultSet.getBoolean("active"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("updated_at", java.time.OffsetDateTime.class)),
                id);
        return users.stream().findFirst();
    }

    @Override
    public Optional<UserAccount> findByEmail(String email) {
        var users = jdbcTemplate.query(
                """
                select id
                from users
                where lower(email) = lower(?)
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class),
                email);
        return users.stream().findFirst().flatMap(this::findById);
    }

    @Override
    public List<UserAccount> findAll() {
        var userIds = jdbcTemplate.query(
                """
                select id
                from users
                order by created_at asc, email asc
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class));
        return userIds.stream().map(this::findById).flatMap(Optional::stream).toList();
    }

    @Override
    @Transactional
    public UserAccount save(UserAccount userAccount) {
        jdbcTemplate.update(
                """
                insert into users (id, name, email, password_hash, active, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?)
                """,
                userAccount.id(),
                userAccount.name(),
                userAccount.email(),
                userAccount.passwordHash(),
                userAccount.active(),
                userAccount.createdAt(),
                userAccount.updatedAt());

        var rolesByCode = roleRepository.findByCodes(userAccount.roles());
        for (var roleCode : userAccount.roles()) {
            var role = rolesByCode.get(roleCode);
            if (role == null) {
                throw new IllegalStateException("role not found: " + roleCode);
            }
            jdbcTemplate.update(
                    """
                    insert into user_roles (user_id, role_id)
                    values (?, ?)
                    """,
                    userAccount.id(),
                    role.id());
        }

        return findById(userAccount.id()).orElseThrow();
    }

    @Override
    @Transactional
    public UserAccount update(UserAccount userAccount) {
        jdbcTemplate.update(
                """
                update users
                set name = ?, email = ?, password_hash = ?, active = ?, updated_at = ?
                where id = ?
                """,
                userAccount.name(),
                userAccount.email(),
                userAccount.passwordHash(),
                userAccount.active(),
                userAccount.updatedAt(),
                userAccount.id());

        jdbcTemplate.update(
                """
                delete from user_roles
                where user_id = ?
                """,
                userAccount.id());

        var rolesByCode = roleRepository.findByCodes(userAccount.roles());
        for (var roleCode : userAccount.roles()) {
            var role = rolesByCode.get(roleCode);
            if (role == null) {
                throw new IllegalStateException("role not found: " + roleCode);
            }
            jdbcTemplate.update(
                    """
                    insert into user_roles (user_id, role_id)
                    values (?, ?)
                    """,
                    userAccount.id(),
                    role.id());
        }

        return findById(userAccount.id()).orElseThrow();
    }

    private Set<RoleCode> loadRoles(UUID userId) {
        return new LinkedHashSet<>(jdbcTemplate.query(
                """
                select r.code
                from roles r
                join user_roles ur on ur.role_id = r.id
                where ur.user_id = ?
                order by r.code
                """,
                (resultSet, rowNum) -> RoleCode.valueOf(resultSet.getString("code")),
                userId));
    }
}