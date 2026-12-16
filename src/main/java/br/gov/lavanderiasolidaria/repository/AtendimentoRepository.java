package br.gov.lavanderiasolidaria.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.gov.lavanderiasolidaria.model.Atendimento;
import br.gov.lavanderiasolidaria.model.enums.StatusLavagem;

public interface AtendimentoRepository extends JpaRepository<Atendimento, Integer> {

    List<Atendimento> findByStatus(StatusLavagem status);

    long countByStatus(StatusLavagem status);

    boolean existsByAgendamentoId(Integer agendamentoId);

    @Query("""
        SELECT a FROM Atendimento a
        LEFT JOIN FETCH a.beneficiario
        LEFT JOIN FETCH a.agendamento
        LEFT JOIN FETCH a.responsavelEntrada
        LEFT JOIN FETCH a.responsavelEntrega
        """)
    List<Atendimento> findAllWithBeneficiario();

    Optional<Atendimento> findTopByBeneficiarioIdOrderByDataEntradaDesc(Integer beneficiarioId);
}
