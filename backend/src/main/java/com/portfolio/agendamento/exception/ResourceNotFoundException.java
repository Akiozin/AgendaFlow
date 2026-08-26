package com.portfolio.agendamento.exception;

/**
 * Lancada quando um recurso nao existe OU existe mas pertence a um tenant
 * diferente do informado no header X-Tenant-ID.
 *
 * Propositalmente NAO diferenciamos "nao existe" de "existe em outro
 * tenant": ambos os casos devem retornar 404 Not Found, nunca 403, para nao
 * revelar a um tenant a existencia de dados de outro tenant (vazamento de
 * informacao entre empresas).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String entidade, Long id) {
        return new ResourceNotFoundException(
                entidade + " com id " + id + " nao encontrado(a) para o tenant atual.");
    }
}
