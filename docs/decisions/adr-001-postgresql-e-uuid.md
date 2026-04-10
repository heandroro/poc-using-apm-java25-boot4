# ADR 001 - PostgreSQL e UUID

## Status

Aceito

## Contexto

O sistema precisa de consistencia relacional, historico transacional e flexibilidade para crescer sem acoplamento a chaves sequenciais visiveis externamente.

## Decisao

Usar PostgreSQL como banco principal e UUID como identificador das entidades de dominio.

## Consequencias

- Melhor suporte a integridade relacional e consultas operacionais.
- IDs podem ser gerados de forma descentralizada.
- Exige cuidado com indices e ordenacao por data para evitar leitura baseada em UUID.