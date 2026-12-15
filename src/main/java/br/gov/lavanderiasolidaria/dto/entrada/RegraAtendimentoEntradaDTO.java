package br.gov.lavanderiasolidaria.dto.entrada;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RegraAtendimentoEntradaDTO(
        @NotNull(message = "A quantidade de vagas simultâneas por horário é obrigatória.")
        @Min(value = 1, message = "As vagas simultâneas por horário devem ser maiores que zero.")
        Integer vagasSimultaneasPorHorario,

        @NotNull(message = "O intervalo mínimo em dias é obrigatório.")
        @Min(value = 0, message = "O intervalo mínimo em dias não pode ser negativo.")
        Integer intervaloMinimoDias,

        @NotNull(message = "O peso máximo em kg é obrigatório.")
        @DecimalMin(value = "0.01", message = "O peso máximo em kg deve ser maior que zero.")
        Double pesoMaximoKg,

        @NotNull(message = "A quantidade máxima de roupas é obrigatória.")
        @Min(value = 1, message = "A quantidade máxima de roupas deve ser maior que zero.")
        Integer quantidadeMaximaRoupas,

        @NotNull(message = "O limite de atendimentos por pessoa é obrigatório.")
        @Min(value = 1, message = "O limite de atendimentos por pessoa deve ser maior que zero.")
        Integer limiteAtendimentosPorPessoa
) {}
