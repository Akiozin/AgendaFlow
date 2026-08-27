package com.portfolio.agendamento.tenant;

import com.portfolio.agendamento.exception.TenantHeaderException;
import com.portfolio.agendamento.repository.TenantRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.http.HttpMethod;

/**
 * Interceptor responsavel por resolver o tenant ativo de CADA requisicao.
 *
 * Regras aplicadas a toda rota protegida (ver WebConfig para as exclusoes,
 * como GET /api/tenants, que lista as empresas disponiveis e por isso nao
 * pode depender de um tenant ja selecionado):
 *
 *  1. O header "X-Tenant-ID" e obrigatorio e deve ser um numero inteiro.
 *  2. O tenant_id informado precisa existir na tabela "tenants".
 *  3. Se as regras acima forem violadas, a requisicao e interrompida aqui
 *     mesmo com HTTP 400, antes de chegar ao controller/service.
 *  4. Em caso de sucesso, o tenant_id fica disponivel via TenantContext
 *     durante toda a requisicao e e limpo ao final (afterCompletion), pois
 *     o Tomcat reutiliza threads entre requisicoes.
 */
@Component
public class TenantInterceptor implements HandlerInterceptor {

    public static final String TENANT_HEADER = "X-Tenant-ID";

    private final TenantRepository tenantRepository;

    public TenantInterceptor(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                              @NonNull HttpServletResponse response,
                              @NonNull Object handler) {   
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
        return true;
    }                         
        String header = request.getHeader(TENANT_HEADER);

        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        if (header == null || header.isBlank()) {
            throw new TenantHeaderException(
                    "Header obrigatorio ausente: " + TENANT_HEADER +
                    ". Selecione uma empresa no seletor do topo da tela.");
        }

        long tenantId;
        try {
            tenantId = Long.parseLong(header.trim());
        } catch (NumberFormatException e) {
            throw new TenantHeaderException(
                    "Header " + TENANT_HEADER + " deve ser um numero inteiro valido. Valor recebido: '" + header + "'.");
        }

        if (!tenantRepository.existsById(tenantId)) {
            throw new TenantHeaderException(
                    "Nenhuma empresa encontrada para o tenant_id=" + tenantId + " informado no header " + TENANT_HEADER + ".");
        }

        TenantContext.setTenantId(tenantId);
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request,
                                 @NonNull HttpServletResponse response,
                                 @NonNull Object handler,
                                 Exception ex) {
        // Sempre limpa a ThreadLocal, mesmo em caso de excecao, para evitar
        // que uma thread reciclada pelo pool do Tomcat "vaze" o tenant de
        // uma requisicao anterior para a proxima.
        TenantContext.clear();
    }
}
