package com.portfolio.agendamento.repository;

import com.portfolio.agendamento.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Filtrado automaticamente por tenant_id via Hibernate @Filter (ver
 * Servico e TenantFilterEnabler).
 */
public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findAllByAtivoTrueOrderByNomeAsc();
}
