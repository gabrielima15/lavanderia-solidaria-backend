package br.gov.lavanderiasolidaria.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.DisponibilidadeMaquinasDTO;
import br.gov.lavanderiasolidaria.dto.entrada.AtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AtendimentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.Agendamento;
import br.gov.lavanderiasolidaria.model.Atendimento;
import br.gov.lavanderiasolidaria.model.Beneficiario;
import br.gov.lavanderiasolidaria.model.RegraAtendimento;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;
import br.gov.lavanderiasolidaria.repository.AgendamentoRepository;
import br.gov.lavanderiasolidaria.repository.AtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.BeneficiarioRepository;
import br.gov.lavanderiasolidaria.repository.RegraAtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;

@Service
public class AtendimentoService {

    private final AtendimentoRepository atendimentoRepository;
    private final BeneficiarioRepository beneficiarioRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final RegraAtendimentoRepository regraRepository;
    private final UsuarioRepository usuarioRepository;

    public AtendimentoService(
            AtendimentoRepository atendimentoRepository,
            BeneficiarioRepository beneficiarioRepository,
            AgendamentoRepository agendamentoRepository,
            RegraAtendimentoRepository regraRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.atendimentoRepository = atendimentoRepository;
        this.beneficiarioRepository = beneficiarioRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.regraRepository = regraRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public DisponibilidadeMaquinasDTO consultarDisponibilidade() {
        RegraAtendimento regra = obterRegra();
        int total = regra.getVagasSimultaneasPorHorario();
        int ocupadas = (int) atendimentoRepository.countByDataEntregaIsNull();
        int disponiveis = Math.max(0, total - ocupadas);

        return new DisponibilidadeMaquinasDTO(total, ocupadas, disponiveis);
    }

    @Transactional
    public AtendimentoSaidaDTO registrarEntrada(AtendimentoEntradaDTO dados) {
        if (dados.pesoKg() == null || dados.quantidadeRoupas() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Peso e quantidade de roupas são obrigatórios.");
        }

        // 1. Valida Beneficiário ativo e Usuário operador (RN-01)
        Beneficiario beneficiario = beneficiarioRepository.findById(dados.beneficiarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Beneficiário não encontrado."));

        if (!Boolean.TRUE.equals(beneficiario.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Beneficiário inativo não pode ser atendido.");
        }

        Usuario operadorEntrada = usuarioRepository.findById(dados.usuarioRegistroId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário operador não encontrado."));

        RegraAtendimento regra = obterRegra();

        // 2. Valida máquinas disponíveis
        long maquinasOcupadas = atendimentoRepository.countByDataEntregaIsNull();
        if (maquinasOcupadas >= regra.getVagasSimultaneasPorHorario()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Todas as máquinas estão ocupadas no momento.");
        }

        // 3. [VALIDAÇÃO DE LIMITES OPERACIONAIS - RN-04]
        if (dados.pesoKg() > regra.getPesoMaximoKg()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Peso informado (" + dados.pesoKg() + " kg) excede o máximo permitido de " + regra.getPesoMaximoKg() + " kg."
            );
        }

        if (dados.quantidadeRoupas() > regra.getQuantidadeMaximaRoupas()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantidade informada (" + dados.quantidadeRoupas() + " peças) excede o máximo permitido de "
                            + regra.getQuantidadeMaximaRoupas() + " peças."
            );
        }

        // 4. Valida intervalo mínimo em dias e limite mensal
        atendimentoRepository.findFirstByBeneficiarioIdOrderByDataEntradaDesc(beneficiario.getId())
                .ifPresent(ultimo -> {
                    long diasPassados = ChronoUnit.DAYS.between(ultimo.getDataEntrada().toLocalDate(), LocalDateTime.now().toLocalDate());
                    if (diasPassados < regra.getIntervaloMinimoDias()) {
                        throw new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Beneficiário deve aguardar o intervalo mínimo de " + regra.getIntervaloMinimoDias() + " dias entre atendimentos."
                        );
                    }
                });

        long atendimentosNoMes = atendimentoRepository.countByBeneficiarioIdAndDataEntradaAfter(
                beneficiario.getId(), LocalDateTime.now().minusDays(30)
        );
        if (atendimentosNoMes >= regra.getLimiteAtendimentosPorPessoa()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Limite de " + regra.getLimiteAtendimentosPorPessoa() + " atendimentos no período atingido."
            );
        }

        // 5. Se originado de um Agendamento, valida vínculo e marca como CONCLUIDO
        Agendamento agendamento = null;
        if (dados.agendamentoId() != null) {
            agendamento = agendamentoRepository.findById(dados.agendamentoId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));

            if (!agendamento.getBeneficiario().getId().equals(beneficiario.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O agendamento informado pertence a outro beneficiário.");
            }

            if (agendamento.getStatusAgendamento() == StatusAgendamento.CANCELADO) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível vincular um agendamento cancelado.");
            }

            agendamento.setStatusAgendamento(StatusAgendamento.CONCLUIDO);
            agendamentoRepository.save(agendamento);
        }

        // 6. Cria o Atendimento com dataEntrada atual e status inicial obrigatório AGUARDANDO
        Atendimento atendimento = new Atendimento();
        atendimento.setBeneficiario(beneficiario);
        atendimento.setUsuarioRegistro(operadorEntrada);
        atendimento.setAgendamento(agendamento);
        atendimento.setDataEntrada(LocalDateTime.now());
        atendimento.setStatusLavagem(StatusLavagem.AGUARDANDO);
        atendimento.setPesoKg(dados.pesoKg());
        atendimento.setQuantidadeRoupas(dados.quantidadeRoupas());
        atendimento.setObservacoes(dados.observacoes());

        return AtendimentoSaidaDTO.fromEntity(atendimentoRepository.save(atendimento));
    }

    @Transactional
    public AtendimentoSaidaDTO atualizarStatus(Integer id, StatusLavagem novoStatus, String emailUsuarioLogado) {
        validarUsuarioAtivo(emailUsuarioLogado);

        Atendimento atendimento = atendimentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atendimento não encontrado."));

        if (atendimento.getStatusLavagem() == StatusLavagem.ENTREGUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Atendimento já foi entregue e encerrado. Registros com status ENTREGUE são imutáveis."
            );
        }

        validarTransicaoSequencial(atendimento.getStatusLavagem(), novoStatus);

        atendimento.setStatusLavagem(novoStatus);
        return AtendimentoSaidaDTO.fromEntity(atendimentoRepository.save(atendimento));
    }

    @Transactional
    public AtendimentoSaidaDTO registrarEntrega(Integer id, Integer usuarioEntregaId, String emailUsuarioLogado) {
        Usuario operadorEntrega;
        if (emailUsuarioLogado != null && !emailUsuarioLogado.isBlank()) {
            operadorEntrega = validarUsuarioAtivo(emailUsuarioLogado);
        } else if (usuarioEntregaId != null) {
            operadorEntrega = usuarioRepository.findById(usuarioEntregaId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário responsável pela entrega não encontrado."));
            if (!Boolean.TRUE.equals(operadorEntrega.getAtivo())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário inativo não pode registrar entregas.");
            }
        } else {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário operador não identificado.");
        }

        Atendimento atendimento = atendimentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atendimento não encontrado."));

        if (atendimento.getStatusLavagem() == StatusLavagem.ENTREGUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Este atendimento já foi encerrado como ENTREGUE e não pode ser alterado."
            );
        }

        if (atendimento.getStatusLavagem() != StatusLavagem.PRONTO_PARA_RETIRADA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Entrega bloqueada (RN-06): o atendimento está com status " + atendimento.getStatusLavagem()
                            + ". A devolução só é permitida quando o status for PRONTO_PARA_RETIRADA."
            );
        }

        atendimento.setUsuarioEntrega(operadorEntrega);
        atendimento.setStatusLavagem(StatusLavagem.ENTREGUE);
        atendimento.setDataEntrega(LocalDateTime.now());

        return AtendimentoSaidaDTO.fromEntity(atendimentoRepository.save(atendimento));
    }

    public List<AtendimentoSaidaDTO> listarPainel(StatusLavagem status, LocalDate dataInicio, LocalDate dataFim) {
        LocalDateTime inicio = dataInicio != null ? dataInicio.atStartOfDay() : null;
        LocalDateTime fim = dataFim != null ? dataFim.atTime(LocalTime.MAX) : null;

        return atendimentoRepository.buscarPainelComFiltros(status, inicio, fim).stream()
                .map(AtendimentoSaidaDTO::fromEntity)
                .toList();
    }

    private void validarTransicaoSequencial(StatusLavagem statusAtual, StatusLavagem proximoStatus) {
        if (proximoStatus == StatusLavagem.ENTREGUE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Para finalizar como ENTREGUE, utilize a rota de entrega do atendimento."
            );
        }

        boolean transicaoValida = switch (statusAtual) {
            case AGUARDANDO -> proximoStatus == StatusLavagem.EM_LAVAGEM;
            case EM_LAVAGEM -> proximoStatus == StatusLavagem.EM_SECAGEM;
            case EM_SECAGEM -> proximoStatus == StatusLavagem.PRONTO_PARA_RETIRADA;
            default -> false;
        };

        if (!transicaoValida) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transição inválida de " + statusAtual + " para " + proximoStatus
                            + ". A sequência permitida é: AGUARDANDO -> EM_LAVAGEM -> EM_SECAGEM -> PRONTO_PARA_RETIRADA."
            );
        }
    }

    private Usuario validarUsuarioAtivo(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado.");
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado."));

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário inativo não possui permissão para esta operação.");
        }

        return usuario;
    }

    private RegraAtendimento obterRegra() {
        return regraRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Regras de atendimento não configuradas."));
    }
}
