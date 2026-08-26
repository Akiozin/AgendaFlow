package com.portfolio.agendamento.repository;

import com.portfolio.agendamento.model.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * IMPORTANTE: todos os metodos aqui SO retornam dados do tenant ativo
 * porque a entidade Profissional possui @Filter(name = "tenantFilter").
 * O filtro precisa estar habilitado na Session (ver TenantFilterEnabler)
 * antes de qualquer chamada a este repository.
 */
public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {

    List<Profissional> findAllByAtivoTrueOrderByNomeAsc();
}
