package br.gov.lavanderiasolidaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.lavanderiasolidaria.dto.entrada.AgendamentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.entrada.EntradaRoupasEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AgendamentoPublicoSaidaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AgendamentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.Agendamento;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.repository.AgendamentoRepository;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;
import br.gov.lavanderiasolidaria.security.UsuarioAutenticadoHelper;
import br.gov.lavanderiasolidaria.service.AgendamentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoRepository agendamentoRepository;
    private final AgendamentoService agendamentoService;
    private final UsuarioRepository usuarioRepository;

    public AgendamentoController(
        AgendamentoRepository agendamentoRepository,
        AgendamentoService agendamentoService,
        UsuarioRepository usuarioRepository
    ) {
        this.agendamentoRepository = agendamentoRepository;
        this.agendamentoService = agendamentoService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public ResponseEntity<List<AgendamentoPublicoSaidaDTO>> listarPublico() {
        List<AgendamentoPublicoSaidaDTO> agendamentos = agendamentoRepository.findAll()
            .stream()
            .map(a -> new AgendamentoPublicoSaidaDTO(
                a.getId(),
                a.getDataHoraInicio(),
                a.getDataHoraFim(),
                a.getStatus()
            ))
            .toList();
        return ResponseEntity.ok(agendamentos);
    }

    @GetMapping("/painel")
    @PreAuthorize("hasAnyRole('RESPONSAVEL', 'VOLUNTARIO')")
    public ResponseEntity<List<AgendamentoSaidaDTO>> listarPainel() {
        List<AgendamentoSaidaDTO> agendamentos = agendamentoRepository.findAllWithBeneficiario()
            .stream()
            .map(this::toDTO)
            .toList();
        return ResponseEntity.ok(agendamentos);
    }

    @PostMapping
    public ResponseEntity<AgendamentoSaidaDTO> criar(@Valid @RequestBody AgendamentoEntradaDTO dados) {
        Integer usuarioId = dados.usuarioId();
        if (usuarioId == null) {
            // Se houver usuário autenticado no contexto, ele vira o responsável.
            try {
                usuarioId = UsuarioAutenticadoHelper.obterUsuarioLogado(usuarioRepository).getId();
            } catch (Exception ignored) {
                usuarioId = null;
            }
        }
        AgendamentoEntradaDTO dto = new AgendamentoEntradaDTO(
            dados.dataHoraInicio(),
            dados.dataHoraFim(),
            dados.status(),
            dados.beneficiarioId(),
            usuarioId
        );
        Agendamento salvo = agendamentoService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(salvo));
    }

    private AgendamentoSaidaDTO toDTO(Agendamento a) {
        return new AgendamentoSaidaDTO(
            a.getId(),
            a.getDataHoraInicio(),
            a.getDataHoraFim(),
            a.getStatus(),
            a.getCriadoEm(),
            a.getBeneficiario() == null ? null : a.getBeneficiario().getId(),
            a.getUsuarioRegistro() == null ? null : a.getUsuarioRegistro().getId(),
            a.getBeneficiario() == null ? null : a.getBeneficiario().getNome()
        );
    }
}
