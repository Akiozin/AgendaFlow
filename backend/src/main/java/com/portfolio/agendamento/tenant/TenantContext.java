package com.portfolio.agendamento.tenant;

/**
 * Contexto de tenant da requisicao atual.
 *
 * Como o sistema nao possui autenticacao (modo demonstracao), o tenant ativo
 * e resolvido a cada requisicao HTTP a partir do header "X-Tenant-ID" pelo
 * {@link TenantInterceptor} e guardado aqui em uma ThreadLocal, para que
 * qualquer camada (service, repository, filtro do Hibernate) tenha acesso
 * a ele sem precisar repassar o parametro manualmente por toda a pilha de
 * chamadas.
 *
 * IMPORTANTE: {@link #clear()} e sempre chamado ao final da requisicao
 * (ver TenantInterceptor#afterCompletion) para evitar vazamento de contexto
 * entre requisicoes reaproveitando a mesma thread do pool do Tomcat.
 */
public final class TenantContext {

    private static final ThreadLocal<Long> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(Long tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static Long getTenantId() {
        return CURRENT_TENANT.get();
    }

    /**
     * Retorna o tenant_id atual ou lanca excecao caso nenhum tenant tenha
     * sido definido para a requisicao (o que so deveria acontecer se algum
     * endpoint publico chamar, por engano, um servico que exige tenant).
     */
    public static Long requireTenantId() {
        Long tenantId = CURRENT_TENANT.get();
        if (tenantId == null) {
            throw new IllegalStateException(
                    "Nenhum tenant definido no contexto atual. Verifique se o header X-Tenant-ID foi enviado.");
        }
        return tenantId;
    }

    public static boolean isSet() {
        return CURRENT_TENANT.get() != null;
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
