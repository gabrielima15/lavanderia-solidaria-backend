package br.gov.lavanderiasolidaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.BeneficiarioEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.BeneficiarioSaidaDTO;
import br.gov.lavanderiasolidaria.model.Beneficiario;
import br.gov.lavanderiasolidaria.repository.BeneficiarioRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/beneficiarios")
public class BeneficiarioController {

    private final BeneficiarioRepository beneficiarioRepository;
    private final PasswordEncoder passwordEncoder;

    public BeneficiarioController(
        BeneficiarioRepository beneficiarioRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.beneficiarioRepository = beneficiarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public ResponseEntity<BeneficiarioSaidaDTO> cadastrar(
        @Valid @RequestBody BeneficiarioEntradaDTO dados
    ) {
        if (beneficiarioRepository.existsByDocumentoIdentificacao(dados.documentoIdentificacao())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Já existe um beneficiário com esse documento."
            );
        }

        Beneficiario beneficiario = new Beneficiario();
        aplicarDados(beneficiario, dados, true);

        Beneficiario salvo = beneficiarioRepository.save(beneficiario);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BeneficiarioSaidaDTO> atualizar(
        @PathVariable Integer id,
        @Valid @RequestBody BeneficiarioEntradaDTO dados
    ) {
        Beneficiario beneficiario = beneficiarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Beneficiário não encontrado."
            ));

        if (beneficiarioRepository.existsByDocumentoIdentificacaoAndIdNot(
            dados.documentoIdentificacao(), id
        )) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Já existe outro beneficiário com esse documento."
            );
        }

        aplicarDados(beneficiario, dados, false);
        Beneficiario atualizado = beneficiarioRepository.save(beneficiario);
        return ResponseEntity.ok(toDTO(atualizado));
    }

    @GetMapping("/buscar/nome")
    public ResponseEntity<List<BeneficiarioSaidaDTO>> buscarPorNome(
        @RequestParam String nome
    ) {
        if (nome.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o nome para a busca.");
        }

        List<BeneficiarioSaidaDTO> resultados = beneficiarioRepository
            .findByNomeContainingIgnoreCase(nome.trim())
            .stream()
            .map(this::toDTO)
            .toList();

        return ResponseEntity.ok(resultados);
    }

    @GetMapping
    public ResponseEntity<List<BeneficiarioSaidaDTO>> buscar(
        @RequestParam(required = false, name = "documento_identificacao") String documento,
        @RequestParam(required = false) String CPF,
        @RequestParam(required = false) String email
    ) {
        if ((documento == null || documento.isBlank())
            && (CPF == null || CPF.isBlank())
            && (email == null || email.isBlank())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Informe um documento para localizar o beneficiário."
            );
        }

        String documentoBusca = (documento != null && !documento.isBlank()) ? documento.trim() : CPF;
        List<BeneficiarioSaidaDTO> resultados = beneficiarioRepository
            .findByDocumentoIdentificacao(documentoBusca.trim())
            .stream()
            .map(this::toDTO)
            .toList();

        return ResponseEntity.ok(resultados);
    }

    @GetMapping("/buscar/documento")
    public ResponseEntity<List<BeneficiarioSaidaDTO>> buscarPorDocumento(
        @RequestParam String documento
    ) {
        if (documento.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Informe o documento para a busca."
            );
        }

        List<BeneficiarioSaidaDTO> resultados = beneficiarioRepository
            .findByDocumentoIdentificacao(documento.trim())
            .stream()
            .map(this::toDTO)
            .toList();

        return ResponseEntity.ok(resultados);
    }

    private void aplicarDados(
        Beneficiario beneficiario,
        BeneficiarioEntradaDTO dados,
        boolean novoCadastro
    ) {
        beneficiario.setNome(dados.nome().trim());
        beneficiario.setTelefone(dados.telefone());
        beneficiario.setDocumentoIdentificacao(dados.documentoIdentificacao().trim());

        if (dados.senha() != null && !dados.senha().isBlank()) {
            beneficiario.setSenhaHash(passwordEncoder.encode(dados.senha()));
        }

        if (dados.ativo() != null) {
            beneficiario.setAtivo(dados.ativo());
        } else if (novoCadastro) {
            beneficiario.setAtivo(true);
        }
    }

    private BeneficiarioSaidaDTO toDTO(Beneficiario beneficiario) {
        return new BeneficiarioSaidaDTO(
            beneficiario.getId(),
            beneficiario.getNome(),
            beneficiario.getTelefone(),
            beneficiario.getDocumentoIdentificacao(),
            beneficiario.getAtivo(),
            beneficiario.getDataRegistro()
        );
    }
}
