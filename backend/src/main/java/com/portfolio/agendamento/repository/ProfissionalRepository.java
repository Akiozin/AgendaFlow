package com.portfolio.agendamento.repository;

import com.portfolio.agendamento.model.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * IMPORTANTE: todos os metodos aqui SO retornam dados do tenant ativo
 * porque a entidade Profissional possui @Filter(name = "tenantFilter").
 * O filtro precisa estar habilitado na Session (ver TenantFilterEnabler)
 * antes de qualquer chamada a este repository.
 */
public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {

    /**
     * O Hibernate nao aplica @Filter no findById padrao (EntityManager.find).
     * Com a consulta explicita, o filtro por tenant_id tambem vale aqui.
     */
    @Override
    @Query("SELECT p FROM Profissional p WHERE p.id = :id")
    Optional<Profissional> findById(@Param("id") Long id);

    List<Profissional> findAllByAtivoTrueOrderByNomeAsc();
}
