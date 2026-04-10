# ADR 002 - Hexagonal Architecture

## Status

Aceito

## Contexto

O projeto possui regras de negocio que nao devem ficar acopladas ao framework, ao banco ou aos controllers REST.

## Decisao

Adotar arquitetura hexagonal com separacao clara entre domain, application, adapters e infrastructure.

## Consequencias

- Regras do negocio ficam mais testaveis.
- Persistencia e interface HTTP podem evoluir com menor impacto.
- A equipe precisa manter disciplina para nao vazar anotacoes e dependencias tecnicas para o dominio.