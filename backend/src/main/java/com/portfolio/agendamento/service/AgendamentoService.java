package com.portfolio.agendamento.service;

import com.portfolio.agendamento.dto.AgendamentoDtos;
import com.portfolio.agendamento.dto.PageResponse;
import com.portfolio.agendamento.exception.HorarioConflitanteException;
import com.portfolio.agendamento.exception.ResourceNotFoundException;
import com.portfolio.agendamento.model.Agendamento;
import com.portfolio.agendamento.model.Profissional;
import com.portfolio.agendamento.model.Servico;
import com.portfolio.agendamento.model.StatusAgendamento;
import com.portfolio.agendamento.repository.AgendamentoRepository;
import com.portfolio.agendamento.tenant.TenantContext;
import com.portfolio.agendamento.tenant.TenantFilterEnabler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AgendamentoService {

    /**
     * Janela maxima (para tras e para frente) usada para buscar possiveis
     * agendamentos conflitantes antes de refinar a comparacao exata em
     * Java. Nenhum servico do sistema deveria durar mais que isso; se
     * durar, ajuste esta constante.
     */
    private static final long JANELA_BUSCA_CONFLITO_HORAS = 24;

    private final AgendamentoRepository agendamentoRepository;
    private final ProfissionalService profissionalService;
    private final ServicoService servicoService;
    private final TenantFilterEnabler tenantFilterEnabler;

    public AgendamentoService(AgendamentoRepository agendamentoRepository,
                               ProfissionalService profissionalService,
                               ServicoService servicoService,
                               TenantFilterEnabler tenantFilterEnabler) {
        this.agendamentoRepository = agendamentoRepository;
        this.profissionalService = profissionalService;
        this.servicoService = servicoService;
        this.tenantFilterEnabler = tenantFilterEnabler;
    }

    @Transactional(readOnly = true)
    public PageResponse<AgendamentoDtos.Response> listar(LocalDateTime inicio,
                                                           LocalDateTime fim,
                                                           StatusAgendamento status,
                                                           Long profissionalId,
                                                           Pageable pageable) {
        tenantFilterEnabler.apply();
        Page<Agendamento> pagina = agendamentoRepository.buscarComFiltros(inicio, fim, status, profissionalId, pageable);
        Page<AgendamentoDtos.Response> paginaDto = pagina.map(this::toResponseComNomes);
        return PageResponse.from(paginaDto);
    }

    @Transactional(readOnly = true)
    public AgendamentoDtos.Response buscarPorId(Long id) {
        tenantFilterEnabler.apply();
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Agendamento", id));
        return toResponseComNomes(agendamento);
    }

    @Transactional
    public AgendamentoDtos.Response criar(AgendamentoDtos.CreateRequest request) {
        tenantFilterEnabler.apply();
        Long tenantId = TenantContext.requireTenantId();

        // Garante que profissional e servico existem E pertencem ao tenant
        // ativo (lanca ResourceNotFoundException/404 automaticamente, via
        // Hibernate @Filter, caso contrario).
        Profissional profissional = profissionalService.buscarEntidadePorId(request.profissionalId());
        Servico servico = servicoService.buscarEntidadePorId(request.servicoId());

        LocalDateTime novoInicio = request.dataHora();
        LocalDateTime novoFim = novoInicio.plusMinutes(servico.getDuracaoMinutos());

        validarSemConflito(tenantId, profissional.getId(), novoInicio, novoFim, null);

        Agendamento agendamento = new Agendamento();
        agendamento.setTenantId(tenantId);
        agendamento.setClienteNome(request.clienteNome());
        agendamento.setClienteTelefone(request.clienteTelefone());
        agendamento.setDataHora(novoInicio);
        agendamento.setProfissionalId(profissional.getId());
        agendamento.setServicoId(servico.getId());
        agendamento.setDuracaoMinutosSnapshot(servico.getDuracaoMinutos());
        agendamento.setObservacoes(request.observacoes());
        agendamento.setStatus(StatusAgendamento.PENDENTE);

        Agendamento salvo = agendamentoRepository.save(agendamento);
        return toResponseComNomes(salvo);
    }

    @Transactional
    public AgendamentoDtos.Response atualizarStatus(Long id, StatusAgendamento novoStatus) {
        tenantFilterEnabler.apply();
        Long tenantId = TenantContext.requireTenantId();

        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Agendamento", id));

        boolean estaReativando = agendamento.getStatus() == StatusAgendamento.CANCELADO
                && novoStatus != StatusAgendamento.CANCELADO;

        if (estaReativando) {
            LocalDateTime inicio = agendamento.getDataHora();
            LocalDateTime fim = inicio.plusMinutes(agendamento.getDuracaoMinutosSnapshot());
            validarSemConflito(tenantId, agendamento.getProfissionalId(), inicio, fim, agendamento.getId());
        }

        agendamento.setStatus(novoStatus);
        Agendamento salvo = agendamentoRepository.save(agendamento);
        return toResponseComNomes(salvo);
    }

    /**
     * Implementacao da regra de negocio critica: "o sistema nao pode
     * permitir que dois agendamentos sejam marcados para o mesmo
     * profissional no mesmo conflito de horario".
     *
     * Dois intervalos [inicioA, fimA) e [inicioB, fimB) se sobrepoem
     * quando: inicioA < fimB E inicioB < fimA.
     */
    private void validarSemConflito(Long tenantId, Long profissionalId,
                                     LocalDateTime novoInicio, LocalDateTime novoFim,
                                     Long excluirAgendamentoId) {
        LocalDateTime janelaInicio = novoInicio.minusHours(JANELA_BUSCA_CONFLITO_HORAS);
        LocalDateTime janelaFim = novoFim.plusHours(JANELA_BUSCA_CONFLITO_HORAS);

        List<Agendamento> candidatos = agendamentoRepository.findAtivosDoProfissionalNaJanela(
                tenantId, profissionalId, janelaInicio, janelaFim, StatusAgendamento.CANCELADO);

        boolean conflito = candidatos.stream()
                .filter(a -> excluirAgendamentoId == null || !a.getId().equals(excluirAgendamentoId))
                .anyMatch(a -> {
                    LocalDateTime existenteInicio = a.getDataHora();
                    LocalDateTime existenteFim = existenteInicio.plusMinutes(a.getDuracaoMinutosSnapshot());
                    return novoInicio.isBefore(existenteFim) && existenteInicio.isBefore(novoFim);
                });

        if (conflito) {
            throw new HorarioConflitanteException(
                    "Ja existe um agendamento para este profissional que conflita com o horario informado ("
                            + novoInicio + " - " + novoFim + "). Escolha outro horario ou profissional.");
        }
    }

    private AgendamentoDtos.Response toResponseComNomes(Agendamento agendamento) {
        String nomeProfissional;
        String nomeServico;
        try {
            nomeProfissional = profissionalService.buscarEntidadePorId(agendamento.getProfissionalId()).getNome();
        } catch (ResourceNotFoundException e) {
            nomeProfissional = "(profissional removido)";
        }
        try {
            nomeServico = servicoService.buscarEntidadePorId(agendamento.getServicoId()).getNome();
        } catch (ResourceNotFoundException e) {
            nomeServico = "(servico removido)";
        }
        return AgendamentoDtos.Response.from(agendamento, nomeProfissional, nomeServico);
    }
}
