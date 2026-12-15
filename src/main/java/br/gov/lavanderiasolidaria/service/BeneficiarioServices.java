package br.gov.lavanderiasolidaria.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.BeneficiarioEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.BeneficiarioSaidaDTO;
import br.gov.lavanderiasolidaria.model.Beneficiario;
import br.gov.lavanderiasolidaria.repository.BeneficiarioRepository;

@Service
public class BeneficiarioServices {

    @Autowired
    private BeneficiarioRepository repository;

    public BeneficiarioSaidaDTO cadastrar(BeneficiarioEntradaDTO dto) {
        if (repository.existsByDocumentoIdentificacao(dto.documentoIdentificacao())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Já existe um beneficiário cadastrado com este documento de identificação."
            );
        }

        Beneficiario novo = Beneficiario.builder()
                .nome(dto.nome())
                .telefone(dto.telefone())
                .documentoIdentificacao(dto.documentoIdentificacao())
                .senhaHash(dto.senha())
                .ativo(dto.ativo() != null ? dto.ativo() : true)
                .build();

        Beneficiario salvo = repository.save(novo);
        return paraSaidaDTO(salvo);
    }

    public List<BeneficiarioSaidaDTO> listarTodos() {
        return repository.findAll().stream()
                .map(this::paraSaidaDTO)
                .toList();
    }

    public List<BeneficiarioSaidaDTO> buscarPorNome(String nome) {
        return repository.findByNomeContainingIgnoreCase(nome).stream()
                .map(this::paraSaidaDTO)
                .toList();
    }

    public List<BeneficiarioSaidaDTO> buscarPorDocumento(String documento) {
        return repository.findByDocumentoIdentificacao(documento).stream()
                .map(this::paraSaidaDTO)
                .toList();
    }

    public BeneficiarioSaidaDTO buscarPorId(Integer id) {
        Beneficiario beneficiario = buscarEntidadePorId(id);
        return paraSaidaDTO(beneficiario);
    }

    public BeneficiarioSaidaDTO atualizar(Integer id, BeneficiarioEntradaDTO dto) {
        Beneficiario beneficiario = buscarEntidadePorId(id);

        if (repository.existsByDocumentoIdentificacaoAndIdNot(dto.documentoIdentificacao(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Já existe outro beneficiário cadastrado com este documento de identificação."
            );
        }

        beneficiario.setNome(dto.nome());
        beneficiario.setTelefone(dto.telefone());
        beneficiario.setDocumentoIdentificacao(dto.documentoIdentificacao());

        if (dto.senha() != null && !dto.senha().isBlank()) {
            beneficiario.setSenhaHash(dto.senha());
        }

        if (dto.ativo() != null) {
            beneficiario.setAtivo(dto.ativo());
        }

        Beneficiario atualizado = repository.save(beneficiario);
        return paraSaidaDTO(atualizado);
    }

    // Método para ser usado pelos serviços de Agendamento e Atendimento
    public Beneficiario buscarAtivoParaAtendimento(Integer id) {
        Beneficiario beneficiario = buscarEntidadePorId(id);

        if (!Boolean.TRUE.equals(beneficiario.getAtivo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Beneficiário inativo não pode receber novos agendamentos ou atendimentos."
            );
        }

        return beneficiario;
    }

    private Beneficiario buscarEntidadePorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Beneficiário não encontrado."
                ));
    }

    private BeneficiarioSaidaDTO paraSaidaDTO(Beneficiario b) {
        return new BeneficiarioSaidaDTO(
                b.getId(),
                b.getNome(),
                b.getTelefone(),
                b.getDocumentoIdentificacao(),
                b.getAtivo(),
                b.getDataRegistro()
        );
    }
}