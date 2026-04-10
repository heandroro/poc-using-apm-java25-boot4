package br.com.suaempresa.grafica.domain.identity.port;

import br.com.suaempresa.grafica.domain.identity.model.RoleCode;
import br.com.suaempresa.grafica.domain.identity.model.SystemRole;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface RoleRepository {

    List<SystemRole> findAll();

    Map<RoleCode, SystemRole> findByCodes(Set<RoleCode> roleCodes);
}