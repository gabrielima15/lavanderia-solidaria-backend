package br.gov.lavanderiasolidaria.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import br.gov.lavanderiasolidaria.model.Beneficiario;

public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Integer> {

    boolean existsByDocumentoIdentificacao(String documentoIdentificacao);

    boolean existsByDocumentoIdentificacaoAndIdNot(String documentoIdentificacao, Integer id);

    List<Beneficiario> findByNomeContainingIgnoreCase(String nome);

    List<Beneficiario> findByDocumentoIdentificacao(String documentoIdentificacao);

}
