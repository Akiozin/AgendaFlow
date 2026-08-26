package com.portfolio.agendamento.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import java.time.LocalDateTime;

/**
 * Um agendamento de um cliente com um profissional, para um servico, em
 * uma data/hora especifica. Isolado por tenant_id via Hibernate @Filter.
 *
 * A regra de negocio de nao permitir dois agendamentos conflitantes para o
 * mesmo profissional e aplicada na camada de servico (AgendamentoService),
 * pois depende da duracao do servico escolhido — informacao que so a
 * camada de aplicacao consegue calcular de forma clara e testavel.
 */
@Entity
@Table(name = "agendamentos")
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@Getter
@Setter
@NoArgsConstructor
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private Long tenantId;

    @Column(name = "cliente_nome", nullable = false, length = 150)
    private String clienteNome;

    @Column(name = "cliente_telefone", nullable = false, length = 32)
    private String clienteTelefone;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAgendamento status = StatusAgendamento.PENDENTE;

    @Column(name = "profissional_id", nullable = false)
    private Long profissionalId;

    @Column(name = "servico_id", nullable = false)
    private Long servicoId;

    /**
     * Snapshot da duracao (em minutos) do servico NO MOMENTO da criacao do
     * agendamento. Guardamos essa copia para que a deteccao de conflito de
     * horario continue coerente mesmo que a duracao do Servico original
     * seja alterada posteriormente (o agendamento ja feito nao deve "mudar
     * de tamanho" retroativamente).
     */
    @Column(name = "duracao_minutos_snapshot", nullable = false)
    private Integer duracaoMinutosSnapshot;

    @Column(name = "observacoes", length = 500)
    private String observacoes;
}
