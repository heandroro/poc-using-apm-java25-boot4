# Overview

## Stack tecnica

- Java 25 com preview features
- Spring Boot 4
- PostgreSQL
- Flyway
- Spring Security
- Micrometer e OpenTelemetry
- Arquitetura hexagonal

## Objetivos arquiteturais

- Separar regras de negocio de detalhes tecnicos
- Permitir evolucao de API e persistencia com baixo acoplamento
- Preservar consistencia do dominio em torno dos agregados
- Facilitar testes unitarios e de integracao

## Camadas

- Domain: entidades, value objects, excecoes e portas
- Application: casos de uso, comandos, consultas e DTOs
- Adapter in: REST controllers
- Adapter out: persistencia JPA e integracoes futuras
- Infrastructure: seguranca, configuracao, observabilidade e migrations

## Modulos principais

- Customer
- Catalog
- Inventory
- Quote
- Order
- Production
- Finance
- User

## Dependencias externas previstas

- Banco PostgreSQL
- Servico de email futuro para notificacoes
- Gateway de pagamento futuro
- Armazenamento de arquivos futuro para arte e anexos