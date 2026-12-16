package br.gov.lavanderiasolidaria.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.AgendamentoEntradaDTO;
import br.gov.lavanderiasolidaria.model.Agendamento;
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
    private final UsuarioRepository usuarioRepository;
    private final RegraAtendimentoRepository regraRepository;

    public AgendamentoService(
        AgendamentoRepository agendamentoRepository,
        AtendimentoRepository atendimentoRepository,
        BeneficiarioRepository beneficiarioRepository,
        UsuarioRepository usuarioRepository,
        RegraAtendimentoRepository regraRepository
    ) {
        this.agendamentoRepository = agendamentoRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.beneficiarioRepository = beneficiarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.regraRepository = regraRepository;
    }

    @Transactional
    public Agendamento criar(AgendamentoEntradaDTO dados) {
        validarPeriodo(dados.dataHoraInicio(), dados.dataHoraFim());

        Beneficiario beneficiario = beneficiarioRepository.findById(dados.beneficiarioId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Beneficiário não encontrado."));

        if (!Boolean.TRUE.equals(beneficiario.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Beneficiário inativo não pode agendar.");
        }

        Usuario usuario = dados.usuarioId() == null
            ? null
            : usuarioRepository.findById(dados.usuarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário responsável não encontrado."));

        RegraAtendimento regra = obterRegra();
        validarIntervaloMinimo(beneficiario.getId(), dados.dataHoraInicio(), regra);

        if (regra.getVagasSimultaneasPorHorario() == null || regra.getVagasSimultaneasPorHorario() <= 0
            || regra.getIntervaloMinimoDias() == null || regra.getIntervaloMinimoDias() < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "As regras de agendamento estão inválidas.");
        }

        boolean disponivel = agendamentoRepository.existeDisponibilidadeNoIntervalo(
            dados.dataHoraInicio(), dados.dataHoraFim(), regra.getVagasSimultaneasPorHorario()
        );

        StatusAgendamento status = disponivel
            ? StatusAgendamento.AGENDADO
            : StatusAgendamento.FILA_DE_ESPERA;

        Agendamento agendamento = Agendamento.builder()
            .dataHoraInicio(disponivel ? dados.dataHoraInicio() : null)
            .dataHoraFim(disponivel ? dados.dataHoraFim() : null)
            .status(status)
            .beneficiario(beneficiario)
            .usuarioRegistro(usuario)
            .build();

        return agendamentoRepository.save(agendamento);
    }

    private void validarPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || !fim.isAfter(inicio)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "O horário final deve ser posterior ao horário inicial."
            );
        }
        if (!inicio.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O agendamento deve ser futuro.");
        }
    }

    private void validarIntervaloMinimo(Integer beneficiarioId, LocalDateTime dataAgendamento, RegraAtendimento regra) {
        atendimentoRepository.findTopByBeneficiarioIdOrderByDataEntradaDesc(beneficiarioId)
            .ifPresent(ultimoAtendimento -> {
                long dias = ChronoUnit.DAYS.between(
                    ultimoAtendimento.getDataEntrada().toLocalDate(),
                    dataAgendamento.toLocalDate()
                );
                if (dias < regra.getIntervaloMinimoDias()) {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "O beneficiário ainda não cumpriu o intervalo mínimo de "
                            + regra.getIntervaloMinimoDias() + " dias desde o último atendimento."
                    );
                }
            });
    }

    private RegraAtendimento obterRegra() {
        return regraRepository.findAll().stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.CONFLICT, "As regras de atendimento ainda não foram configuradas."
            ));
    }
}
