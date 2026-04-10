# C4 Context

Visao C4 nivel 1 do sistema da grafica no contexto de negocio.

```mermaid
flowchart LR
    atendente[Atendente Comercial]
    operador[Operador de Producao]
    financeiro[Financeiro]
    admin[Administrador]

    sistema[Plataforma de Gestao da Grafica]

    email[Sistema de Email Futuro]
    pagamento[Gateway de Pagamento Futuro]
    storage[Armazenamento de Arquivos Futuro]

    atendente -->|cadastra cliente, cria orcamento, acompanha pedido| sistema
    operador -->|inicia e finaliza jobs de producao| sistema
    financeiro -->|consulta parcelas e registra recebimentos| sistema
    admin -->|gerencia usuarios, papeis e catalogo| sistema

    sistema -. notificacoes .-> email
    sistema -. cobranca online .-> pagamento
    sistema -. anexos de arte .-> storage
```

## Leitura

O sistema centraliza o fluxo operacional da grafica e se integra no futuro com servicos externos, mas a V1 continua funcional mesmo sem essas integracoes.