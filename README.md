# Projeto Grafica CRUD

Proof of concept de uma plataforma de gestao para grafica, combinando documentacao de produto, backend em Spring Boot 4 e configuracao APM para padronizar arquitetura, testes e convencoes de desenvolvimento.

## Visao geral

O repositorio esta organizado para evoluir uma aplicacao de gestao operacional de grafica com foco em:

- clientes
- catalogo de produtos e servicos
- orcamentos e conversao para pedidos
- estoque de insumos
- producao basica
- contas a receber
- usuarios e perfis

O backend segue arquitetura hexagonal, com separacao entre dominio, casos de uso de aplicacao, adapters web e persistencia.

## Estrutura do repositorio

- `backend/`: aplicacao Java 25 + Spring Boot 4
- `docs/`: documentacao funcional, arquitetural, fluxos e ADRs
- `.github/`: instrucoes e skills consumidas pelo Copilot no repositorio
- `apm_modules/`: modulo APM local usado para distribuir convencoes e templates
- `apm.yml`: manifesto principal do projeto APM

## Stack tecnica

- Java 25 com preview features habilitadas
- Spring Boot 4.0.0
- Spring Framework 7
- Spring MVC
- Spring Security
- Spring Data JPA
- Flyway
- PostgreSQL
- JUnit + Mockito + MockMvc
- Testcontainers
- JaCoCo com meta de 90% para linhas e branches no modulo backend

## Documentacao

O ponto de entrada da documentacao de negocio e arquitetura esta em [docs/README.md](docs/README.md).

Leituras mais importantes:

- [docs/business/visao-geral.md](docs/business/visao-geral.md)
- [docs/architecture/overview.md](docs/architecture/overview.md)
- [docs/api/resources.md](docs/api/resources.md)
- [docs/flows/pedido-do-inicio-ao-fim.md](docs/flows/pedido-do-inicio-ao-fim.md)

## Backend

O modulo `backend` concentra a API HTTP da aplicacao.

Diretrizes relevantes ja aplicadas no codigo:

- casos de uso da aplicacao sao resolvidos preferencialmente por component scan, evitando configuracoes manuais desnecessarias
- erros HTTP sao padronizados com `ProblemDetail`
- controllers sao testados com `MockMvc`
- neste ambiente Boot 4, os testes de controller usam `MockMvcBuilders.standaloneSetup(...)` com `setControllerAdvice(new ApiExceptionHandler())`
- OpenAPI e Swagger UI sao expostos via springdoc

Endpoints de documentacao disponiveis no backend:

- `GET /v3/api-docs`
- `GET /v3/api-docs.yaml`
- `GET /swagger-ui.html`

## Testes

Suite atualmente presente para camada web:

- `SystemControllerWebMvcTest`
- `CustomerControllerWebMvcTest`
- `RoleControllerWebMvcTest`
- `UserControllerWebMvcTest`
- `CatalogItemControllerWebMvcTest`
- `OrderControllerWebMvcTest`
- `QuoteControllerWebMvcTest`

Tambem existem testes de integracao para fluxos HTTP e persistencia, incluindo:

- `HttpApiIntegrationTest`
- `PersistenceAdaptersIntegrationTest`

### Comandos uteis

Formatar automaticamente os arquivos Java do backend com o mesmo padrao do build:

```bash
cd backend
mvn spotless:apply
```

Validar somente a formatacao Java do backend:

```bash
cd backend
mvn spotless:check
```

Observacao: o modulo `backend` ja executa `spotless:check` na fase `validate`, usando Google Java Format 1.28.0. Na pratica, `mvn test` e `mvn verify` tambem falham se a formatacao estiver fora do padrao.

Executar a suite direcionada de controllers:

```bash
cd backend
mvn -q -Dtest=SystemControllerWebMvcTest,CustomerControllerWebMvcTest,RoleControllerWebMvcTest,UserControllerWebMvcTest,CatalogItemControllerWebMvcTest,OrderControllerWebMvcTest,QuoteControllerWebMvcTest test
```

Executar todos os testes do backend:

```bash
cd backend
mvn test
```

Executar verificacao completa com cobertura:

```bash
cd backend
mvn verify
```

## APM e convencoes do projeto

Este repositorio usa APM para manter instrucoes, skills e agentes consistentes com o codigo.

Comando util para recompilar os artefatos consumidos pelo Copilot:

```bash
apm compile --target copilot
```

As convencoes principais ficam em:

- `.github/instructions/java-spring-boot.instructions.md`
- `.github/skills/unit-test/SKILL.md`
- `.github/skills/integration-test/SKILL.md`

## Estado atual

- V1 documentada e historico funcional mantido em `docs/`
- linha `v0.2.x` implementada e consolidada ate a `v0.2.5`, conforme [docs/process/versionamento-e-release.md](docs/process/versionamento-e-release.md)
- convencao de testes web atualizada para MockMvc standalone com `ApiExceptionHandler` explicito
- branch atual segue com evolucoes incrementais e refinamentos sobre a base validada da V2