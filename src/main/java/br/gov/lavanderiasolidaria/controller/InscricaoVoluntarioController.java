package br.gov.lavanderiasolidaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.lavanderiasolidaria.dto.entrada.InscricaoVoluntarioEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.InscricaoVoluntarioSaidaDTO;
import br.gov.lavanderiasolidaria.model.InscricaoVoluntario;
import br.gov.lavanderiasolidaria.model.enums.StatusInscricao;
import br.gov.lavanderiasolidaria.repository.InscricaoVoluntarioRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/inscricoes-voluntarios")
public class InscricaoVoluntarioController {

    private final InscricaoVoluntarioRepository repository;

    public InscricaoVoluntarioController(InscricaoVoluntarioRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<InscricaoVoluntarioSaidaDTO> inscrever(
        @Valid @RequestBody InscricaoVoluntarioEntradaDTO dados
    ) {
        InscricaoVoluntario inscricao = new InscricaoVoluntario();
        inscricao.setNome(dados.nome().trim());
        inscricao.setEmail(dados.email().trim().toLowerCase());
        inscricao.setTelefone(dados.telefone().replaceAll("\\D", ""));
        inscricao.setAreaInteresse(dados.areaInteresse());
        inscricao.setDisponibilidade(dados.disponibilidade());
        inscricao.setStatus(StatusInscricao.PENDENTE);

        InscricaoVoluntario salva = repository.save(inscricao);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(salva));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('RESPONSAVEL', 'VOLUNTARIO')")
    public ResponseEntity<List<InscricaoVoluntarioSaidaDTO>> listar() {
        List<InscricaoVoluntarioSaidaDTO> inscricoes = repository.findAll().stream()
            .map(this::toDTO)
            .toList();
        return ResponseEntity.ok(inscricoes);
    }

    private InscricaoVoluntarioSaidaDTO toDTO(InscricaoVoluntario i) {
        return new InscricaoVoluntarioSaidaDTO(
            i.getId(),
            i.getNome(),
            i.getEmail(),
            i.getTelefone(),
            i.getAreaInteresse(),
            i.getDisponibilidade(),
            i.getStatus(),
            i.getCriadaEm()
        );
    }
}
