package br.com.suaempresa.grafica.domain.identity.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class UserAccountTest {

    private static final UUID ID = UUID.randomUUID();
    private static final OffsetDateTime NOW = OffsetDateTime.now();

    private UserAccount activeUser() {
        return UserAccount.create(ID, "Admin User", "admin@empresa.com",
                "$2a$10$hash", Set.of(RoleCode.ADMIN), NOW);
    }

    @Nested
    class WhenCreating {

        @Test
        void should_create_active_user_when_valid_data() {
            var user = activeUser();

            assertThat(user.id()).isEqualTo(ID);
            assertThat(user.name()).isEqualTo("Admin User");
            assertThat(user.email()).isEqualTo("admin@empresa.com");
            assertThat(user.passwordHash()).isEqualTo("$2a$10$hash");
            assertThat(user.roles()).containsExactly(RoleCode.ADMIN);
            assertThat(user.active()).isTrue();
        }

        @Test
        void should_normalize_email_to_lowercase() {
            var user = UserAccount.create(ID, "User", "USER@Empresa.COM",
                    "$2a$10$hash", Set.of(RoleCode.SALES), NOW);

            assertThat(user.email()).isEqualTo("user@empresa.com");
        }

        @Test
        void should_throw_when_name_is_blank() {
            assertThatThrownBy(() -> UserAccount.create(
                    ID, "  ", "email@test.com", "$2a$10$hash", Set.of(RoleCode.ADMIN), NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("name must not be blank");
        }

        @Test
        void should_throw_when_email_is_blank() {
            assertThatThrownBy(() -> UserAccount.create(
                    ID, "User", "  ", "$2a$10$hash", Set.of(RoleCode.ADMIN), NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("email must not be blank");
        }

        @Test
        void should_throw_when_password_hash_is_blank() {
            assertThatThrownBy(() -> UserAccount.create(
                    ID, "User", "email@test.com", "  ", Set.of(RoleCode.ADMIN), NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("passwordHash must not be blank");
        }

        @Test
        void should_throw_when_roles_are_empty() {
            assertThatThrownBy(() -> UserAccount.create(
                    ID, "User", "email@test.com", "$2a$10$hash", Set.of(), NOW))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("user must have at least one role");
        }

        @Test
        void should_throw_when_roles_are_null() {
            assertThatThrownBy(() -> UserAccount.create(
                    ID, "User", "email@test.com", "$2a$10$hash", null, NOW))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class WhenUpdatingProfile {

        @Test
        void should_update_name_and_email() {
            var user = activeUser();
            var later = NOW.plusHours(1);

            var updated = user.updateProfile("New Name", "new@empresa.com", later);

            assertThat(updated.name()).isEqualTo("New Name");
            assertThat(updated.email()).isEqualTo("new@empresa.com");
            assertThat(updated.updatedAt()).isEqualTo(later);
            assertThat(updated.passwordHash()).isEqualTo("$2a$10$hash"); // preserved
        }
    }

    @Nested
    class WhenChangingRoles {

        @Test
        void should_update_roles() {
            var user = activeUser();
            var later = NOW.plusHours(1);

            var updated = user.withRoles(Set.of(RoleCode.SALES, RoleCode.FINANCE), later);

            assertThat(updated.roles()).containsExactlyInAnyOrder(RoleCode.SALES, RoleCode.FINANCE);
            assertThat(updated.updatedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_new_roles_are_empty() {
            var user = activeUser();

            assertThatThrownBy(() -> user.withRoles(Set.of(), NOW.plusMinutes(1)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("user must have at least one role");
        }
    }

    @Nested
    class WhenTogglingActive {

        @Test
        void should_deactivate_active_user() {
            var user = activeUser();

            user.deactivate(NOW.plusMinutes(1));

            assertThat(user.active()).isFalse();
        }

        @Test
        void should_throw_when_already_inactive() {
            var user = activeUser();
            user.deactivate(NOW.plusMinutes(1));

            assertThatThrownBy(() -> user.deactivate(NOW.plusMinutes(2)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("user is already inactive");
        }

        @Test
        void should_activate_inactive_user() {
            var user = activeUser();
            user.deactivate(NOW.plusMinutes(1));

            user.activate(NOW.plusMinutes(2));

            assertThat(user.active()).isTrue();
        }

        @Test
        void should_throw_when_already_active() {
            var user = activeUser();

            assertThatThrownBy(() -> user.activate(NOW.plusMinutes(1)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("user is already active");
        }
    }

    @Nested
    class WhenRestoring {

        @Test
        void should_restore_with_all_fields() {
            var user = UserAccount.restore(ID, "Admin", "admin@empresa.com",
                    "$2a$10$hash", Set.of(RoleCode.ADMIN, RoleCode.SALES),
                    false, NOW.minusDays(1), NOW);

            assertThat(user.active()).isFalse();
            assertThat(user.roles()).hasSize(2);
        }
    }
}
