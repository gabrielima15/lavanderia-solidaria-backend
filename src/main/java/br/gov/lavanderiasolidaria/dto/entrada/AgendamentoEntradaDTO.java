package br.gov.lavanderiasolidaria.dto.entrada;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AgendamentoEntradaDTO(
    @NotNull(message = "A data/hora inicial é obrigatória.")
    LocalDateTime dataHoraInicio,

    @NotNull(message = "A data/hora final é obrigatória.")
    LocalDateTime dataHoraFim,

    StatusAgendamento status,

    @NotNull(message = "O beneficiário é obrigatório.")
    @Positive
    @JsonProperty("id_beneficiario")
    Integer beneficiarioId,

    @Positive
    @JsonProperty("id_colaborador")
    Integer usuarioId
) {}
