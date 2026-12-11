package br.gov.lavanderiasolidaria.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.gov.lavanderiasolidaria.model.Agendamento;
import br.gov.lavanderiasolidaria.model.Beneficiario;
import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;

@DataJpaTest
class AgendamentoRepositoryTest {

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private BeneficiarioRepository beneficiarioRepository;

    private Beneficiario beneficiario;
    private final LocalDateTime inicio = LocalDateTime.of(2026, 12, 1, 9, 0);
    private final LocalDateTime fim = LocalDateTime.of(2026, 12, 1, 10, 0);

    @BeforeEach
    void configurar() {
        agendamentoRepository.deleteAll();
        beneficiarioRepository.deleteAll();
        beneficiario = beneficiarioRepository.save(Beneficiario.builder()
            .nome("Beneficiário de teste")
            .documentoIdentificacao("123456789")
            .ativo(true)
            .build());
    }

    @Test
    void deveContarReservasAtivasQueSeSobrepoemAoIntervalo() {
        salvarAgendamento(inicio.plusMinutes(30), fim.plusMinutes(30), StatusAgendamento.AGENDADO);
        salvarAgendamento(inicio.minusHours(1), inicio.plusMinutes(15), StatusAgendamento.AGENDADO);
        salvarAgendamento(inicio, fim, StatusAgendamento.CANCELADO);

        long quantidade = agendamentoRepository.contarReservasAtivasNoIntervalo(
            inicio, fim);

        assertThat(quantidade).isEqualTo(2);
    }

    @Test
    void deveIndicarDisponibilidadeQuandoQuantidadeForMenorQueOLimite() {
        salvarAgendamento(inicio, fim, StatusAgendamento.AGENDADO);

        boolean disponivel = agendamentoRepository.existeDisponibilidadeNoIntervalo(
            inicio, fim, 2);

        assertThat(disponivel).isTrue();
    }

    @Test
    void naoDeveIndicarDisponibilidadeQuandoLimiteDeVagasForAtingido() {
        salvarAgendamento(inicio, fim, StatusAgendamento.AGENDADO);
        salvarAgendamento(inicio.plusMinutes(10), fim.plusMinutes(10), StatusAgendamento.AGENDADO);

        boolean disponivel = agendamentoRepository.existeDisponibilidadeNoIntervalo(
            inicio, fim, 2);

        assertThat(disponivel).isFalse();
    }

    private void salvarAgendamento(LocalDateTime inicio, LocalDateTime fim, StatusAgendamento status) {
        agendamentoRepository.save(Agendamento.builder()
            .dataHoraInicio(inicio)
            .dataHoraFim(fim)
            .status(status)
            .beneficiario(beneficiario)
            .build());
    }
}
