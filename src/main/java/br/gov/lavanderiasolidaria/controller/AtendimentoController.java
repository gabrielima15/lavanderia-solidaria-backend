package br.gov.lavanderiasolidaria.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.gov.lavanderiasolidaria.dto.entrada.AtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.entrada.StatusAtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AtendimentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.Atendimento;
import br.gov.lavanderiasolidaria.service.AtendimentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/atendimentos")
public class AtendimentoController {

    private final AtendimentoService service;

    public AtendimentoController(AtendimentoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AtendimentoSaidaDTO> registrarEntrada(@Valid @RequestBody AtendimentoEntradaDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(service.registrarEntrada(dados)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AtendimentoSaidaDTO> atualizarStatus(
        @PathVariable Integer id, @Valid @RequestBody StatusAtendimentoEntradaDTO dados
    ) {
        return ResponseEntity.ok(toDTO(service.atualizarStatus(id, dados.status())));
    }

    @PostMapping("/{id}/entrega")
    public ResponseEntity<AtendimentoSaidaDTO> registrarEntrega(
        @PathVariable Integer id, @RequestParam Integer responsavelEntregaId
    ) {
        return ResponseEntity.ok(toDTO(service.registrarEntrega(id, responsavelEntregaId)));
    }

    private AtendimentoSaidaDTO toDTO(Atendimento atendimento) {
        return new AtendimentoSaidaDTO(
            atendimento.getId(), atendimento.getDataEntrada(), atendimento.getQuantidadeRoupas(),
            atendimento.getPesoKg(), atendimento.getStatus(), atendimento.getDataEntrega(),
            atendimento.getObservacoes(), atendimento.getBeneficiario().getId(),
            atendimento.getAgendamento() == null ? null : atendimento.getAgendamento().getId(),
            atendimento.getResponsavelEntrada().getId(),
            atendimento.getResponsavelEntrega() == null ? null : atendimento.getResponsavelEntrega().getId()
        );
    }
}
