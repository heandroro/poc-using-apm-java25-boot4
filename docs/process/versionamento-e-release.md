# Versionamento E Release

## Objetivo

Padronizar a forma como novas etapas do projeto sao abertas, desenvolvidas, validadas e entregues.

## Regra de versionamento

- Cada etapa relevante do projeto abre em uma branch versionada.
- A sequencia segue incremento simples: `v0.0.1`, `v0.0.2`, `v0.0.3`.
- A branch da nova etapa nasce da branch versionada anterior que representa a ultima base valida.

## Fluxo recomendado

1. Confirmar que a branch atual esta limpa e representa a ultima versao estavel da etapa anterior.
2. Criar a nova branch versionada.
3. Implementar a etapa planejada.
4. Gerar commits pequenos e semanticamente claros durante a execucao.
5. Quando a etapa envolver codigo executavel, compilar e testar antes de considerar push.
6. So publicar a branch quando a versao estiver validada de acordo com a natureza da entrega.

## Regras de commit

- Preferir commits pequenos e orientados a resultado.
- Usar mensagens claras, por exemplo:
  - `docs: define release workflow for versioned branches`
  - `feat: add initial database migrations for core entities`
  - `test: add integration tests for order conversion flow`
- Evitar juntar documentacao, schema e codigo de negocio em um unico commit grande quando puder separar.

## Politica de push

- Cada branch versionada concluida pode ser publicada ao final da etapa.
- Mudancas so de documentacao podem ser publicadas apos revisao do conteudo.
- Mudancas com codigo exigem compilacao bem-sucedida antes do push.
- Mudancas com codigo exigem execucao dos testes relevantes antes do push.
- Se a etapa nao compilar ou nao passar nos testes, a branch nao deve ser publicada como versao valida.

## Modo de execucao continua

- A execucao do roadmap deve continuar automaticamente apos a publicacao de cada branch validada.
- Ao concluir uma versao, o proximo passo e abrir imediatamente a branch versionada seguinte a partir da base recem-validada.
- Nao e necessario aguardar novo comando do usuario entre etapas, exceto quando houver bloqueio real, ambiguidade de negocio ou necessidade de credencial/infra externa.
- O ciclo esperado por etapa e sempre: implementar, validar, commitar, publicar, atualizar documentacao/plano e iniciar a proxima etapa.
- A execucao automatica so deve parar em um destes casos:
  - falha tecnica nao resolvida com os recursos do repositorio
  - dependencia externa indisponivel
  - decisao de negocio nao definida e sem base documental suficiente
  - conclusao integral do roadmap planejado

## Ordem automatica de continuidade

1. Identificar a ultima branch versionada valida publicada.
2. Criar a proxima branch versionada incremental a partir dela.
3. Executar a proxima fatia do roadmap com escopo fechado e verificavel.
4. Rodar build e testes aderentes ao escopo da etapa.
5. Commitar com mensagem semantica e publicar a branch.
6. Atualizar o estado do roadmap e iniciar imediatamente a etapa seguinte.

## Checklists por tipo de entrega

### Documentacao

- Estrutura de arquivos criada
- Links internos validos
- Diagramas Mermaid renderizados
- Escopo e decisoes coerentes com o plano

### Codigo

- Build executado com sucesso
- Testes unitarios executados
- Testes de integracao executados quando afetados
- Contratos e documentacao atualizados

## Estado atual

- `v0.0.1`: base documental inicial do projeto
- `v0.0.2`: etapa reservada para continuidade planejada com fluxo de versionamento formalizado
- `v0.0.3`: dominio inicial e casos de uso base para customer, quote e order
- `v0.0.4`: persistencia JPA inicial e validacao com PostgreSQL real via Testcontainers
- `v0.0.5`: API HTTP inicial para customers e quotes
- `v0.0.6`: ciclo de vida de quotes e conversao para orders
- `v0.0.7`: autenticacao em banco e autorizacao por perfil
- `v0.0.8`: administracao de usuarios e perfis
- `v0.0.9`: materiais e movimentacao inicial de estoque
- `v0.1.0`: CRUD inicial de catalog items com autorizacao coerente com vendas e administracao
- `v0.1.1`: composicao de catalog items por materiais e consulta de estrutura de consumo
- `v0.1.2`: integracao de catalog items aos fluxos de quote e order
- `v0.1.3`: criacao e acompanhamento basico de production jobs
- `v0.1.4`: apontamento de producao com consumo automatico de material e baixa de estoque
- `v0.1.5`: receivables com geracao inicial por pedido e registro de pagamento
- `v0.1.6`: operacoes faltantes de customers, materials, users e quotes previstas na V1 documentada
- `v0.1.7`: consolidacao dos testes ponta a ponta e revisao da documentacao final da V1
- `v0.2.0`: abertura da V2 com alinhamento de versionamento e roadmap incremental

## Roadmap restante com execucao automatica

1. `v0.2.1`: implementar enderecos de clientes com CRUD e validacoes de consistencia.
2. `v0.2.2`: completar operacoes administrativas de catalog items, incluindo update e ativacao/desativacao.
3. `v0.2.3`: expandir pedidos com criacao direta, listagem e transicoes basicas de aprovacao e cancelamento.
4. `v0.2.4`: fechar o ciclo operacional de pedidos e producao com estados explicitos de start, pause, finish, ready e deliver.
5. `v0.2.5`: consolidar expiracao de quotes, autorizacao por perfil nos fluxos novos e regressao integrada da V2.

Enquanto nao houver novo escopo definido, a `v0.2.0` representa a abertura formal da V2 a partir da base validada da `v0.1.7`.
*** Add File: /Volumes/Dock/ai/copilot/poc-using-apm-java25-boot4/docs/process/roadmap-v2.md
# Roadmap V2

## Objetivo

Organizar a segunda etapa do produto a partir da base validada da V1, focando no fechamento das operacoes administrativas e operacionais que permaneceram fora da API implementada.

## Direcao

- manter a arquitetura hexagonal e o padrao de branches versionadas
- evoluir a API sem quebrar os contratos ja validados na V1
- priorizar fatias pequenas com valor operacional completo e cobertura de integracao

## Sequencia inicial

1. `v0.2.0`: kickoff da V2, alinhamento de versionamento e publicacao do roadmap.
2. `v0.2.1`: enderecos de clientes.
3. `v0.2.2`: operacoes faltantes de catalog items.
4. `v0.2.3`: pedidos com operacoes administrativas basicas.
5. `v0.2.4`: fechamento do ciclo operacional de pedidos e producao.
6. `v0.2.5`: endurecimento de regras, autorizacao e regressao da V2.

## Escopo previsto por etapa

### v0.2.1

- adicionar endpoints de enderecos de clientes previstos desde o desenho inicial
- persistir e validar dados basicos de endereco
- cobrir o fluxo HTTP de inclusao, alteracao e remocao

### v0.2.2

- completar `PUT /api/catalog-items/{id}`
- expor ativacao e desativacao de item de catalogo
- validar impacto em quotes novas quando item estiver inativo

### v0.2.3

- permitir criacao direta de pedidos quando nao houver quote de origem
- expor listagem de pedidos
- suportar aprovacao e cancelamento de pedido dentro das regras atuais de dominio

### v0.2.4

- explicitar transicoes operacionais de pedido e producao na API
- suportar `start`, `pause` e `finish` de production job quando fizer sentido no dominio
- suportar `mark-ready` e `deliver` no fluxo de pedido

### v0.2.5

- implementar expiracao de quotes quando a regra for disparada pelo caso de uso
- ampliar matriz de autorizacao por perfil para os novos endpoints
- consolidar testes de regressao e documentacao final da V2

## Criterios de continuidade

- cada versao deve manter a base compilando e com testes relevantes verdes
- cada etapa deve atualizar a documentacao de recursos e transicoes quando houver mudanca de contrato
- o roadmap pode ser refinado durante a execucao, desde que preserve fatias fechadas e verificaveis