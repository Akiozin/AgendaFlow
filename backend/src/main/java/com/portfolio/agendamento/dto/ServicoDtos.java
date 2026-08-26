package com.portfolio.agendamento.dto;

import com.portfolio.agendamento.model.Servico;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ServicoDtos {

    private ServicoDtos() {
    }

    public record Request(
            @NotBlank(message = "nome e obrigatorio") @Size(max = 150) String nome,
            @NotNull(message = "preco e obrigatorio") @DecimalMin(value = "0.0", inclusive = true, message = "preco nao pode ser negativo") BigDecimal preco,
            @NotNull(message = "duracaoMinutos e obrigatoria") @Min(value = 5, message = "duracaoMinutos deve ser de pelo menos 5 minutos") Integer duracaoMinutos
    ) {
    }

    public record Response(Long id, String nome, BigDecimal preco, Integer duracaoMinutos, boolean ativo) {

        public static Response from(Servico s) {
            return new Response(s.getId(), s.getNome(), s.getPreco(), s.getDuracaoMinutos(), s.isAtivo());
        }
    }
}
