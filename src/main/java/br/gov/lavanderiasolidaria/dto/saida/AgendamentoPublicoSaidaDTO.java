package br.gov.lavanderiasolidaria.dto.saida;

import java.time.LocalDateTime;

import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;

public record AgendamentoPublicoSaidaDTO(
    Integer id,
    LocalDateTime dataHoraInicio,
    LocalDateTime dataHoraFim,
    StatusAgendamento status
) {}
