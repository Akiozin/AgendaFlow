package com.portfolio.agendamento.repository;

import com.portfolio.agendamento.model.Agendamento;
import com.portfolio.agendamento.model.StatusAgendamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Filtrado automaticamente por tenant_id via Hibernate @Filter (ver
 * Agendamento e TenantFilterEnabler). A checagem de conflito de horario
 * (findConflitantes) recebe o tenantId explicitamente tambem, como camada
 * extra de seguranca, ja que essa e a regra de negocio mais critica do
 * sistema e nao pode falhar por nenhum motivo.
 */
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    /** Consulta explicita para o @Filter valer na busca por ID (ver ProfissionalRepository). */
    @Override
    @Query("SELECT a FROM Agendamento a WHERE a.id = :id")
    Optional<Agendamento> findById(@Param("id") Long id);

    /**
     * Lista paginada de agendamentos dentro de um intervalo de data/hora,
     * com filtro opcional de status e/ou profissional. Usada pelo
     * dashboard (visao do dia/semana) e pela tela de listagem geral.
     */
    @Query("""
            SELECT a FROM Agendamento a
            WHERE a.dataHora >= :inicio
              AND a.dataHora < :fim
              AND (:status IS NULL OR a.status = :status)
              AND (:profissionalId IS NULL OR a.profissionalId = :profissionalId)
            ORDER BY a.dataHora ASC
            """)
    Page<Agendamento> buscarComFiltros(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("status") StatusAgendamento status,
            @Param("profissionalId") Long profissionalId,
            Pageable pageable
    );

    /**
     * Retorna TODOS os agendamentos ainda "ativos" (PENDENTE ou CONFIRMADO)
     * de um profissional, dentro de uma janela de datas que certamente
     * contem qualquer possivel conflito com o novo horario pretendido.
     *
     * A comparacao fina de sobreposicao de intervalos [inicio, fim) e feita
     * em Java, no AgendamentoService (metodo haConflito), e nao aqui via
     * SQL/JPQL. Essa escolha e deliberada: funcoes de soma de intervalo de
     * tempo (TIMESTAMPADD, INTERVAL, etc.) tem sintaxes diferentes em
     * H2/PostgreSQL/MySQL, e calcular em Java mantém a regra de negocio
     * 100% portavel entre os bancos suportados pelo projeto, alem de mais
     * facil de testar isoladamente.
     *
     * tenantId e passado explicitamente (alem do Hibernate @Filter, que ja
     * cobre isolamento automatico) como camada extra de seguranca nessa
     * consulta especifica, por ser a base da regra de negocio mais critica
     * do sistema.
     */
    @Query("""
            SELECT a FROM Agendamento a
            WHERE a.tenantId = :tenantId
              AND a.profissionalId = :profissionalId
              AND a.status <> :statusExcluido
              AND a.dataHora >= :janelaInicio
              AND a.dataHora < :janelaFim
            """)
    java.util.List<Agendamento> findAtivosDoProfissionalNaJanela(
            @Param("tenantId") Long tenantId,
            @Param("profissionalId") Long profissionalId,
            @Param("janelaInicio") LocalDateTime janelaInicio,
            @Param("janelaFim") LocalDateTime janelaFim,
            @Param("statusExcluido") StatusAgendamento statusExcluido
    );
}
