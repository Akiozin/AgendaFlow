package com.portfolio.agendamento.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Representa uma empresa (tenant) do SaaS. E a unica tabela do sistema que
 * NAO possui a coluna tenant_id, pois ela propria e a raiz do isolamento
 * multi-tenant: todas as demais entidades apontam para um Tenant.
 */
@Entity
@Table(name = "tenants")
@Getter
@Setter
@NoArgsConstructor
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_fantasia", nullable = false, length = 150)
    private String nomeFantasia;

    @Column(name = "cnpj_ficticio", nullable = false, length = 32)
    private String cnpjFicticio;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @PrePersist
    void prePersist() {
        this.criadoEm = Instant.now();
    }
}
