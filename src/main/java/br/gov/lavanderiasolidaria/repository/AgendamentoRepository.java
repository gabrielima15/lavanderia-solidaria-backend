package br.gov.lavanderiasolidaria.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.lavanderiasolidaria.model.Agendamento;
import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Integer> {

    // 1. Conta agendamentos confirmados (AGENDADO) sobrepostos na faixa horária
    long countByStatusAgendamentoAndDataHoraInicioLessThanAndDataHoraFimGreaterThan(
            StatusAgendamento status,
            LocalDateTime fim,
            LocalDateTime inicio
    );

    // 2. Verifica se o beneficiário já possui AGENDADO ou FILA_DE_ESPERA na mesma data
    boolean existsByBeneficiarioIdAndStatusAgendamentoInAndDataHoraInicioBetween(
            Integer beneficiarioId,
            Collection<StatusAgendamento> statuses,
            LocalDateTime inicioDoDia,
            LocalDateTime fimDoDia
    );

    // 3. Busca último agendamento válido (ignora CANCELADO e FILA_DE_ESPERA ao calcular intervalo mínimo)
    Optional<Agendamento> findFirstByBeneficiarioIdAndStatusAgendamentoNotInOrderByDataHoraInicioDesc(
            Integer beneficiarioId,
            Collection<StatusAgendamento> statusesIgnorados
    );

    // 4. Lista a fila de espera por ordem de chegada
    List<Agendamento> findByStatusAgendamentoOrderByCriadoEmAsc(StatusAgendamento status);
}
