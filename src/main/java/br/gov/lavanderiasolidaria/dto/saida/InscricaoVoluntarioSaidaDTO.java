package br.gov.lavanderiasolidaria.dto.saida;

import java.time.LocalDateTime;

import br.gov.lavanderiasolidaria.model.enums.AreaInteresse;
import br.gov.lavanderiasolidaria.model.enums.Disponibilidade;
import br.gov.lavanderiasolidaria.model.enums.StatusInscricao;

public record InscricaoVoluntarioSaidaDTO(
    Integer id,
    String nome,
    String email,
    String telefone,
    AreaInteresse areaInteresse,
    Disponibilidade disponibilidade,
    StatusInscricao status,
    LocalDateTime criadaEm
) {}
