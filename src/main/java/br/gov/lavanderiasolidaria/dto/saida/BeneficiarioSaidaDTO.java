package br.gov.lavanderiasolidaria.dto.saida;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
public record BeneficiarioSaidaDTO(
    Integer id, String nome, String telefone, String documentoIdentificacao,
    Boolean ativo,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataRegistro
) {}
