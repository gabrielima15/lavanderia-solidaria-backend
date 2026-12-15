package br.gov.lavanderiasolidaria.dto.saida;

import br.gov.lavanderiasolidaria.model.RegraAtendimento;

public record RegraAtendimentoSaidaDTO(
        Integer id,
        Integer vagasSimultaneasPorHorario,
        Integer intervaloMinimoDias,
        Double pesoMaximoKg,
        Integer quantidadeMaximaRoupas,
        Integer limiteAtendimentosPorPessoa
) {
    public static RegraAtendimentoSaidaDTO fromEntity(RegraAtendimento regra) {
        return new RegraAtendimentoSaidaDTO(
                regra.getId(),
                regra.getVagasSimultaneasPorHorario(),
                regra.getIntervaloMinimoDias(),
                regra.getPesoMaximoKg(),
                regra.getQuantidadeMaximaRoupas(),
                regra.getLimiteAtendimentosPorPessoa()
        );
    }
}
