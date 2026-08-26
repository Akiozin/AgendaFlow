package com.portfolio.agendamento;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Sistema de Agendamentos SaaS Multi-tenant (Modo Demonstracao).
 *
 * Projeto de portfolio: nao possui autenticacao. O contexto do tenant
 * (empresa) e definido pelo front-end e propagado via header HTTP
 * "X-Tenant-ID" em toda requisicao.
 */
@SpringBootApplication
public class AgendamentoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgendamentoApplication.class, args);
    }
}
