package com.portfolio.agendamento.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

/**
 * Profissional que presta servicos dentro de um tenant (ex.: cabeleireiro,
 * dentista, consultor). Isolado por tenant_id via Hibernate @Filter.
 */
@Entity
@Table(name = "profissionais")
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@Getter
@Setter
@NoArgsConstructor
public class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private Long tenantId;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, length = 150)
    private String especialidade;

    @Column(nullable = false)
    private boolean ativo = true;
}
