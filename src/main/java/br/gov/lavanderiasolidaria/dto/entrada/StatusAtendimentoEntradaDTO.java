package br.gov.lavanderiasolidaria.dto.entrada;

import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;
import jakarta.validation.constraints.NotNull;

public record StatusAtendimentoEntradaDTO(
    @NotNull(message = "O novo status é obrigatório.") StatusLavagem status
) {}
