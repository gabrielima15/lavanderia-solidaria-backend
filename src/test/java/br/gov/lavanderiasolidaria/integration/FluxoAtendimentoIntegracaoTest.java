package br.gov.lavanderiasolidaria.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import br.gov.lavanderiasolidaria.dto.entrada.AgendamentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.entrada.AtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.model.Beneficiario;
import br.gov.lavanderiasolidaria.model.RegraAtendimento;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;
import br.gov.lavanderiasolidaria.model.enums.TipoUsuario;
import br.gov.lavanderiasolidaria.repository.AgendamentoRepository;
import br.gov.lavanderiasolidaria.repository.AtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.BeneficiarioRepository;
import br.gov.lavanderiasolidaria.repository.RegraAtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;
import br.gov.lavanderiasolidaria.service.AgendamentoService;
import br.gov.lavanderiasolidaria.service.AtendimentoService;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:lavanderia-integracao;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.docker.compose.enabled=false"
})
@Transactional
class FluxoAtendimentoIntegracaoTest {

    @Autowired private AgendamentoService agendamentoService;
    @Autowired private AtendimentoService atendimentoService;
    @Autowired private AgendamentoRepository agendamentoRepository;
    @Autowired private AtendimentoRepository atendimentoRepository;
    @Autowired private BeneficiarioRepository beneficiarioRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private RegraAtendimentoRepository regraRepository;

    private Beneficiario beneficiario;
    private Usuario usuario;

    @BeforeEach
    void prepararDados() {
        atendimentoRepository.deleteAll();
        agendamentoRepository.deleteAll();
        regraRepository.deleteAll();
        beneficiarioRepository.deleteAll();
        usuarioRepository.deleteAll();
        regraRepository.save(RegraAtendimento.builder()
            .pesoMaximoKg(10.0).quantidadeMaximaRoupas(20)
            .intervaloMinimoDias(30).limiteAtendimentosPorPessoa(1)
            .vagasSimultaneasPorHorario(2).build());
        beneficiario = beneficiarioRepository.save(Beneficiario.builder()
            .nome("Beneficiário de teste").documentoIdentificacao("12345678901").ativo(true).build());
        usuario = usuarioRepository.save(Usuario.builder()
            .nome("Responsável de teste").email("responsavel@teste.com")
            .senhaHash("hash").perfil(TipoUsuario.RESPONSAVEL).ativo(true).build());
    }

    @Test
    void integraAgendamentoEntradaFluxoDeLavagemEPesagemAteEntrega() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(40).withNano(0);
        var agendamento = agendamentoService.criar(new AgendamentoEntradaDTO(
            inicio, inicio.plusHours(1), null, beneficiario.getId(), usuario.getId()
        ));
        assertEquals("AGENDADO", agendamento.getStatus().name());

        var atendimento = atendimentoService.registrarEntrada(new AtendimentoEntradaDTO(
            8, 4.5, null, "Entrada registrada", beneficiario.getId(), agendamento.getId(), usuario.getId()
        ));
        assertEquals(StatusLavagem.AGUARDANDO, atendimento.getStatus());

        atendimentoService.atualizarStatus(atendimento.getId(), StatusLavagem.EM_LAVAGEM);
        atendimentoService.atualizarStatus(atendimento.getId(), StatusLavagem.EM_SECAGEM);
        atendimentoService.atualizarStatus(atendimento.getId(), StatusLavagem.PRONTO_PARA_RETIRADA);
        var entregue = atendimentoService.registrarEntrega(atendimento.getId(), usuario.getId());

        assertEquals(StatusLavagem.ENTREGUE, entregue.getStatus());
        assertEquals(usuario.getId(), entregue.getResponsavelEntrega().getId());
        org.junit.jupiter.api.Assertions.assertNotNull(entregue.getDataEntrega());
    }
}
