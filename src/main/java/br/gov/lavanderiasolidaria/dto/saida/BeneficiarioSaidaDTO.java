package br.gov.lavanderiasolidaria.dto.saida;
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
    public static BeneficiarioSaidaDTO fromEntity(Beneficiario b) {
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