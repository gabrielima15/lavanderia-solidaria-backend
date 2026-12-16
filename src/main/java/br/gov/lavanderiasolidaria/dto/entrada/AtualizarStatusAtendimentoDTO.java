package br.gov.lavanderiasolidaria.dto.entrada;

import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusAtendimentoDTO(
    @NotNull(message = "Informe o novo status da lavagem.")
    StatusLavagem status
) {}
