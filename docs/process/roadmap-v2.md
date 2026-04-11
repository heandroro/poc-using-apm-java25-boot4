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

## Estado atual

- `v0.2.0` publicada com o kickoff da V2
- `v0.2.1` concluida com suporte a enderecos de clientes
- `v0.2.2` concluida com operacoes administrativas de catalog items
- `v0.2.3` concluida com pedidos administrativos basicos
- `v0.2.4` concluida com o ciclo operacional explicito de pedidos e producao
- `v0.2.5` concluida com expiracao de quotes, autorizacao refinada e regressao final
- roadmap da V2 encerrado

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