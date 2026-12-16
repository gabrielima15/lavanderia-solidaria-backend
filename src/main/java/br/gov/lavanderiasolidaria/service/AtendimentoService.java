package br.gov.lavanderiasolidaria.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.AtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.model.Atendimento;
import br.gov.lavanderiasolidaria.model.Beneficiario;
import br.gov.lavanderiasolidaria.model.RegraAtendimento;
import br.gov.lavanderiasolidaria.model.Usuario;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;
import br.gov.lavanderiasolidaria.repository.AtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.AgendamentoRepository;
import br.gov.lavanderiasolidaria.repository.BeneficiarioRepository;
import br.gov.lavanderiasolidaria.repository.RegraAtendimentoRepository;
import br.gov.lavanderiasolidaria.repository.UsuarioRepository;

@Service
public class AtendimentoService {

    private final AtendimentoRepository atendimentoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final BeneficiarioRepository beneficiarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final RegraAtendimentoRepository regraRepository;
    private final int maquinasDisponiveis;

    public AtendimentoService(
        AtendimentoRepository atendimentoRepository,
        AgendamentoRepository agendamentoRepository,
        BeneficiarioRepository beneficiarioRepository,
        UsuarioRepository usuarioRepository,
        RegraAtendimentoRepository regraRepository,
        @Value("${lavanderia.maquinas-disponiveis:2}") int maquinasDisponiveis
    ) {
        this.atendimentoRepository = atendimentoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.beneficiarioRepository = beneficiarioRepository;
        this.usuarioRepository = usuarioRepository;
        this.regraRepository = regraRepository;
        this.maquinasDisponiveis = maquinasDisponiveis;
    }

    @Transactional
    public Atendimento registrarEntrada(AtendimentoEntradaDTO dados) {
        Beneficiario beneficiario = beneficiarioRepository.findById(dados.beneficiarioId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Beneficiário não encontrado."));
        Usuario responsavel = usuarioRepository.findById(dados.usuarioRegistroId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Responsável pela entrada não encontrado."));
        RegraAtendimento regra = obterRegra();

        if (dados.pesoKg() == null && dados.quantidadeRoupas() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o peso ou a quantidade de roupas.");
        }
        if (regra.getPesoMaximoKg() == null || regra.getQuantidadeMaximaRoupas() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Os limites de atendimento não estão configurados.");
        }
        if (dados.pesoKg() != null && dados.pesoKg() > regra.getPesoMaximoKg()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O peso informado excede o limite permitido.");
        }
        if (dados.quantidadeRoupas() != null
            && dados.quantidadeRoupas() > regra.getQuantidadeMaximaRoupas()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade de roupas excede o limite permitido.");
        }

        br.gov.lavanderiasolidaria.model.Agendamento agendamento = null;
        if (dados.agendamentoId() != null) {
            agendamento = agendamentoRepository.findById(dados.agendamentoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado."));
            if (!agendamento.getBeneficiario().getId().equals(beneficiario.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O agendamento não pertence ao beneficiário informado.");
            }
            if (agendamento.getStatus() == br.gov.lavanderiasolidaria.model.enums.StatusAgendamento.CANCELADO
                || agendamento.getStatus() == br.gov.lavanderiasolidaria.model.enums.StatusAgendamento.CONCLUIDO) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Este agendamento não aceita entrada.");
            }
            if (atendimentoRepository.existsByAgendamentoId(agendamento.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A entrada deste agendamento já foi registrada.");
            }
        }

        Atendimento atendimento = Atendimento.builder()
            .dataEntrada(LocalDateTime.now())
            .quantidadeRoupas(dados.quantidadeRoupas())
            .pesoKg(dados.pesoKg())
            .status(StatusLavagem.AGUARDANDO)
            .observacoes(dados.observacoes())
            .beneficiario(beneficiario)
            .agendamento(agendamento)
            .responsavelEntrada(responsavel)
            .build();

        return atendimentoRepository.save(atendimento);
    }

    @Transactional
    public Atendimento atualizarStatus(Integer atendimentoId, StatusLavagem novoStatus) {
        Atendimento atendimento = buscar(atendimentoId);
        StatusLavagem atual = atendimento.getStatus();

        boolean proximoPasso =
            (atual == StatusLavagem.AGUARDANDO && novoStatus == StatusLavagem.EM_LAVAGEM)
            || (atual == StatusLavagem.EM_LAVAGEM && novoStatus == StatusLavagem.EM_SECAGEM)
            || (atual == StatusLavagem.EM_SECAGEM && novoStatus == StatusLavagem.PRONTO_PARA_RETIRADA);

        if (!proximoPasso) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Transição de status inválida para o fluxo de lavagem."
            );
        }

        if (novoStatus == StatusLavagem.EM_LAVAGEM
            && atendimentoRepository.countByStatus(StatusLavagem.EM_LAVAGEM) >= maquinasDisponiveis) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Todas as máquinas estão ocupadas."
            );
        }

        atendimento.setStatus(novoStatus);
        return atendimentoRepository.save(atendimento);
    }

    @Transactional
    public Atendimento registrarEntrega(Integer atendimentoId, Integer responsavelEntregaId) {
        Atendimento atendimento = buscar(atendimentoId);
        if (atendimento.getStatus() != StatusLavagem.PRONTO_PARA_RETIRADA) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "A entrega só pode ser registrada quando o atendimento estiver pronto para retirada."
            );
        }

        Usuario responsavel = usuarioRepository.findById(responsavelEntregaId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Responsável pela entrega não encontrado."));

        atendimento.setResponsavelEntrega(responsavel);
        atendimento.setDataEntrega(LocalDateTime.now());
        atendimento.setStatus(StatusLavagem.ENTREGUE);
        return atendimentoRepository.save(atendimento);
    }

    private Atendimento buscar(Integer id) {
        return atendimentoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Atendimento não encontrado."));
    }

    private RegraAtendimento obterRegra() {
        return regraRepository.findAll().stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.CONFLICT, "As regras de atendimento ainda não foram configuradas."
            ));
    }
}
