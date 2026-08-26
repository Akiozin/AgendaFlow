package com.portfolio.agendamento.service;

import com.portfolio.agendamento.dto.ServicoDtos;
import com.portfolio.agendamento.exception.ResourceNotFoundException;
import com.portfolio.agendamento.model.Servico;
import com.portfolio.agendamento.repository.ServicoRepository;
import com.portfolio.agendamento.tenant.TenantContext;
import com.portfolio.agendamento.tenant.TenantFilterEnabler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;
    private final TenantFilterEnabler tenantFilterEnabler;

    public ServicoService(ServicoRepository servicoRepository, TenantFilterEnabler tenantFilterEnabler) {
        this.servicoRepository = servicoRepository;
        this.tenantFilterEnabler = tenantFilterEnabler;
    }

    @Transactional(readOnly = true)
    public List<ServicoDtos.Response> listarAtivos() {
        tenantFilterEnabler.apply();
        return servicoRepository.findAllByAtivoTrueOrderByNomeAsc().stream()
                .map(ServicoDtos.Response::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Servico buscarEntidadePorId(Long id) {
        tenantFilterEnabler.apply();
        return servicoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Servico", id));
    }

    @Transactional(readOnly = true)
    public ServicoDtos.Response buscarPorId(Long id) {
        return ServicoDtos.Response.from(buscarEntidadePorId(id));
    }

    @Transactional
    public ServicoDtos.Response criar(ServicoDtos.Request request) {
        tenantFilterEnabler.apply();
        Servico servico = new Servico();
        servico.setTenantId(TenantContext.requireTenantId());
        servico.setNome(request.nome());
        servico.setPreco(request.preco());
        servico.setDuracaoMinutos(request.duracaoMinutos());
        servico.setAtivo(true);
        return ServicoDtos.Response.from(servicoRepository.save(servico));
    }

    @Transactional
    public ServicoDtos.Response atualizar(Long id, ServicoDtos.Request request) {
        Servico servico = buscarEntidadePorId(id);
        servico.setNome(request.nome());
        servico.setPreco(request.preco());
        servico.setDuracaoMinutos(request.duracaoMinutos());
        return ServicoDtos.Response.from(servicoRepository.save(servico));
    }

    @Transactional
    public void deletar(Long id) {
        Servico servico = buscarEntidadePorId(id);
        // Soft delete: mantem integridade referencial com agendamentos ja
        // criados que apontam para este servico.
        servico.setAtivo(false);
        servicoRepository.save(servico);
    }
}
