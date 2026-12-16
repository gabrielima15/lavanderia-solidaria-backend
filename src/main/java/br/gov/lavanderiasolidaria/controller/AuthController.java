package br.gov.lavanderiasolidaria.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.lavanderiasolidaria.dto.entrada.LoginEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.LoginSaidaDTO;
import br.gov.lavanderiasolidaria.dto.saida.UsuarioSaidaDTO;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;
import br.gov.lavanderiasolidaria.security.JwtService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final long expirationMs;

    public AuthController(
        AuthenticationManager authenticationManager,
        JwtService jwtService,
        UsuarioRepository usuarioRepository,
        @Value("${security.jwt.expiration-ms:86400000}") long expirationMs
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.expirationMs = expirationMs;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginSaidaDTO> login(@Valid @RequestBody LoginEntradaDTO dados) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dados.email(), dados.senha())
            );
            UserDetails usuarioDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtService.generateToken(usuarioDetails);
            Usuario usuario = usuarioRepository.findByEmail(dados.email().trim().toLowerCase())
                .orElse(null);
            UsuarioSaidaDTO user = usuario == null ? null : toDTO(usuario);
            return ResponseEntity.ok(new LoginSaidaDTO(token, "Bearer", expirationMs, user));
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioSaidaDTO> me(Authentication authentication) {
        Usuario usuario = usuarioRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new IllegalStateException("Usuário autenticado não encontrado."));
        return ResponseEntity.ok(toDTO(usuario));
    }

    private UsuarioSaidaDTO toDTO(Usuario usuario) {
        return new UsuarioSaidaDTO(
            usuario.getId(),
            usuario.getNome(),
            usuario.getEmail(),
            usuario.getPerfil(),
            usuario.getAtivo()
        );
    }
}
