package br.gov.lavanderiasolidaria.service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.AgendamentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AgendamentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.Agendamento;
import br.gov.lavanderiasolidaria.model.Atendimento;
import br.gov.lavanderiasolidaria.model.Beneficiario;
import br.gov.lavanderiasolidaria.model.RegraAtendimento;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;
import br.gov.lavanderiasolidaria.repository.AgendamentoRepository;
import br.gov.lavanderiasolidaria.repository.AtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.BeneficiarioRepository;
import br.gov.lavanderiasolidaria.repository.RegraAtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final BeneficiarioRepository beneficiarioRepository;
    private final RegraAtendimentoRepository regraRepository;
    private final UsuarioRepository usuarioRepository;

    public AgendamentoService(
            AgendamentoRepository agendamentoRepository,
            AtendimentoRepository atendimentoRepository,
            BeneficiarioRepository beneficiarioRepository,
            RegraAtendimentoRepository regraRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.agendamentoRepository = agendamentoRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.beneficiarioRepository = beneficiarioRepository;
        this.regraRepository = regraRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public AgendamentoSaidaDTO agendar(AgendamentoEntradaDTO dados) {
        Beneficiario beneficiario = validarPreCondicoesBasicas(dados);
        Usuario operador = buscarOperador(dados.usuarioId());
        RegraAtendimento regra = obterRegra();

        long vagasOcupadas = contarVagasOcupadas(dados.dataHoraInicio(), dados.dataHoraFim());
        if (vagasOcupadas >= regra.getVagasSimultaneasPorHorario()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Capacidade máxima de máquinas atingida neste horário. Ofereça outro horário ou registre na fila de espera."
            );
        }

        Agendamento agendamento = criarEntidade(dados, beneficiario, operador, StatusAgendamento.AGENDADO);
        return toDTO(agendamentoRepository.save(agendamento));
    }

    @Transactional
    public AgendamentoSaidaDTO registrarFilaEspera(AgendamentoEntradaDTO dados) {
        Beneficiario beneficiario = validarPreCondicoesBasicas(dados);
        Usuario operador = buscarOperador(dados.usuarioId());
        RegraAtendimento regra = obterRegra();

        long vagasOcupadas = contarVagasOcupadas(dados.dataHoraInicio(), dados.dataHoraFim());
        if (vagasOcupadas < regra.getVagasSimultaneasPorHorario()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ainda há vagas disponíveis neste horário. Realize o agendamento normal em vez da fila de espera."
            );
        }

        Agendamento fila = criarEntidade(dados, beneficiario, operador, StatusAgendamento.FILA_DE_ESPERA);
        return toDTO(agendamentoRepository.save(fila));
    }

    @Transactional
    public AgendamentoSaidaDTO promoverFilaParaAgendado(Integer id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro na fila de espera não encontrado."));

        if (agendamento.getStatusAgendamento() != StatusAgendamento.FILA_DE_ESPERA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Apenas solicitações com status FILA_DE_ESPERA podem ser promovidas."
            );
        }

        RegraAtendimento regra = obterRegra();
        long vagasOcupadas = contarVagasOcupadas(agendamento.getDataHoraInicio(), agendamento.getDataHoraFim());

        if (vagasOcupadas >= regra.getVagasSimultaneasPorHorario()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não há vaga disponível neste horário para promover o beneficiário. Aguarde um cancelamento."
            );
        }

        agendamento.setStatusAgendamento(StatusAgendamento.AGENDADO);
        return toDTO(agendamentoRepository.save(agendamento));
    }

    @Transactional
    public AgendamentoSaidaDTO cancelar(Integer id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));

        if (agendamento.getStatusAgendamento() == StatusAgendamento.CANCELADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este agendamento já está cancelado.");
        }

        agendamento.setStatusAgendamento(StatusAgendamento.CANCELADO);
        return toDTO(agendamentoRepository.save(agendamento));
    }

    public List<AgendamentoSaidaDTO> listarTodos() {
        return agendamentoRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    public List<AgendamentoSaidaDTO> listarFilaEspera() {
        return agendamentoRepository.findByStatusAgendamentoOrderByCriadoEmAsc(StatusAgendamento.FILA_DE_ESPERA)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    private Beneficiario validarPreCondicoesBasicas(AgendamentoEntradaDTO dados) {
        if (!dados.dataHoraFim().isAfter(dados.dataHoraInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A hora final deve ser posterior à inicial.");
        }

        Beneficiario beneficiario = beneficiarioRepository.findById(dados.beneficiarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Beneficiário não encontrado."));

        if (!Boolean.TRUE.equals(beneficiario.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Beneficiário inativo não pode realizar solicitações.");
        }

        RegraAtendimento regra = obterRegra();

        LocalDateTime inicioDoDia = dados.dataHoraInicio().toLocalDate().atStartOfDay();
        LocalDateTime fimDoDia = dados.dataHoraInicio().toLocalDate().atTime(LocalTime.MAX);

        boolean jaPossuiRegistroNoDia = agendamentoRepository
                .existsByBeneficiarioIdAndStatusAgendamentoInAndDataHoraInicioBetween(
                        beneficiario.getId(),
                        List.of(StatusAgendamento.AGENDADO, StatusAgendamento.FILA_DE_ESPERA),
                        inicioDoDia,
                        fimDoDia
                );

        if (jaPossuiRegistroNoDia) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este beneficiário já possui um agendamento ou solicitação em fila de espera para esta data."
            );
        }

        LocalDateTime ultimaData = obterUltimaDataUtilizacao(beneficiario.getId());
        if (ultimaData != null) {
            long diasDiferenca = ChronoUnit.DAYS.between(ultimaData.toLocalDate(), dados.dataHoraInicio().toLocalDate());
            if (diasDiferenca < regra.getIntervaloMinimoDias()) {
                LocalDateTime dataMinimaRetorno = ultimaData.plusDays(regra.getIntervaloMinimoDias());
                String dataFormatada = dataMinimaRetorno.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Intervalo mínimo de " + regra.getIntervaloMinimoDias()
                                + " dias não atingido. O beneficiário poderá retornar a partir de " + dataFormatada + "."
                );
            }
        }

        return beneficiario;
    }

    private long contarVagasOcupadas(LocalDateTime inicio, LocalDateTime fim) {
        return agendamentoRepository.countByStatusAgendamentoAndDataHoraInicioLessThanAndDataHoraFimGreaterThan(
                StatusAgendamento.AGENDADO,
                fim,
                inicio
        );
    }

    private Usuario buscarOperador(Integer usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário responsável não encontrado."));
    }

    private RegraAtendimento obterRegra() {
        return regraRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Regras de atendimento não configuradas."));
    }

    private Agendamento criarEntidade(
            AgendamentoEntradaDTO dados,
            Beneficiario beneficiario,
            Usuario operador,
            StatusAgendamento status
    ) {
        Agendamento agendamento = new Agendamento();
        agendamento.setBeneficiario(beneficiario);
        agendamento.setUsuarioRegistro(operador);
        agendamento.setDataHoraInicio(dados.dataHoraInicio());
        agendamento.setDataHoraFim(dados.dataHoraFim());
        agendamento.setStatusAgendamento(status);
        return agendamento;
    }

    private LocalDateTime obterUltimaDataUtilizacao(Integer beneficiarioId) {
        LocalDateTime ultimoAtendimento = atendimentoRepository
                .findFirstByBeneficiarioIdOrderByDataEntradaDesc(beneficiarioId)
                .map(Atendimento::getDataEntrada)
                .orElse(null);

        LocalDateTime ultimoAgendamento = agendamentoRepository
                .findFirstByBeneficiarioIdAndStatusAgendamentoNotInOrderByDataHoraInicioDesc(
                        beneficiarioId,
                        List.of(StatusAgendamento.CANCELADO, StatusAgendamento.FILA_DE_ESPERA)
                )
                .map(Agendamento::getDataHoraInicio)
                .orElse(null);

        if (ultimoAtendimento == null) return ultimoAgendamento;
        if (ultimoAgendamento == null) return ultimoAtendimento;
        return ultimoAtendimento.isAfter(ultimoAgendamento) ? ultimoAtendimento : ultimoAgendamento;
    }

    private AgendamentoSaidaDTO toDTO(Agendamento a) {
        return new AgendamentoSaidaDTO(
                a.getId(),
                a.getDataHoraInicio(),
                a.getDataHoraFim(),
                a.getStatusAgendamento(),
                a.getCriadoEm(),
                a.getBeneficiario().getId(),
                a.getUsuarioRegistro().getId()
        );
    }
}
