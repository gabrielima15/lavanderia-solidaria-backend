package br.gov.lavanderiasolidaria.dto.saida;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;

public record AgendamentoSaidaDTO(
    Integer id,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataHoraInicio,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataHoraFim,
    StatusAgendamento status,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime criadoEm,
    Integer beneficiarioId, Integer usuarioId
) {}