package br.gov.lavanderiasolidaria.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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

import br.gov.lavanderiasolidaria.dto.entrada.AtendimentoEntradaDTO;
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
@MockitoSettings(strictness = Strictness.LENIENT)
class AtendimentoServiceTest {

    @Mock AtendimentoRepository atendimentoRepository;
    @Mock AgendamentoRepository agendamentoRepository;
    @Mock BeneficiarioRepository beneficiarioRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock RegraAtendimentoRepository regraRepository;
    @InjectMocks AtendimentoService service;

    @BeforeEach
    void configurar() {
        when(beneficiarioRepository.findById(1))
            .thenReturn(Optional.of(Beneficiario.builder().id(1).build()));
        when(usuarioRepository.findById(2))
            .thenReturn(Optional.of(Usuario.builder().id(2).build()));
        when(regraRepository.findAll()).thenReturn(List.of(RegraAtendimento.builder()
            .pesoMaximoKg(10.0).quantidadeMaximaRoupas(20).build()));
        when(atendimentoRepository.save(any(Atendimento.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void registraEntradaDentroDosLimites() {
        Atendimento atendimento = service.registrarEntrada(
            new AtendimentoEntradaDTO(10, 5.0, null, null, 1, null, 2)
        );

        assertEquals(StatusLavagem.AGUARDANDO, atendimento.getStatus());
        assertEquals(2, atendimento.getResponsavelEntrada().getId());
    }

    @Test
    void rejeitaEntradaAcimaDoLimiteDePeso() {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.registrarEntrada(new AtendimentoEntradaDTO(5, 11.0, null, null, 1, null, 2)));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void permiteSomenteProximaEtapaDoFluxo() {
        Atendimento atendimento = Atendimento.builder().id(7).status(StatusLavagem.AGUARDANDO).build();
        when(atendimentoRepository.findById(7)).thenReturn(Optional.of(atendimento));

        assertEquals(StatusLavagem.EM_LAVAGEM,
            service.atualizarStatus(7, StatusLavagem.EM_LAVAGEM).getStatus());
        assertThrows(ResponseStatusException.class,
            () -> service.atualizarStatus(7, StatusLavagem.PRONTO_PARA_RETIRADA));
    }

    @Test
    void bloqueiaEntregaAntesDeEstarPronto() {
        when(atendimentoRepository.findById(7))
            .thenReturn(Optional.of(Atendimento.builder().id(7).status(StatusLavagem.EM_SECAGEM).build()));

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.registrarEntrega(7, 2));
        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
    }

    @Test
    void rejeitaEntradaSemPesoEQuantidade() {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.registrarEntrada(new AtendimentoEntradaDTO(null, null, null, null, 1, null, 2)));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void rejeitaQuantidadeDeRoupasAcimaDoLimite() {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.registrarEntrada(new AtendimentoEntradaDTO(21, null, null, null, 1, null, 2)));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void rejeitaAtendimentoInexistente() {
        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
            () -> service.atualizarStatus(999, StatusLavagem.EM_LAVAGEM));
        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
    }

    @Test
    void permiteConcluirFluxoERegistrarEntrega() {
        Atendimento atendimento = Atendimento.builder().id(7).status(StatusLavagem.AGUARDANDO).build();
        when(atendimentoRepository.findById(7)).thenReturn(Optional.of(atendimento));
        when(usuarioRepository.findById(2)).thenReturn(Optional.of(Usuario.builder().id(2).build()));

        service.atualizarStatus(7, StatusLavagem.EM_LAVAGEM);
        service.atualizarStatus(7, StatusLavagem.EM_SECAGEM);
        service.atualizarStatus(7, StatusLavagem.PRONTO_PARA_RETIRADA);
        Atendimento entregue = service.registrarEntrega(7, 2);

        assertEquals(StatusLavagem.ENTREGUE, entregue.getStatus());
        assertEquals(2, entregue.getResponsavelEntrega().getId());
    }
}
