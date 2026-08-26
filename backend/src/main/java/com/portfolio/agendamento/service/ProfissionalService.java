package com.portfolio.agendamento.service;

import com.portfolio.agendamento.dto.ProfissionalDtos;
import com.portfolio.agendamento.exception.ResourceNotFoundException;
import com.portfolio.agendamento.model.Profissional;
import com.portfolio.agendamento.repository.ProfissionalRepository;
import com.portfolio.agendamento.tenant.TenantContext;
import com.portfolio.agendamento.tenant.TenantFilterEnabler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfissionalService {

    private final ProfissionalRepository profissionalRepository;
    private final TenantFilterEnabler tenantFilterEnabler;

    public ProfissionalService(ProfissionalRepository profissionalRepository, TenantFilterEnabler tenantFilterEnabler) {
        this.profissionalRepository = profissionalRepository;
        this.tenantFilterEnabler = tenantFilterEnabler;
    }

    @Transactional(readOnly = true)
    public List<ProfissionalDtos.Response> listarAtivos() {
        tenantFilterEnabler.apply();
        return profissionalRepository.findAllByAtivoTrueOrderByNomeAsc().stream()
                .map(ProfissionalDtos.Response::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Profissional buscarEntidadePorId(Long id) {
        tenantFilterEnabler.apply();
        return profissionalRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Profissional", id));
    }

    @Transactional(readOnly = true)
    public ProfissionalDtos.Response buscarPorId(Long id) {
        return ProfissionalDtos.Response.from(buscarEntidadePorId(id));
    }

    @Transactional
    public ProfissionalDtos.Response criar(ProfissionalDtos.Request request) {
        tenantFilterEnabler.apply();
        Profissional profissional = new Profissional();
        profissional.setTenantId(TenantContext.requireTenantId());
        profissional.setNome(request.nome());
        profissional.setEspecialidade(request.especialidade());
        profissional.setAtivo(true);
        return ProfissionalDtos.Response.from(profissionalRepository.save(profissional));
    }

    @Transactional
    public ProfissionalDtos.Response atualizar(Long id, ProfissionalDtos.Request request) {
        Profissional profissional = buscarEntidadePorId(id); // ja aplica o filtro e garante isolamento
        profissional.setNome(request.nome());
        profissional.setEspecialidade(request.especialidade());
        return ProfissionalDtos.Response.from(profissionalRepository.save(profissional));
    }

    @Transactional
    public void deletar(Long id) {
        Profissional profissional = buscarEntidadePorId(id);
        // Soft delete: preserva o historico de agendamentos ja vinculados a
        // este profissional em vez de apagar fisicamente o registro.
        profissional.setAtivo(false);
        profissionalRepository.save(profissional);
    }
}
