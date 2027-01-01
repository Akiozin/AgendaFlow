/**
 * Define, em um unico lugar, o filtro Hibernate usado para isolamento
 * multi-tenant ("Shared Database, Shared Schema"). Toda entidade cujo
 * isolamento depende da coluna tenant_id aplica @Filter(name = "tenantFilter")
 * referenciando esta definicao (ver Profissional, Servico, Agendamento).
 */
@org.hibernate.annotations.FilterDef(
        name = "tenantFilter",
        // Sem isto, o filtro nao vale para findById e uma empresa le dados de outra.
        applyToLoadByKey = true,
        parameters = @org.hibernate.annotations.ParamDef(name = "tenantId", type = Long.class)
)
package com.portfolio.agendamento.model;
