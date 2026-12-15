package br.gov.lavanderiasolidaria.exception;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonFormat;

public record RespostaErro(
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime dataHora,
    int status,
    String erro,
    String mensagem,
    String caminho,
    Map<String, String> campos
) {}
