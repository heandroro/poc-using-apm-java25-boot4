# Projeto Grafica CRUD

Documentacao da plataforma de gestao de grafica. Este diretorio organiza a visao de negocio, a arquitetura, os fluxos criticos, a API implementada e as decisoes arquiteturais da solucao.

## Objetivo

Construir uma plataforma para operacao de uma grafica unica, cobrindo cadastro de clientes, catalogo de produtos e servicos, orcamentos, pedidos, estoque de insumos, producao basica, contas a receber e usuarios.

## Estrutura

- [glossario.md](glossario.md)
- [process/versionamento-e-release.md](process/versionamento-e-release.md)
- [process/roadmap-v2.md](process/roadmap-v2.md)
- [business/visao-geral.md](business/visao-geral.md)
- [business/regras-de-negocio.md](business/regras-de-negocio.md)
- [business/fluxo-operacional.md](business/fluxo-operacional.md)
- [architecture/overview.md](architecture/overview.md)
- [architecture/c4-context.md](architecture/c4-context.md)
- [architecture/c4-container.md](architecture/c4-container.md)
- [architecture/c4-component-backend.md](architecture/c4-component-backend.md)
- [architecture/domain-map.md](architecture/domain-map.md)
- [architecture/database-model.md](architecture/database-model.md)
- [flows/pedido-do-inicio-ao-fim.md](flows/pedido-do-inicio-ao-fim.md)
- [flows/converter-orcamento-em-pedido.md](flows/converter-orcamento-em-pedido.md)
- [flows/registrar-producao-e-baixa-de-insumo.md](flows/registrar-producao-e-baixa-de-insumo.md)
- [flows/registrar-recebimento.md](flows/registrar-recebimento.md)
- [api/resources.md](api/resources.md)
- [api/examples.md](api/examples.md)
- [api/status-transitions.md](api/status-transitions.md)
- [decisions/adr-001-postgresql-e-uuid.md](decisions/adr-001-postgresql-e-uuid.md)
- [decisions/adr-002-hexagonal-architecture.md](decisions/adr-002-hexagonal-architecture.md)
- [decisions/adr-003-pedido-basico-na-v1.md](decisions/adr-003-pedido-basico-na-v1.md)

## Ordem de leitura recomendada

1. [business/visao-geral.md](business/visao-geral.md)
2. [process/versionamento-e-release.md](process/versionamento-e-release.md)
3. [business/regras-de-negocio.md](business/regras-de-negocio.md)
4. [architecture/overview.md](architecture/overview.md)
5. [architecture/database-model.md](architecture/database-model.md)
6. [api/resources.md](api/resources.md)
7. [flows/pedido-do-inicio-ao-fim.md](flows/pedido-do-inicio-ao-fim.md)

## Referencias Spring

- Projeto atualmente usa Spring Boot `4.0.0` e Spring Framework `7.0.x` no backend
- Ultima documentacao oficial publicada consultada em 2026-04-11: Spring Boot `4.0.5`
- Ultima documentacao oficial publicada consultada em 2026-04-11: Spring Framework `7.0.6`
- Spring Boot docs: https://spring.io/projects/spring-boot
- Spring Framework docs: https://spring.io/projects/spring-framework
- Referencia Spring Framework: https://docs.spring.io/spring-framework/reference/
- Guias Spring: https://spring.io/guides

## Escopo da V1

- Clientes
- Catalogo de produtos e servicos com composicao por insumos
- Orcamentos e conversao para pedido
- Consulta de pedidos originados de orcamentos
- Estoque de insumos e movimentacoes
- Producao basica com apontamento e consumo automatico de materiais
- Contas a receber com registro de pagamento parcial e total
- Usuarios e perfis

## Fora da V1

- Multiempresa
- Fiscal completo
- Contas a pagar
- Workflow de arte detalhado
- Integracoes externas obrigatorias

## Foco atual

- V1 encerrada e validada ate a `v0.1.7`
- V2 implementada e encerrada na `v0.2.5`
- A base atual inclui enderecos de clientes, operacoes administrativas de catalogo, fluxo operacional de pedidos e endurecimento de autorizacao
- Novas evolucoes devem ser tratadas como incrementos posteriores a V2, e nao como pendencias da linha `v0.2.x`