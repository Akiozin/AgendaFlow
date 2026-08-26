package com.portfolio.agendamento.dto;

import com.portfolio.agendamento.model.Tenant;

public record TenantResponse(Long id, String nomeFantasia, String cnpjFicticio) {

    public static TenantResponse from(Tenant tenant) {
        return new TenantResponse(tenant.getId(), tenant.getNomeFantasia(), tenant.getCnpjFicticio());
    }
}
