package br.gov.lavanderiasolidaria.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import br.gov.lavanderiasolidaria.dto.entrada.RegraAtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.RegraAtendimentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.RegraAtendimento;
import br.gov.lavanderiasolidaria.repository.RegraAtendimentoRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/regras-atendimento")
public class RegraAtendimentoController {

    private final RegraAtendimentoRepository repository;

    public RegraAtendimentoController(RegraAtendimentoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @PreAuthorize("hasRole('RESPONSAVEL')")
    public ResponseEntity<RegraAtendimentoSaidaDTO> consultar() {
        return ResponseEntity.ok(toDTO(obterRegra()));
    }

    @PutMapping
    @PreAuthorize("hasRole('RESPONSAVEL')")
    public ResponseEntity<RegraAtendimentoSaidaDTO> configurar(
        @Valid @RequestBody RegraAtendimentoEntradaDTO dados
    ) {
        RegraAtendimento regra = repository.findAll().stream().findFirst().orElseGet(RegraAtendimento::new);
        regra.setPesoMaximoKg(dados.pesoMaximoKg());
        regra.setQuantidadeMaximaRoupas(dados.quantidadeMaximaRoupas());
        regra.setIntervaloMinimoDias(dados.intervaloMinimoDias());
        regra.setLimiteAtendimentosPorPessoa(dados.limiteAtendimentosPorPessoa());
        regra.setVagasSimultaneasPorHorario(dados.vagasSimultaneasPorHorario());
        return ResponseEntity.ok(toDTO(repository.save(regra)));
    }

    private RegraAtendimento obterRegra() {
        return repository.findAll().stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Regras de atendimento não configuradas."
            ));
    }

    private RegraAtendimentoSaidaDTO toDTO(RegraAtendimento regra) {
        return new RegraAtendimentoSaidaDTO(
            regra.getId(), regra.getPesoMaximoKg(), regra.getQuantidadeMaximaRoupas(),
            regra.getIntervaloMinimoDias(), regra.getLimiteAtendimentosPorPessoa(),
            regra.getVagasSimultaneasPorHorario()
        );
    }
}
