package br.gov.lavanderiasolidaria.dto;

import java.time.LocalDateTime;
import br.gov.lavanderiasolidaria.model.Beneficiario;

public record BeneficiarioSaidaDTO(
        Integer id,
        String nome,
        String telefone,
        String documentoIdentificacao,
        Boolean ativo,
        LocalDateTime dataRegistro
) {
    public static BeneficiarioSaidaDTO fromEntity(Beneficiario beneficiario) {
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