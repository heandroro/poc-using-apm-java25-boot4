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

## Proximas etapas sugeridas

1. `v0.0.5`: expor endpoints REST reais para customer e quote.
2. `v0.0.6`: adicionar adapters JPA para itens restantes e consolidar servicos de aplicacao.
3. `v0.0.7`: ampliar testes de integracao para fluxos HTTP e persistencia completa.