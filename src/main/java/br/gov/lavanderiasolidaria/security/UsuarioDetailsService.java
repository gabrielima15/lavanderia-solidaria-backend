package br.gov.lavanderiasolidaria.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));

        return new User(
            usuario.getEmail(),
            usuario.getSenhaHash(),
            Boolean.TRUE.equals(usuario.getAtivo()),
            true, true, true,
            List.of(new SimpleGrantedAuthority(usuario.getPerfil().getAuthority()))
        );
    }
}
