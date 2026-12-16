package br.gov.lavanderiasolidaria.dto.entrada;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EntradaRoupasEntradaDTO(
    @NotNull(message = "Informe a quantidade de peças.")
    @Positive(message = "A quantidade de roupas deve ser positiva.")
    Integer quantidadeRoupas,

    @NotNull(message = "Informe o peso em quilogramas.")
    @Positive(message = "O peso deve ser positivo.")
    Double pesoKg,

    @Size(max = 500, message = "As observações devem ter no máximo 500 caracteres.")
    String observacoes
) {}
