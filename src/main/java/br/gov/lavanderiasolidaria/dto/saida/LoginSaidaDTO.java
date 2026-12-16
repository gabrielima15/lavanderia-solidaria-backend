package br.gov.lavanderiasolidaria.dto.saida;

public record LoginSaidaDTO(
    String token,
    String tipo,
    long expiresIn,
    UsuarioSaidaDTO user
) {}
