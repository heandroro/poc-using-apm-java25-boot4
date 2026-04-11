package br.com.suaempresa.grafica.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

  private static final String BASIC_AUTH_SCHEME = "basicAuth";

  @Bean
  OpenAPI graficaOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Grafica API")
                .description(
                    "API HTTP para operacao de clientes, catalogo, orcamentos, pedidos, estoque,"
                        + " producao e recebiveis.")
                .version("v0.2.5-SNAPSHOT"))
        .components(
            new Components()
                .addSecuritySchemes(
                    BASIC_AUTH_SCHEME,
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("basic")
                        .description("Autenticacao HTTP Basic para endpoints protegidos.")))
        .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH_SCHEME));
  }
}
