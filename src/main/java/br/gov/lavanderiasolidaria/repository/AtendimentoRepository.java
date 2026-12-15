package br.gov.lavanderiasolidaria.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.gov.lavanderiasolidaria.model.Atendimento;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;

public interface AtendimentoRepository extends JpaRepository<Atendimento, Integer> {

    long countByDataEntregaIsNull();

    Optional<Atendimento> findFirstByBeneficiarioIdOrderByDataEntradaDesc(Integer beneficiarioId);

    long countByBeneficiarioIdAndDataEntradaAfter(Integer beneficiarioId, LocalDateTime dataInicio);

    @Query("""
        SELECT a FROM Atendimento a
        WHERE (:status IS NULL OR a.statusLavagem = :status)
          AND (:dataInicio IS NULL OR a.dataEntrada >= :dataInicio)
          AND (:dataFim IS NULL OR a.dataEntrada <= :dataFim)
        ORDER BY
          CASE WHEN a.statusLavagem = br.gov.lavanderiasolidaria.model.enums.StatusLavagem.PRONTO_PARA_RETIRADA THEN 0 ELSE 1 END,
          a.dataEntrada DESC
    """)
    List<Atendimento> buscarPainelComFiltros(
            @Param("status") StatusLavagem status,
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim
    );
}
