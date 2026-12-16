package br.gov.lavanderiasolidaria.dto.saida;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;

public record AgendamentoSaidaDTO(
    Integer id,
    LocalDateTime dataHoraInicio,
    LocalDateTime dataHoraFim,
    StatusAgendamento status,
    LocalDateTime criadoEm,
    @JsonProperty("id_beneficiario") Integer beneficiarioId,
    @JsonProperty("id_colaborador") Integer usuarioId,
    String nomeBeneficiario
) {}
