package br.gov.lavanderiasolidaria.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.gov.lavanderiasolidaria.dto.entrada.RegraAtendimentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.RegraAtendimentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.RegraAtendimento;
import br.gov.lavanderiasolidaria.repository.RegraAtendimentoRepository;

@Service
public class RegraAtendimentoService {

    private final RegraAtendimentoRepository regraRepository;

    public RegraAtendimentoService(RegraAtendimentoRepository regraRepository) {
        this.regraRepository = regraRepository;
    }

    public RegraAtendimentoSaidaDTO buscarRegraVigente() {
        RegraAtendimento regra = regraRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nenhuma regra de atendimento foi parametrizada ainda."
                ));

        return RegraAtendimentoSaidaDTO.fromEntity(regra);
    }

    @Transactional
    public RegraAtendimentoSaidaDTO salvarOuAtualizar(RegraAtendimentoEntradaDTO dados) {
        // Atualiza o registro existente da unidade ou instancia o primeiro caso ainda não exista
        RegraAtendimento regra = regraRepository.findAll().stream().findFirst()
                .orElseGet(RegraAtendimento::new);

        regra.setVagasSimultaneasPorHorario(dados.vagasSimultaneasPorHorario());
        regra.setIntervaloMinimoDias(dados.intervaloMinimoDias());
        regra.setPesoMaximoKg(dados.pesoMaximoKg());
        regra.setQuantidadeMaximaRoupas(dados.quantidadeMaximaRoupas());
        regra.setLimiteAtendimentosPorPessoa(dados.limiteAtendimentosPorPessoa());

        return RegraAtendimentoSaidaDTO.fromEntity(regraRepository.save(regra));
    }

    @Transactional
    public RegraAtendimentoSaidaDTO atualizarPorId(Integer id, RegraAtendimentoEntradaDTO dados) {
        RegraAtendimento regra = regraRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Regra de atendimento não encontrada."
                ));

        regra.setVagasSimultaneasPorHorario(dados.vagasSimultaneasPorHorario());
        regra.setIntervaloMinimoDias(dados.intervaloMinimoDias());
        regra.setPesoMaximoKg(dados.pesoMaximoKg());
        regra.setQuantidadeMaximaRoupas(dados.quantidadeMaximaRoupas());
        regra.setLimiteAtendimentosPorPessoa(dados.limiteAtendimentosPorPessoa());

        return RegraAtendimentoSaidaDTO.fromEntity(regraRepository.save(regra));
    }
}
