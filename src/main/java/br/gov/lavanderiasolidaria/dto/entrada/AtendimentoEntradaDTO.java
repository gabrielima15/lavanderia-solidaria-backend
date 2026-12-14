package br.gov.lavanderiasolidaria.dto.entrada;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AtendimentoEntradaDTO(
    @Positive(message = "A quantidade de roupas deve ser positiva.")
    Integer quantidadeRoupas,

    @Positive(message = "O peso deve ser positivo.")
    Double pesoKg,

    br.gov.lavanderiasolidaria.model.enums.StatusLavagem status,

    @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres.")
    String observacoes,

    @NotNull(message = "O beneficiário é obrigatório.")
    @Positive Integer beneficiarioId,

    @Positive Integer agendamentoId,

    @NotNull(message = "O responsável pela entrada é obrigatório.")
    @Positive Integer usuarioRegistroId
) {}
