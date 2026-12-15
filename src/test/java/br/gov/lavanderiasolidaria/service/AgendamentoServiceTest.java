package br.gov.lavanderiasolidaria.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.AgendamentoEntradaDTO;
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

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AgendamentoServiceTest {

    @Mock AgendamentoRepository agendamentoRepository;
    @Mock AtendimentoRepository atendimentoRepository;
    @Mock BeneficiarioRepository beneficiarioRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock RegraAtendimentoRepository regraRepository;
    @InjectMocks AgendamentoService service;

    private LocalDateTime inicio;
    private Beneficiario beneficiario;

    @BeforeEach
    void configurar() {
        inicio = LocalDateTime.now().plusDays(10).withSecond(0).withNano(0);
        beneficiario = Beneficiario.builder().id(1).ativo(true).build();
        when(beneficiarioRepository.findById(1)).thenReturn(Optional.of(beneficiario));
        when(usuarioRepository.findById(2)).thenReturn(Optional.of(Usuario.builder().id(2).build()));
        when(regraRepository.findAll()).thenReturn(List.of(RegraAtendimento.builder()
            .intervaloMinimoDias(30).vagasSimultaneasPorHorario(2).build()));
        when(atendimentoRepository.findTopByBeneficiarioIdOrderByDataEntradaDesc(1))
            .thenReturn(Optional.empty());
        when(agendamentoRepository.save(any(Agendamento.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void criaAgendamentoQuandoHaVaga() {
        when(agendamentoRepository.existeDisponibilidadeNoIntervalo(inicio, inicio.plusHours(1), 2))
            .thenReturn(true);

        Agendamento salvo = service.criar(dados());

        assertEquals(StatusAgendamento.AGENDADO, salvo.getStatus());
        assertEquals(inicio, salvo.getDataHoraInicio());
    }

    @Test
    void enviaParaFilaQuandoHorarioEstaLotado() {
        when(agendamentoRepository.existeDisponibilidadeNoIntervalo(inicio, inicio.plusHours(1), 2))
            .thenReturn(false);

        Agendamento salvo = service.criar(dados());

        assertEquals(StatusAgendamento.FILA_DE_ESPERA, salvo.getStatus());
        assertEquals(null, salvo.getDataHoraInicio());
        assertEquals(null, salvo.getDataHoraFim());
    }

    @Test
    void rejeitaBeneficiarioQueNaoCumpriuIntervaloMinimo() {
        when(atendimentoRepository.findTopByBeneficiarioIdOrderByDataEntradaDesc(1))
            .thenReturn(Optional.of(Atendimento.builder()
                .dataEntrada(inicio.minusDays(15)).build()));

        ResponseStatusException erro = assertThrows(
            ResponseStatusException.class, () -> service.criar(dados())
        );

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
    }

    @Test
    void rejeitaAgendamentoComPeriodoInvalido() {
        AgendamentoEntradaDTO invalido = new AgendamentoEntradaDTO(
            inicio, inicio, null, 1, 2
        );
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.criar(invalido));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void rejeitaBeneficiarioInativo() {
        when(beneficiarioRepository.findById(1))
            .thenReturn(Optional.of(Beneficiario.builder().id(1).ativo(false).build()));
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.criar(dados()));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void retornaNaoEncontradoQuandoBeneficiarioNaoExiste() {
        when(beneficiarioRepository.findById(1)).thenReturn(Optional.empty());
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.criar(dados()));
        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
    }

    @Test
    void rejeitaQuandoRegrasNaoEstaoConfiguradas() {
        when(regraRepository.findAll()).thenReturn(List.of());
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.criar(dados()));
        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
    }

    private AgendamentoEntradaDTO dados() {
        return new AgendamentoEntradaDTO(inicio, inicio.plusHours(1), null, 1, 2);
    }
}
