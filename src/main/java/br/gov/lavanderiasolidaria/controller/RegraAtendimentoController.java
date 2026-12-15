package br.gov.lavanderiasolidaria.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.lavanderiasolidaria.dto.entrada.RegraAtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.RegraAtendimentoSaidaDTO;
import br.gov.lavanderiasolidaria.service.RegraAtendimentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/regras-atendimento")
public class RegraAtendimentoController {

    private final RegraAtendimentoService regraService;

    public RegraAtendimentoController(RegraAtendimentoService regraService) {
        this.regraService = regraService;
    }

    @GetMapping
    public ResponseEntity<RegraAtendimentoSaidaDTO> buscarRegraVigente() {
        return ResponseEntity.ok(regraService.buscarRegraVigente());
    }

    @PostMapping
    @PreAuthorize("hasRole('RESPONSAVEL')")
    public ResponseEntity<RegraAtendimentoSaidaDTO> salvarOuAtualizar(
            @Valid @RequestBody RegraAtendimentoEntradaDTO dados
    ) {
        return ResponseEntity.ok(regraService.salvarOuAtualizar(dados));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RESPONSAVEL')")
    public ResponseEntity<RegraAtendimentoSaidaDTO> atualizarPorId(
            @PathVariable Integer id,
            @Valid @RequestBody RegraAtendimentoEntradaDTO dados
    ) {
        return ResponseEntity.ok(regraService.atualizarPorId(id, dados));
    }
}
