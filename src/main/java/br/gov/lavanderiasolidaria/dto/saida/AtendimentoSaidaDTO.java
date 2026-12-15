package br.gov.lavanderiasolidaria.dto.saida;
import java.time.LocalDateTime;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;

import com.fasterxml.jackson.annotation.JsonFormat;
public record AtendimentoSaidaDTO(
    Integer id,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataEntrada,
    Integer quantidadeRoupas,
    Double pesoKg, StatusLavagem status,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataEntrega,
    String observacoes, Integer beneficiarioId, Integer agendamentoId,
    Integer usuarioRegistroId, Integer usuarioEntregaId
) {}
