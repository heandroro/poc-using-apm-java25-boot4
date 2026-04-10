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

## Roadmap restante com execucao automatica

1. `v0.1.0`: implementar `catalog_items` com CRUD inicial e autorizacao coerente com vendas/administracao.
2. `v0.1.1`: implementar composicao `catalog_item_materials` e consulta de estrutura de consumo por item.
3. `v0.1.2`: integrar `catalog_items` aos fluxos de quote e order, incluindo leitura de item de catalogo nos itens comerciais.
4. `v0.1.3`: implementar `production_jobs` e `production_job_items` com criacao e acompanhamento basico.
5. `v0.1.4`: implementar apontamento de producao com consumo de material e baixa de estoque vinculada a ordem/producao.
6. `v0.1.5`: implementar `receivables` com geracao inicial por pedido e registro de pagamento.
7. `v0.1.6`: completar operacoes faltantes de customers, materials, users e quotes previstas na V1 documentada.
8. `v0.1.7`: consolidar testes de integracao dos fluxos ponta a ponta e revisar documentacao final da V1.

Enquanto nao houver bloqueio, a finalizacao de cada uma dessas versoes deve disparar automaticamente a abertura e execucao da etapa seguinte.