package com.portfolio.agendamento.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Envelope padronizado para respostas paginadas, usado pelo endpoint de
 * listagem de agendamentos (suporta paginacao + filtros, como pedido no
 * briefing).
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
