package br.gov.lavanderiasolidaria.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import br.gov.lavanderiasolidaria.model.RegraAtendimento;

public interface RegraAtendimentoRepository extends JpaRepository<RegraAtendimento, Integer> {

    // Busca a regra principal configurada no sistema
    Optional<RegraAtendimento> findFirstByOrderByIdAsc();
}