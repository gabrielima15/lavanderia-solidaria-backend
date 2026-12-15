package br.gov.lavanderiasolidaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.gov.lavanderiasolidaria.dto.DisponibilidadeMaquinasDTO;
import br.gov.lavanderiasolidaria.dto.entrada.AtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AtendimentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;
import br.gov.lavanderiasolidaria.service.AtendimentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/atendimentos")
public class AtendimentoController {

    private final AtendimentoService atendimentoService;

    public AtendimentoController(AtendimentoService atendimentoService) {
        this.atendimentoService = atendimentoService;
    }

    @GetMapping("/disponibilidade")
    public ResponseEntity<DisponibilidadeMaquinasDTO> consultarDisponibilidade() {
        return ResponseEntity.ok(atendimentoService.consultarDisponibilidade());
    }

    @PostMapping
    public ResponseEntity<AtendimentoSaidaDTO> registrarEntrada(@Valid @RequestBody AtendimentoEntradaDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(atendimentoService.registrarEntrada(dados));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AtendimentoSaidaDTO> atualizarStatus(
            @PathVariable Integer id,
            @RequestParam StatusLavagem status,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String email = userDetails != null ? userDetails.getUsername() : null;
        return ResponseEntity.ok(atendimentoService.atualizarStatus(id, status, email));
    }

    @PatchMapping("/{id}/entregar")
    public ResponseEntity<AtendimentoSaidaDTO> registrarEntrega(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer usuarioEntregaId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String email = userDetails != null ? userDetails.getUsername() : null;
        return ResponseEntity.ok(atendimentoService.registrarEntrega(id, usuarioEntregaId, email));
    }

    @GetMapping
    public ResponseEntity<List<AtendimentoSaidaDTO>> listarTodos() {
        return ResponseEntity.ok(atendimentoService.listarTodos());
    }
}
