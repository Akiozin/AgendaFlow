package com.portfolio.agendamento.controller;

import com.portfolio.agendamento.dto.AgendamentoDtos;
import com.portfolio.agendamento.dto.PageResponse;
import com.portfolio.agendamento.model.StatusAgendamento;
import com.portfolio.agendamento.service.AgendamentoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    public AgendamentoController(AgendamentoService agendamentoService) {
        this.agendamentoService = agendamentoService;
    }

    /**
     * Lista agendamentos do tenant ativo dentro de um periodo (dia, semana
     * ou mes, a criterio do front-end), com paginacao e filtros opcionais
     * de status e profissional.
     *
     * Exemplos:
     *   GET /api/agendamentos?dataInicio=2026-08-01T00:00:00&dataFim=2026-09-01T00:00:00
     *   GET /api/agendamentos?dataInicio=2026-08-24T00:00:00&dataFim=2026-08-31T00:00:00&status=CONFIRMADO
     *
     * Se as datas nao forem informadas, assume-se o mes corrente por
     * padrao, para que o dashboard sempre tenha um resultado sensato.
     */
    @GetMapping
    public ResponseEntity<PageResponse<AgendamentoDtos.Response>> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestParam(required = false) StatusAgendamento status,
            @RequestParam(required = false) Long profissionalId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        LocalDateTime inicio = dataInicio != null ? dataInicio : LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime fim = dataFim != null ? dataFim : inicio.plusMonths(1);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "dataHora"));
        return ResponseEntity.ok(agendamentoService.listar(inicio, fim, status, profissionalId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgendamentoDtos.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(agendamentoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<AgendamentoDtos.Response> criar(@Valid @RequestBody AgendamentoDtos.CreateRequest request) {
        AgendamentoDtos.Response criado = agendamentoService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AgendamentoDtos.Response> atualizarStatus(@PathVariable Long id,
                                                                     @Valid @RequestBody AgendamentoDtos.UpdateStatusRequest request) {
        return ResponseEntity.ok(agendamentoService.atualizarStatus(id, request.status()));
    }
}
