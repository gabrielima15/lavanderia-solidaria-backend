package br.gov.lavanderiasolidaria.dto.entrada;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AgendamentoEntradaDTO(
    @NotNull(message = "A data/hora inicial é obrigatória.")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime dataHoraInicio,

    @NotNull(message = "A data/hora final é obrigatória.")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    LocalDateTime dataHoraFim,

    br.gov.lavanderiasolidaria.model.enums.StatusAgendamento status,

    @NotNull(message = "O beneficiário é obrigatório.")
    @Positive Integer beneficiarioId,

    @NotNull(message = "O usuário responsável é obrigatório.")
    @Positive Integer usuarioId
) {}
