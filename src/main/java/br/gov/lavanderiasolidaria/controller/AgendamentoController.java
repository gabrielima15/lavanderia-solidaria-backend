package br.gov.lavanderiasolidaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.gov.lavanderiasolidaria.dto.entrada.AgendamentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AgendamentoSaidaDTO;
import br.gov.lavanderiasolidaria.service.AgendamentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    public AgendamentoController(AgendamentoService agendamentoService) {
        this.agendamentoService = agendamentoService;
    }

    @PostMapping
    public ResponseEntity<AgendamentoSaidaDTO> agendar(@Valid @RequestBody AgendamentoEntradaDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agendamentoService.agendar(dados));
    }

    @PostMapping("/fila-espera")
    public ResponseEntity<AgendamentoSaidaDTO> registrarFilaEspera(@Valid @RequestBody AgendamentoEntradaDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agendamentoService.registrarFilaEspera(dados));
    }

    @GetMapping("/fila-espera")
    public ResponseEntity<List<AgendamentoSaidaDTO>> listarFilaEspera() {
        return ResponseEntity.ok(agendamentoService.listarFilaEspera());
    }

    @PatchMapping("/{id}/promover")
    public ResponseEntity<AgendamentoSaidaDTO> promoverFilaParaAgendado(@PathVariable Integer id) {
        return ResponseEntity.ok(agendamentoService.promoverFilaParaAgendado(id));
    }

    @GetMapping
    public ResponseEntity<List<AgendamentoSaidaDTO>> listarTodos() {
        return ResponseEntity.ok(agendamentoService.listarTodos());
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<AgendamentoSaidaDTO> cancelar(@PathVariable Integer id) {
        return ResponseEntity.ok(agendamentoService.cancelar(id));
    }
}
