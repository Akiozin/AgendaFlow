package com.portfolio.agendamento.dto;

import com.portfolio.agendamento.model.Profissional;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfissionalDtos {

    private ProfissionalDtos() {
    }

    public record Request(
            @NotBlank(message = "nome e obrigatorio") @Size(max = 150) String nome,
            @NotBlank(message = "especialidade e obrigatoria") @Size(max = 150) String especialidade
    ) {
    }

    public record Response(Long id, String nome, String especialidade, boolean ativo) {

        public static Response from(Profissional p) {
            return new Response(p.getId(), p.getNome(), p.getEspecialidade(), p.isAtivo());
        }
    }
}
