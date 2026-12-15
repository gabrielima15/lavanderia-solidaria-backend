package br.gov.lavanderiasolidaria.dto.saida;

import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.model.enums.TipoUsuario;

public record UsuarioSaidaDTO(
        Integer id, String nome, String email, TipoUsuario perfil, Boolean ativo
) {
    public static UsuarioSaidaDTO fromEntity(Usuario u) {
        return new UsuarioSaidaDTO(
                u.getId(),
                u.getNome(),
                u.getEmail(),
                u.getPerfil(),
                u.getAtivo()
        );
    }
}
