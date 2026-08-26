package com.portfolio.agendamento.exception;

/**
 * Lancada quando o header "X-Tenant-ID" nao foi enviado, esta em formato
 * invalido, ou aponta para um tenant inexistente. Sempre resulta em
 * HTTP 400 Bad Request (ver GlobalExceptionHandler).
 */
public class TenantHeaderException extends RuntimeException {

    public TenantHeaderException(String message) {
        super(message);
    }
}
