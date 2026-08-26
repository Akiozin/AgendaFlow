package com.portfolio.agendamento.dto;

import java.time.Instant;
import java.util.List;

/**
 * Formato padronizado de erro retornado por toda a API, conforme exigido no
 * briefing ("respostas JSON padronizadas").
 *
 * Exemplo:
 * {
 *   "timestamp": "2026-08-26T10:15:30Z",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Agendamento com id 42 nao encontrado(a) para o tenant atual.",
 *   "path": "/api/agendamentos/42",
 *   "details": []
 * }
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {
    public static ApiErrorResponse of(int status, String error, String message, String path) {
        return new ApiErrorResponse(Instant.now(), status, error, message, path, List.of());
    }

    public static ApiErrorResponse of(int status, String error, String message, String path, List<String> details) {
        return new ApiErrorResponse(Instant.now(), status, error, message, path, details);
    }
}
