package br.com.suaempresa.grafica.domain.identity.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class SystemRoleTest {

    @Test
    void should_create_system_role_when_valid_data() {
        var role = new SystemRole(UUID.randomUUID(), RoleCode.ADMIN, "Administrator");

        assertThat(role.code()).isEqualTo(RoleCode.ADMIN);
        assertThat(role.description()).isEqualTo("Administrator");
    }

    @Test
    void should_throw_exception_when_description_is_blank() {
        assertThatThrownBy(() -> new SystemRole(UUID.randomUUID(), RoleCode.ADMIN, "  "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("description must not be blank");
    }

    @Test
    void should_trim_description() {
        var role = new SystemRole(UUID.randomUUID(), RoleCode.SALES, "  Sales Team  ");

        assertThat(role.description()).isEqualTo("Sales Team");
    }
}
