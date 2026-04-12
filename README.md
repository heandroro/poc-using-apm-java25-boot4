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

## Infra local

Existem tres trilhas para execucao local da aplicacao:

- `infra/local/docker-compose.yml` para bootstrap rapido com PostgreSQL e uma instancia da aplicacao.
- `infra/local/kind/` para simulacao mais fiel de Kubernetes, com PostgreSQL dentro do cluster, `Ingress NGINX` e operacao de replicas via `kubectl scale`.
- `infra/local/kind/` aplicado no contexto `docker-desktop` (Kubernetes embutido no Docker Desktop), usando `kubectl port-forward` para acesso externo.

Guia detalhado da arquitetura local, fluxos, operacao e troubleshooting:

- [infra/local/README.md](infra/local/README.md)
- [infra/local/PREREQUISITES.md](infra/local/PREREQUISITES.md) — instalacao de pre-requisitos para macOS, Linux e Windows
- [infra/local/KUBERNETES.md](infra/local/KUBERNETES.md) — guia de operacao Kubernetes (kubectl, contextos, troubleshooting e k9s)
- [infra/local/CONTAINER_COMMUNICATION.md](infra/local/CONTAINER_COMMUNICATION.md) — como app, banco, services e ingress se comunicam

### Kind com Ingress

Pre-requisitos:

- Docker Desktop ativo
- `kubectl` instalado
- `kind` instalado (binario local em `.tools/kind` nao esta no controle de versao — o bootstrap o baixa automaticamente se necessario)
- entrada local no `/etc/hosts`: `127.0.0.1 grafica.local`

Subir o cluster local, buildar a imagem, carregar no Kind e aplicar os manifests:

```bash
cd infra/local/kind
./bootstrap.sh
```

Validacoes uteis via Ingress:

```bash
curl http://grafica.local/actuator/health/liveness
curl http://grafica.local/actuator/health/readiness
curl http://grafica.local/api/system/ping
```

Comandos uteis de operacao no cluster:

```bash
kubectl get pods,svc,ingress -n grafica-local
kubectl rollout status deployment/grafica-app -n grafica-local
kubectl scale deployment/grafica-app -n grafica-local --replicas=1
kubectl scale deployment/grafica-app -n grafica-local --replicas=3
```

Remover o cluster Kind:

```bash
cd infra/local/kind

# Remover apenas o cluster Kind
./teardown.sh --kind

# Remover tudo de uma vez (Kind + Compose + Docker Desktop)
./teardown.sh --all
```

### Docker Desktop Kubernetes (sem Kind)

Usa o cluster integrado ao Docker Desktop sem necessidade de instalar `kind`. O acesso a aplicacao e feito por `port-forward`.

Pre-requisitos:

- Docker Desktop ativo com Kubernetes habilitado
- `kubectl` instalado

Aplicar manifests:

```bash
kubectl config use-context docker-desktop
kubectl apply -f infra/local/kind/namespace.yaml
kubectl apply -f infra/local/kind/postgres.yaml
kubectl apply -f infra/local/kind/app.yaml
kubectl -n grafica-local port-forward svc/grafica-app 18080:80
```

Validar via port-forward:

```bash
curl -fsS http://127.0.0.1:18080/actuator/health/readiness
curl -fsS http://127.0.0.1:18080/api/system/ping
```

Remover recursos:

```bash
cd infra/local/kind
./teardown.sh --docker-desktop
```

### Docker Compose

Subir banco e aplicacao localmente com rebuild da imagem:

```bash
cd infra/local
docker compose up --build
```

Parar e remover os containers, rede e volume do banco:

```bash
cd infra/local
docker compose down -v
```

Portas locais disponiveis no fluxo Compose:

- `localhost:5432` - PostgreSQL
- `localhost:8080` - grafica-app

Checks uteis para validar o fluxo Compose:

```bash
curl http://localhost:8080/actuator/health/readiness
curl http://localhost:8080/actuator/health/liveness
curl http://localhost:8080/api/system/ping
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
