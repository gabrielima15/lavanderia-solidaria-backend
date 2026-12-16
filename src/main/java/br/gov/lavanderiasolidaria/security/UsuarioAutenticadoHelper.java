package br.gov.lavanderiasolidaria.security;

import org.springframework.security.core.context.SecurityContextHolder;

import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;

public final class UsuarioAutenticadoHelper {

    private UsuarioAutenticadoHelper() {
    }

    public static Usuario obterUsuarioLogado(UsuarioRepository usuarioRepository) {
        return usuarioRepository.findByEmail(SecurityContextHolder.getContext().getAuthentication().getName())
            .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado."));
    }
}
