package com.portfolio.agendamento.exception;

/**
 * Lancada quando um agendamento e criado ou alterado para um horario que
 * conflita com outro agendamento (PENDENTE ou CONFIRMADO) do mesmo
 * profissional, dentro do mesmo tenant.
 *
 * Mapeada para HTTP 400 Bad Request, conforme especificado no briefing do
 * projeto ("400 Bad Request para horarios conflitantes").
 */
public class HorarioConflitanteException extends RuntimeException {

    public HorarioConflitanteException(String message) {
        super(message);
    }
}
