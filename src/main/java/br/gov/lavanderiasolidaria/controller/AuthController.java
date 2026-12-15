package br.gov.lavanderiasolidaria.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.LoginEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.LoginSaidaDTO;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.security.JwtService;
import br.gov.lavanderiasolidaria.security.UsuarioDetails;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginSaidaDTO> login(@Valid @RequestBody LoginEntradaDTO dados) {
        try {
            var authToken = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());
            var authentication = authenticationManager.authenticate(authToken);

            UsuarioDetails userDetails = (UsuarioDetails) authentication.getPrincipal();
            Usuario usuario = userDetails.getUsuario();
            String token = jwtService.generateToken(userDetails);

            return ResponseEntity.ok(new LoginSaidaDTO(
                    token,
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getEmail(),
                    usuario.getPerfil()
            ));
        } catch (DisabledException e) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Acesso negado: esta conta de operador está desativada."
            );
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos."
            );
        }
    }
}
