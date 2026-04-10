# ADR 003 - Pedido Basico Na V1

## Status

Aceito

## Contexto

O dominio de grafica pode crescer rapidamente com arte, anexos, aprovacoes visuais, acabamento detalhado e workflow por etapa. Tentar resolver tudo na primeira entrega aumenta muito a complexidade.

## Decisao

Na V1, o pedido tera itens basicos com descricao, quantidade, preco, desconto e medidas opcionais. Recursos de arte e especificacoes avancadas ficam para uma evolucao posterior.

## Consequencias

- A primeira entrega fica menor e mais executavel.
- O modelo de banco permanece mais simples.
- Uma fase futura precisara adicionar tabelas complementares para anexos, aprovacoes e especificacoes detalhadas.