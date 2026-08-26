package com.portfolio.agendamento.controller;

import com.portfolio.agendamento.dto.ProfissionalDtos;
import com.portfolio.agendamento.service.ProfissionalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Todas as rotas aqui exigem o header X-Tenant-ID (aplicado globalmente em
 * WebConfig) e operam exclusivamente sobre os dados do tenant ativo.
 */
@RestController
@RequestMapping("/api/profissionais")
public class ProfissionalController {

    private final ProfissionalService profissionalService;

    public ProfissionalController(ProfissionalService profissionalService) {
        this.profissionalService = profissionalService;
    }

    @GetMapping
    public ResponseEntity<List<ProfissionalDtos.Response>> listar() {
        return ResponseEntity.ok(profissionalService.listarAtivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfissionalDtos.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(profissionalService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ProfissionalDtos.Response> criar(@Valid @RequestBody ProfissionalDtos.Request request) {
        ProfissionalDtos.Response criado = profissionalService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfissionalDtos.Response> atualizar(@PathVariable Long id,
                                                                @Valid @RequestBody ProfissionalDtos.Request request) {
        return ResponseEntity.ok(profissionalService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        profissionalService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
