package br.gov.lavanderiasolidaria.dto.saida;

import java.time.LocalDateTime;

import br.gov.lavanderiasolidaria.model.Atendimento;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;

public record AtendimentoSaidaDTO(
        Integer id,
        LocalDateTime dataEntrada,
        Integer quantidadeRoupas,
        Double pesoKg,
        StatusLavagem statusLavagem,
        boolean destaqueRetirada,
        LocalDateTime dataEntrega,
        String observacoes,
        Integer beneficiarioId,
        String beneficiarioNome,
        Integer agendamentoId,
        Integer usuarioRegistroId,
        String usuarioRegistroNome,
        Integer usuarioEntregaId,
        String usuarioEntregaNome
) {
    public static AtendimentoSaidaDTO fromEntity(Atendimento a) {
        return new AtendimentoSaidaDTO(
                a.getId(),
                a.getDataEntrada(),
                a.getQuantidadeRoupas(),
                a.getPesoKg(),
                a.getStatusLavagem(),
                a.getStatusLavagem() == StatusLavagem.PRONTO_PARA_RETIRADA,
                a.getDataEntrega(),
                a.getObservacoes(),
                a.getBeneficiario().getId(),
                a.getBeneficiario().getNome(),
                a.getAgendamento() != null ? a.getAgendamento().getId() : null,
                a.getUsuarioRegistro().getId(),
                a.getUsuarioRegistro().getNome(),
                a.getUsuarioEntrega() != null ? a.getUsuarioEntrega().getId() : null,
                a.getUsuarioEntrega() != null ? a.getUsuarioEntrega().getNome() : null
        );
    }
}
