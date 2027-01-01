package com.portfolio.agendamento.repository;

import com.portfolio.agendamento.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Filtrado automaticamente por tenant_id via Hibernate @Filter (ver
 * Servico e TenantFilterEnabler).
 */
public interface ServicoRepository extends JpaRepository<Servico, Long> {

    /** Consulta explicita para o @Filter valer na busca por ID (ver ProfissionalRepository). */
    @Override
    @Query("SELECT s FROM Servico s WHERE s.id = :id")
    Optional<Servico> findById(@Param("id") Long id);

    List<Servico> findAllByAtivoTrueOrderByNomeAsc();
}
