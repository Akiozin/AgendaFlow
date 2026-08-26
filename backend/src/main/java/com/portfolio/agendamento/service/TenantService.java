package com.portfolio.agendamento.service;

import com.portfolio.agendamento.dto.TenantResponse;
import com.portfolio.agendamento.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Unico service do sistema que NAO usa TenantFilterEnabler: Tenant e a
 * entidade raiz do isolamento multi-tenant e este endpoint e justamente o
 * que alimenta o seletor de empresas do front-end, antes de qualquer
 * tenant ter sido escolhido.
 */
@Service
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public List<TenantResponse> listarTodos() {
        return tenantRepository.findAll().stream()
                .map(TenantResponse::from)
                .toList();
    }
}
