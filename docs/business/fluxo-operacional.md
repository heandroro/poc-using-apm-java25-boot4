# Fluxo Operacional

## Jornada principal

1. Atendimento cadastra ou localiza o cliente.
2. Atendimento monta o orcamento com itens do catalogo ou itens livres.
3. Orcamento e enviado ao cliente.
4. Cliente aprova o orcamento.
5. Sistema converte o orcamento em pedido.
6. Pedido e aprovado operacionalmente.
7. Producao executa os itens e registra consumo de insumos.
8. Pedido fica pronto para entrega.
9. Financeiro acompanha parcelas e registra recebimentos.

## Excecoes operacionais

- Orcamento rejeitado encerra o ciclo comercial.
- Pedido cancelado preserva historico e interrompe fluxo.
- Job pausado exige retomada explicita.
- Conta vencida deve aparecer como `OVERDUE`.

## Dependencias entre areas

- Comercial depende de catalogo atualizado.
- Producao depende de pedido aprovado.
- Estoque depende de movimentacoes consistentes.
- Financeiro depende de pedido confirmado e parcelas registradas.