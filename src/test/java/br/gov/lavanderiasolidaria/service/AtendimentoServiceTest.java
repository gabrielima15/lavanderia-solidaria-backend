package br.gov.lavanderiasolidaria.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.AtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AtendimentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.Atendimento;
import br.gov.lavanderiasolidaria.model.Beneficiario;
import br.gov.lavanderiasolidaria.model.RegraAtendimento;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;
import br.gov.lavanderiasolidaria.repository.AgendamentoRepository;
import br.gov.lavanderiasolidaria.repository.AtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.BeneficiarioRepository;
import br.gov.lavanderiasolidaria.repository.RegraAtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AtendimentoServiceTest {

    @Mock AtendimentoRepository atendimentoRepository;
    @Mock AgendamentoRepository agendamentoRepository;
    @Mock BeneficiarioRepository beneficiarioRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock RegraAtendimentoRepository regraRepository;
    @InjectMocks AtendimentoService service;

    private Beneficiario beneficiario;
    private Usuario operador;

    @BeforeEach
    void configurar() {
        beneficiario = Beneficiario.builder().id(1).nome("Maria Silva").ativo(true).build();
        operador = Usuario.builder().id(2).nome("João Voluntário").email("joao@lavanderia.org").ativo(true).build();

        lenient().when(beneficiarioRepository.findById(1)).thenReturn(Optional.of(beneficiario));
        lenient().when(usuarioRepository.findById(2)).thenReturn(Optional.of(operador));
        lenient().when(usuarioRepository.findByEmail("joao@lavanderia.org")).thenReturn(Optional.of(operador));
        lenient().when(regraRepository.findAll()).thenReturn(List.of(RegraAtendimento.builder()
                .pesoMaximoKg(10.0)
                .quantidadeMaximaRoupas(20)
                .vagasSimultaneasPorHorario(4)
                .intervaloMinimoDias(7)
                .limiteAtendimentosPorPessoa(4)
                .build()));
        lenient().when(atendimentoRepository.countByDataEntregaIsNull()).thenReturn(1L);
        lenient().when(atendimentoRepository.findFirstByBeneficiarioIdOrderByDataEntradaDesc(1))
                .thenReturn(Optional.empty());
        lenient().when(atendimentoRepository.countByBeneficiarioIdAndDataEntradaAfter(eq(1), any(LocalDateTime.class)))
                .thenReturn(0L);
        lenient().when(atendimentoRepository.save(any(Atendimento.class)))
                .thenAnswer(invocation -> {
                    Atendimento a = invocation.getArgument(0);
                    if (a.getId() == null) a.setId(10);
                    return a;
                });
    }

    @Test
    void registraEntradaDentroDosLimites() {
        AtendimentoEntradaDTO entrada = new AtendimentoEntradaDTO(1, 2, null, 5.0, 10, null);

        AtendimentoSaidaDTO resultado = service.registrarEntrada(entrada);

        assertEquals(StatusLavagem.AGUARDANDO, resultado.statusLavagem());
        assertEquals(2, resultado.usuarioRegistroId());
    }

    @Test
    void rejeitaEntradaAcimaDoLimiteDePeso() {
        AtendimentoEntradaDTO entrada = new AtendimentoEntradaDTO(1, 2, null, 11.0, 5, null);

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.registrarEntrada(entrada)
        );
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void permiteSomenteProximaEtapaDoFluxo() {
        Atendimento atendimento = Atendimento.builder()
                .id(7)
                .beneficiario(beneficiario)
                .usuarioRegistro(operador)
                .statusLavagem(StatusLavagem.AGUARDANDO)
                .build();
        when(atendimentoRepository.findById(7)).thenReturn(Optional.of(atendimento));

        AtendimentoSaidaDTO atualizado = service.atualizarStatus(7, StatusLavagem.EM_LAVAGEM, "joao@lavanderia.org");
        assertEquals(StatusLavagem.EM_LAVAGEM, atualizado.statusLavagem());

        assertThrows(
                ResponseStatusException.class,
                () -> service.atualizarStatus(7, StatusLavagem.PRONTO_PARA_RETIRADA, "joao@lavanderia.org")
        );
    }

    @Test
    void bloqueiaEntregaAntesDeEstarPronto() {
        Atendimento atendimento = Atendimento.builder()
                .id(7)
                .beneficiario(beneficiario)
                .usuarioRegistro(operador)
                .statusLavagem(StatusLavagem.EM_SECAGEM)
                .build();
        when(atendimentoRepository.findById(7)).thenReturn(Optional.of(atendimento));

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.registrarEntrega(7, 2, "joao@lavanderia.org")
        );
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }
}
