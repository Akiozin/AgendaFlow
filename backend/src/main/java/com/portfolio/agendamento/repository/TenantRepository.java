package com.portfolio.agendamento.repository;

import com.portfolio.agendamento.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository de Tenant. Nao ha filtro de tenant aqui: esta e a UNICA
 * entidade global do sistema, consultada pelo TenantInterceptor e pelo
 * endpoint publico que alimenta o seletor de empresas no front-end.
 */
public interface TenantRepository extends JpaRepository<Tenant, Long> {
}
