package com.portfolio.agendamento.config;

import com.portfolio.agendamento.model.Agendamento;
import com.portfolio.agendamento.model.Profissional;
import com.portfolio.agendamento.model.Servico;
import com.portfolio.agendamento.model.StatusAgendamento;
import com.portfolio.agendamento.repository.AgendamentoRepository;
import com.portfolio.agendamento.repository.ProfissionalRepository;
import com.portfolio.agendamento.repository.ServicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final AgendamentoRepository agendamentoRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ServicoRepository servicoRepository;

    public DemoDataSeeder(AgendamentoRepository agendamentoRepository,
                           ProfissionalRepository profissionalRepository,
                           ServicoRepository servicoRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.profissionalRepository = profissionalRepository;
        this.servicoRepository = servicoRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (agendamentoRepository.count() > 0) {
            log.info("DemoDataSeeder: agendamentos ja existem, seed de exemplo ignorado.");
            return;
        }

        Map<Long, List<Profissional>> profissionaisPorTenant = profissionalRepository.findAll().stream()
                .sorted(Comparator.comparing(Profissional::getId))
                .collect(Collectors.groupingBy(Profissional::getTenantId));

        Map<Long, List<Servico>> servicosPorTenant = servicoRepository.findAll().stream()
                .sorted(Comparator.comparing(Servico::getId))
                .collect(Collectors.groupingBy(Servico::getTenantId));

        int totalCriados = 0;
        for (Long tenantId : profissionaisPorTenant.keySet()) {
            List<Profissional> profissionais = profissionaisPorTenant.get(tenantId);
            List<Servico> servicos = servicosPorTenant.get(tenantId);
            if (profissionais == null || profissionais.isEmpty() || servicos == null || servicos.isEmpty()) {
                continue;
            }
            totalCriados += seedAgendamentosDoTenant(tenantId, profissionais, servicos);
        }

        log.info("DemoDataSeeder: {} agendamentos de exemplo criados.", totalCriados);
    }

    private int seedAgendamentosDoTenant(Long tenantId, List<Profissional> profissionais, List<Servico> servicos) {
        LocalDate hoje = LocalDate.now();
        Profissional prof1 = profissionais.get(0);
        Profissional prof2 = profissionais.size() > 1 ? profissionais.get(1) : profissionais.get(0);
        Servico serv1 = servicos.get(0);
        Servico serv2 = servicos.size() > 1 ? servicos.get(1) : servicos.get(0);

        List<Agendamento> exemplos = List.of(
                novoAgendamento(tenantId, "Ana Beatriz Costa", "(11) 91234-5601",
                        hoje.atTime(LocalTime.of(9, 0)), prof1, serv1, StatusAgendamento.CONFIRMADO, "Cliente preferencial"),
                novoAgendamento(tenantId, "Carlos Eduardo Reis", "(11) 91234-5602",
                        hoje.atTime(LocalTime.of(11, 0)), prof2, serv2, StatusAgendamento.PENDENTE, null),
                novoAgendamento(tenantId, "Marina Souza Lima", "(11) 91234-5603",
                        hoje.plusDays(1).atTime(LocalTime.of(14, 30)), prof1, serv2, StatusAgendamento.PENDENTE, null),
                novoAgendamento(tenantId, "Paulo Henrique Dias", "(11) 91234-5604",
                        hoje.plusDays(2).atTime(LocalTime.of(10, 0)), prof2, serv1, StatusAgendamento.CONFIRMADO, null),
                novoAgendamento(tenantId, "Renata Almeida", "(11) 91234-5605",
                        hoje.plusDays(3).atTime(LocalTime.of(16, 0)), prof1, serv1, StatusAgendamento.CANCELADO, "Cliente remarcou"),
                novoAgendamento(tenantId, "Felipe Nascimento", "(11) 91234-5606",
                        hoje.minusDays(1).atTime(LocalTime.of(15, 0)), prof2, serv2, StatusAgendamento.CONFIRMADO, "Atendimento ja concluido")
        );

        agendamentoRepository.saveAll(exemplos);
        return exemplos.size();
    }

    private Agendamento novoAgendamento(Long tenantId, String clienteNome, String clienteTelefone,
                                         LocalDateTime dataHora, Profissional profissional, Servico servico,
                                         StatusAgendamento status, String observacoes) {
        Agendamento a = new Agendamento();
        a.setTenantId(tenantId);
        a.setClienteNome(clienteNome);
        a.setClienteTelefone(clienteTelefone);
        a.setDataHora(dataHora);
        a.setProfissionalId(profissional.getId());
        a.setServicoId(servico.getId());
        a.setDuracaoMinutosSnapshot(servico.getDuracaoMinutos());
        a.setStatus(status);
        a.setObservacoes(observacoes);
        return a;
    }
}
