package br.com.suaempresa.grafica.adapter.out.persistence.jdbc.identity;

import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.SystemRole;
import br.com.suaempresa.grafica.domain.identity.port.RoleRepository;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcRoleRepositoryAdapter implements RoleRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcRoleRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<SystemRole> findAll() {
        return jdbcTemplate.query(
                """
                select id, code, description
                from roles
                order by code
                """,
                (resultSet, rowNum) -> new SystemRole(
                        resultSet.getObject("id", java.util.UUID.class),
                        RoleCode.valueOf(resultSet.getString("code")),
                        resultSet.getString("description")));
    }

    @Override
    public Map<RoleCode, SystemRole> findByCodes(Set<RoleCode> roleCodes) {
        var roles = new EnumMap<RoleCode, SystemRole>(RoleCode.class);
        for (var role : findAll()) {
            if (roleCodes.contains(role.code())) {
                roles.put(role.code(), role);
            }
        }
        return roles;
    }
}