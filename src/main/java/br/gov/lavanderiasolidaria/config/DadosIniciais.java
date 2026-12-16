package br.gov.lavanderiasolidaria.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.gov.lavanderiasolidaria.model.RegraAtendimento;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.model.enums.TipoUsuario;
import br.gov.lavanderiasolidaria.repository.RegraAtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;

@Configuration
public class DadosIniciais {

    @Bean
    CommandLineRunner seed(
        RegraAtendimentoRepository regraRepository,
        UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (regraRepository.count() == 0) {
                regraRepository.save(RegraAtendimento.builder()
                    .pesoMaximoKg(10.0)
                    .quantidadeMaximaRoupas(30)
                    .intervaloMinimoDias(15)
                    .limiteAtendimentosPorPessoa(2)
                    .vagasSimultaneasPorHorario(2)
                    .build());
            }

            criarUsuarioSeAusente(usuarioRepository, passwordEncoder,
                "Responsável Lavanderia", "responsavel@lavanderia.local", "responsavel123", TipoUsuario.RESPONSAVEL);
            criarUsuarioSeAusente(usuarioRepository, passwordEncoder,
                "Voluntário Lavanderia", "voluntario@lavanderia.local", "voluntario123", TipoUsuario.VOLUNTARIO);
        };
    }

    private void criarUsuarioSeAusente(
        UsuarioRepository usuarioRepository,
        PasswordEncoder passwordEncoder,
        String nome,
        String email,
        String senha,
        TipoUsuario perfil
    ) {
        if (!usuarioRepository.existsByEmail(email)) {
            usuarioRepository.save(Usuario.builder()
                .nome(nome)
                .email(email)
                .senhaHash(passwordEncoder.encode(senha))
                .perfil(perfil)
                .ativo(true)
                .build());
        }
    }
}
