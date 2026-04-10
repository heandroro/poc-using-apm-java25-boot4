# Regras de Negocio

## Clientes

- O cliente pode ser `PERSON` ou `COMPANY`.
- Documento deve ser unico quando informado.
- O cliente pode ser desativado sem perder historico.

## Catalogo

- O item de catalogo pode ser `PRODUCT` ou `SERVICE`.
- SKU e opcional, mas unico quando preenchido.
- Item desativado nao deve ser oferecido em novos cadastros operacionais sem permissao administrativa.

## Orcamentos

- Orcamento nasce em `DRAFT`.
- Apenas orcamentos `SENT` podem ser aprovados ou rejeitados.
- Apenas orcamentos `APPROVED` podem ser convertidos em pedido.
- Um orcamento pode originar no maximo um pedido.

## Pedidos

- Pedido pode nascer direto ou a partir de um orcamento aprovado.
- Pedido `CANCELLED` nao pode voltar a fluxo ativo.
- Pedido precisa estar `APPROVED` antes de entrar em producao.
- Pedido so pode ser entregue quando estiver `READY`.

## Estoque

- Estoque controla insumos, nao produto acabado.
- Toda alteracao relevante de saldo deve gerar movimentacao.
- Baixa de insumo ligada a producao deve manter referencia do contexto.

## Producao

- Job de producao pertence a um pedido.
- Job finalizado nao pode receber nova execucao.
- Item de job nao deve ultrapassar a quantidade planejada sem autorizacao.

## Financeiro

- Conta a receber pertence a um pedido.
- Uma parcela e identificada por `order_id + installment_number`.
- Registro de pagamento parcial deve manter a parcela aberta ate quitacao.

## Usuarios e acesso

- Usuario possui um ou mais papeis.
- Usuario inativo nao autentica nem executa operacoes.