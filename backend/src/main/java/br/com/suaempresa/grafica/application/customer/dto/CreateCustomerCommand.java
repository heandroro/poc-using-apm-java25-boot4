package br.com.suaempresa.grafica.application.customer.dto;

import br.com.suaempresa.grafica.domain.customer.model.CustomerType;

public record CreateCustomerCommand(
        CustomerType type,
        String name,
        String tradeName,
        String document) {
}