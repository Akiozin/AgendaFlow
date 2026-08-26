package com.portfolio.agendamento.tenant;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;
import org.springframework.stereotype.Component;

/**
 * Habilita o Hibernate @Filter "tenantFilter" na Session ativa, usando o
 * tenant_id resolvido pelo TenantInterceptor para a requisicao corrente.
 *
 * COMO USAR: chame tenantFilterEnabler.apply() como a PRIMEIRA linha de
 * qualquer metodo de Service anotado com @Transactional que acesse uma
 * entidade multi-tenant (Profissional, Servico, Agendamento). Isso garante
 * que TODA consulta, atualizacao ou exclusao feita pelo Hibernate dentro
 * daquela transacao ja sai automaticamente filtrada por tenant_id — mesmo
 * buscas por ID (findById) so retornam o registro se ele pertencer ao
 * tenant ativo, o que e a base da garantia de isolamento entre empresas.
 *
 * Por que chamar explicitamente no inicio do metodo de servico, e nao via
 * AOP "magico" espalhado pelo sistema? Porque o filtro so pode ser
 * habilitado depois que a transacao (e portanto a Session do Hibernate) ja
 * esta aberta. Como o metodo de Service e o ponto de entrada da transacao
 * do Spring (@Transactional), no momento em que o corpo do metodo comeca a
 * executar a Session ja esta garantidamente vinculada a thread atual — o
 * que torna essa abordagem simples, explicita e 100% previsivel, sem
 * depender de ordem de Aspects.
 */
@Component
public class TenantFilterEnabler {

    public static final String FILTER_NAME = "tenantFilter";
    public static final String FILTER_PARAM = "tenantId";

    @PersistenceContext
    private EntityManager entityManager;

    public void apply() {
        Long tenantId = TenantContext.requireTenantId();
        Session session = entityManager.unwrap(Session.class);
        if (session.getEnabledFilter(FILTER_NAME) == null) {
            session.enableFilter(FILTER_NAME).setParameter(FILTER_PARAM, tenantId);
        }
    }
}
