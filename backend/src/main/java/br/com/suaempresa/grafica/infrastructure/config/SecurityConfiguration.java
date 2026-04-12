package br.com.suaempresa.grafica.infrastructure.config;

import java.util.UUID;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

  private static final String ADMIN = "ADMIN";
  private static final String SALES = "SALES";
  private static final String PRODUCTION = "PRODUCTION";
  private static final String FINANCE = "FINANCE";
  private static final String[] PUBLIC_PATHS = {
    "/actuator/health",
    "/actuator/health/**",
    "/actuator/info",
    "/api/system/ping",
    "/v3/api-docs/**",
    "/v3/api-docs.yaml",
    "/swagger-ui.html",
    "/swagger-ui/**"
  };

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) {
    return http.csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(
            authorize ->
                authorize
                    .requestMatchers(PUBLIC_PATHS)
                    .permitAll()
                    .requestMatchers("/api/users/**", "/api/roles/**")
                    .hasRole(ADMIN)
                    .requestMatchers("/api/catalog-items/**")
                    .hasAnyRole(ADMIN, SALES)
                    .requestMatchers("/api/materials/**")
                    .hasAnyRole(ADMIN, PRODUCTION)
                    .requestMatchers(HttpMethod.POST, "/api/orders")
                    .hasAnyRole(ADMIN, SALES)
                    .requestMatchers(
                        HttpMethod.PATCH, "/api/orders/*/approve", "/api/orders/*/cancel")
                    .hasAnyRole(ADMIN, SALES)
                    .requestMatchers(HttpMethod.PATCH, "/api/orders/*/mark-ready")
                    .hasAnyRole(ADMIN, PRODUCTION)
                    .requestMatchers(HttpMethod.PATCH, "/api/orders/*/deliver")
                    .hasAnyRole(ADMIN, SALES)
                    .requestMatchers("/api/production-jobs/**")
                    .hasAnyRole(ADMIN, PRODUCTION)
                    .requestMatchers("/api/receivables/**")
                    .hasAnyRole(ADMIN, FINANCE)
                    .requestMatchers("/api/customers/**", "/api/quotes/**")
                    .hasAnyRole(ADMIN, SALES)
                    .requestMatchers("/api/orders/**")
                    .hasAnyRole(ADMIN, SALES, PRODUCTION, FINANCE)
                    .anyRequest()
                    .authenticated())
        .httpBasic(Customizer.withDefaults())
        .build();
  }

  @Bean
  UserDetailsService userDetailsService(JdbcTemplate jdbcTemplate) {
    return username -> {
      var users =
          jdbcTemplate.query(
              """
              select id, email, password_hash, active
              from users
              where email = ?
              """,
              (resultSet, rowNum) ->
                  new SecurityUserRow(
                      resultSet.getObject("id", UUID.class),
                      resultSet.getString("email"),
                      resultSet.getString("password_hash"),
                      resultSet.getBoolean("active")),
              username);
      if (users.isEmpty()) {
        throw new UsernameNotFoundException("user not found");
      }

      var user = users.getFirst();
      var authorities =
          jdbcTemplate.query(
              """
              select r.code
              from roles r
              join user_roles ur on ur.role_id = r.id
              where ur.user_id = ?
              order by r.code
              """,
              (resultSet, rowNum) ->
                  new SimpleGrantedAuthority("ROLE_" + resultSet.getString("code")),
              user.id());

      return User.withUsername(user.email())
          .password(user.passwordHash())
          .disabled(!user.active())
          .authorities(authorities)
          .build();
    };
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

  private record SecurityUserRow(UUID id, String email, String passwordHash, boolean active) {}
}
