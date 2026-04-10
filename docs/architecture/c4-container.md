# C4 Container

Visao C4 nivel 2 com os principais containers da solucao.

```mermaid
flowchart LR
    usuario[Usuarios Internos]

    subgraph client[Client]
        painel[Painel Web Administrativo]
    end

    subgraph platform[Plataforma da Grafica]
        api[Backend Spring Boot 4]
        auth[Seguranca e Autorizacao]
        obs[Observabilidade]
    end

    subgraph data[Data]
        db[(PostgreSQL)]
        migrations[Flyway]
    end

    externalEmail[Sistema de Email Futuro]
    externalStorage[Armazenamento Futuro]

    usuario --> painel
    painel -->|HTTP JSON| api
    api --> auth
    api --> db
    migrations --> db
    api --> obs
    api -. notificacoes .-> externalEmail
    api -. anexos .-> externalStorage
```

## Responsabilidades

- Painel Web Administrativo: interface para operacao interna.
- Backend Spring Boot 4: expor API, aplicar casos de uso e regras de negocio.
- PostgreSQL: persistir dados transacionais e historicos.
- Flyway: versionar schema e seeds basicos.
- Seguranca e Autorizacao: autenticar usuarios e validar papeis.
- Observabilidade: logs, metricas e tracing.