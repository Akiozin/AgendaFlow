package com.portfolio.agendamento.dto;

import com.portfolio.agendamento.model.Agendamento;
import com.portfolio.agendamento.model.StatusAgendamento;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class AgendamentoDtos {

    private AgendamentoDtos() {
    }

    public record CreateRequest(
            @NotBlank(message = "clienteNome e obrigatorio") @Size(max = 150) String clienteNome,
            @NotBlank(message = "clienteTelefone e obrigatorio")
            @Pattern(regexp = "^[0-9()+\\-\\s]{8,32}$", message = "clienteTelefone em formato invalido")
            String clienteTelefone,
            @NotNull(message = "dataHora e obrigatoria")
            @Future(message = "dataHora deve estar no futuro")
            LocalDateTime dataHora,
            @NotNull(message = "profissionalId e obrigatorio") Long profissionalId,
            @NotNull(message = "servicoId e obrigatorio") Long servicoId,
            @Size(max = 500) String observacoes
    ) {
    }

    public record UpdateStatusRequest(
            @NotNull(message = "status e obrigatorio") StatusAgendamento status
    ) {
    }

    public record Response(
            Long id,
            String clienteNome,
            String clienteTelefone,
            LocalDateTime dataHora,
            LocalDateTime dataHoraFim,
            StatusAgendamento status,
            Long profissionalId,
            String profissionalNome,
            Long servicoId,
            String servicoNome,
            Integer duracaoMinutos,
            String observacoes
    ) {
        public static Response from(Agendamento a, String profissionalNome, String servicoNome) {
            return new Response(
                    a.getId(),
                    a.getClienteNome(),
                    a.getClienteTelefone(),
                    a.getDataHora(),
                    a.getDataHora().plusMinutes(a.getDuracaoMinutosSnapshot()),
                    a.getStatus(),
                    a.getProfissionalId(),
                    profissionalNome,
                    a.getServicoId(),
                    servicoNome,
                    a.getDuracaoMinutosSnapshot(),
                    a.getObservacoes()
            );
        }
    }
}
