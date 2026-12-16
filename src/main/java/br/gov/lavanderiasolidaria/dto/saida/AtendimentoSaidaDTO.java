package br.gov.lavanderiasolidaria.dto.saida;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;

public record AtendimentoSaidaDTO(
    Integer id,
    LocalDateTime dataEntrada,
    Integer quantidadeRoupas,
    Double pesoKg,
    StatusLavagem status,
    LocalDateTime dataEntrega,
    String observacoes,
    @JsonProperty("id_beneficiario") Integer beneficiarioId,
    @JsonProperty("id_agendamento") Integer agendamentoId,
    @JsonProperty("id_colaborador_entrada") Integer usuarioRegistroId,
    @JsonProperty("id_colaborador_entrega") Integer usuarioEntregaId,
    String nomeBeneficiario
) {}
