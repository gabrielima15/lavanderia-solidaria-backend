package br.gov.lavanderiasolidaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.AtualizarStatusAtendimentoDTO;
import br.gov.lavanderiasolidaria.dto.entrada.AtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.entrada.EntradaRoupasEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AtendimentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.Agendamento;
import br.gov.lavanderiasolidaria.model.Atendimento;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;
import br.gov.lavanderiasolidaria.repository.AgendamentoRepository;
import br.gov.lavanderiasolidaria.repository.AtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;
import br.gov.lavanderiasolidaria.security.UsuarioAutenticadoHelper;
import br.gov.lavanderiasolidaria.service.AtendimentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping
@PreAuthorize("hasAnyRole('RESPONSAVEL', 'VOLUNTARIO')")
public class AtendimentoController {

    private final AtendimentoRepository atendimentoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AtendimentoService atendimentoService;

    public AtendimentoController(
        AtendimentoRepository atendimentoRepository,
        AgendamentoRepository agendamentoRepository,
        UsuarioRepository usuarioRepository,
        AtendimentoService atendimentoService
    ) {
        this.atendimentoRepository = atendimentoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.usuarioRepository = usuarioRepository;
        this.atendimentoService = atendimentoService;
    }

    @GetMapping("/atendimentos")
    public ResponseEntity<List<AtendimentoSaidaDTO>> listar() {
        List<AtendimentoSaidaDTO> atendimentos = atendimentoRepository.findAllWithBeneficiario()
            .stream()
            .map(this::toDTO)
            .toList();
        return ResponseEntity.ok(atendimentos);
    }

    @PostMapping("/agendamentos/{id}/entrada")
    public ResponseEntity<AtendimentoSaidaDTO> registrarEntrada(
        @PathVariable Integer id,
        @Valid @RequestBody EntradaRoupasEntradaDTO dados
    ) {
        Agendamento agendamento = agendamentoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "O agendamento não foi encontrado."));
        if (agendamento.getStatus() != StatusAgendamento.AGENDADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este agendamento não está aguardando entrada.");
        }
        Usuario responsavel = UsuarioAutenticadoHelper.obterUsuarioLogado(usuarioRepository);
        AtendimentoEntradaDTO entrada = new AtendimentoEntradaDTO(
            dados.quantidadeRoupas(),
            dados.pesoKg(),
            null,
            dados.observacoes(),
            agendamento.getBeneficiario().getId(),
            agendamento.getId(),
            responsavel.getId()
        );
        Atendimento salvo = atendimentoService.registrarEntrada(entrada);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(salvo));
    }

    @PatchMapping("/atendimentos/{id}/status")
    public ResponseEntity<AtendimentoSaidaDTO> atualizarStatus(
        @PathVariable Integer id,
        @Valid @RequestBody AtualizarStatusAtendimentoDTO dados
    ) {
        Atendimento atendido;
        if (dados.status() == StatusLavagem.ENTREGUE) {
            Usuario responsavel = UsuarioAutenticadoHelper.obterUsuarioLogado(usuarioRepository);
            atendido = atendimentoService.registrarEntrega(id, responsavel.getId());
        } else {
            atendido = atendimentoService.atualizarStatus(id, dados.status());
        }
        // Recarrega com relações para preencher nome_beneficiario.
        Atendimento completo = atendimentoRepository.findById(atendido.getId()).orElse(atendido);
        return ResponseEntity.ok(toDTO(completo));
    }

    private AtendimentoSaidaDTO toDTO(Atendimento a) {
        return new AtendimentoSaidaDTO(
            a.getId(),
            a.getDataEntrada(),
            a.getQuantidadeRoupas(),
            a.getPesoKg(),
            a.getStatus(),
            a.getDataEntrega(),
            a.getObservacoes(),
            a.getBeneficiario() == null ? null : a.getBeneficiario().getId(),
            a.getAgendamento() == null ? null : a.getAgendamento().getId(),
            a.getResponsavelEntrada() == null ? null : a.getResponsavelEntrada().getId(),
            a.getResponsavelEntrega() == null ? null : a.getResponsavelEntrega().getId(),
            a.getBeneficiario() == null ? null : a.getBeneficiario().getNome()
        );
    }
}
