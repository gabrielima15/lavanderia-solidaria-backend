package br.gov.lavanderiasolidaria.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.gov.lavanderiasolidaria.model.Agendamento;
import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Integer> {

    List<Agendamento> findByStatus(StatusAgendamento status);

    List<Agendamento> findByDataHoraInicioBetween(LocalDateTime inicio, LocalDateTime fim);

    @Query("""
        SELECT a FROM Agendamento a
        LEFT JOIN FETCH a.beneficiario
        LEFT JOIN FETCH a.usuarioRegistro
        """)
    java.util.List<br.gov.lavanderiasolidaria.model.Agendamento> findAllWithBeneficiario();

    @Query("""
        SELECT COUNT(a)
        FROM Agendamento a
        WHERE a.status = br.gov.lavanderiasolidaria.model.enums.StatusAgendamento.AGENDADO
          AND a.dataHoraInicio < :fim
          AND a.dataHoraFim > :inicio
        """)
    long contarReservasAtivasNoIntervalo(
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim
    );

    @Query("""
        SELECT CASE WHEN COUNT(a) < :limiteVagas THEN TRUE ELSE FALSE END
        FROM Agendamento a
        WHERE a.status = br.gov.lavanderiasolidaria.model.enums.StatusAgendamento.AGENDADO
          AND a.dataHoraInicio < :fim
          AND a.dataHoraFim > :inicio
        """)
    boolean existeDisponibilidadeNoIntervalo(
        @Param("inicio") LocalDateTime inicio,
        @Param("fim") LocalDateTime fim,
        @Param("limiteVagas") int limiteVagas
    );
}
