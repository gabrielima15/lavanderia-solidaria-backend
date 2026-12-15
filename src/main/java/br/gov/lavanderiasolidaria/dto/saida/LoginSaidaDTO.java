package br.gov.lavanderiasolidaria.dto.saida;

import br.gov.lavanderiasolidaria.model.enums.TipoUsuario;

public record LoginSaidaDTO(
        String token,
        Integer id,
        String nome,
        String email,
        TipoUsuario perfil
) {}
