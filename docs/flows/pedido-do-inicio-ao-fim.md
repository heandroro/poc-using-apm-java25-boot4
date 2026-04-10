# Pedido Do Inicio Ao Fim

Fluxo principal do ciclo comercial, operacional e financeiro.

```mermaid
flowchart TD
    inicio[Cliente solicita atendimento] --> cliente{Cliente existe?}
    cliente -- Nao --> cadastro[Cadastrar cliente]
    cliente -- Sim --> orcamento[Criar orcamento]
    cadastro --> orcamento
    orcamento --> enviar[Enviar orcamento]
    enviar --> aprovado{Cliente aprovou?}
    aprovado -- Nao --> fimNegocio[Encerrar oportunidade ou revisar proposta]
    aprovado -- Sim --> converter[Converter em pedido]
    converter --> aprovarPedido[Aprovar pedido]
    aprovarPedido --> iniciarProd[Iniciar producao]
    iniciarProd --> consumir[Registrar baixa de insumo]
    consumir --> finalizarProd[Finalizar producao]
    finalizarProd --> pronto[Marcar pedido como pronto]
    pronto --> entregar[Entregar pedido]
    entregar --> gerarParcelas[Gerar ou acompanhar parcelas]
    gerarParcelas --> pagamento{Pagamento recebido?}
    pagamento -- Nao --> vencimento[Monitorar vencimento e inadimplencia]
    pagamento -- Sim --> baixar[Registrar recebimento]
    baixar --> fim[Fim do ciclo]
```