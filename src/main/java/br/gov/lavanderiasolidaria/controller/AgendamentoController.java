package br.gov.lavanderiasolidaria.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.lavanderiasolidaria.dto.entrada.AgendamentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AgendamentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.Agendamento;
import br.gov.lavanderiasolidaria.service.AgendamentoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AgendamentoSaidaDTO> criar(@Valid @RequestBody AgendamentoEntradaDTO dados) {
        Agendamento salvo = service.criar(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(salvo));
    }

    private AgendamentoSaidaDTO toDTO(Agendamento agendamento) {
        return new AgendamentoSaidaDTO(
            agendamento.getId(), agendamento.getDataHoraInicio(), agendamento.getDataHoraFim(),
            agendamento.getStatus(), agendamento.getCriadoEm(),
            agendamento.getBeneficiario().getId(),
            agendamento.getUsuarioRegistro() == null ? null : agendamento.getUsuarioRegistro().getId()
        );
    }
}
