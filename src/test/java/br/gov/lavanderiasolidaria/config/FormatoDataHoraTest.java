package br.gov.lavanderiasolidaria.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

import br.gov.lavanderiasolidaria.dto.entrada.AgendamentoEntradaDTO;
import br.gov.lavanderiasolidaria.dto.saida.AgendamentoSaidaDTO;
import br.gov.lavanderiasolidaria.model.enums.StatusAgendamento;

class FormatoDataHoraTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void desserializaDataHoraNoFormatoIso8601Definido() throws Exception {
        String json = """
            {"dataHoraInicio":"2027-01-20T09:30:00","dataHoraFim":"2027-01-20T10:30:00",\
            "beneficiarioId":1,"usuarioId":2}
            """;
        AgendamentoEntradaDTO dto = mapper.readValue(json, AgendamentoEntradaDTO.class);
        assertEquals(LocalDateTime.of(2027, 1, 20, 9, 30), dto.dataHoraInicio());
    }

    @Test
    void serializaDataHoraSemDeslocamentoDeFuso() throws Exception {
        LocalDateTime inicio = LocalDateTime.of(2027, 1, 20, 9, 30);
        AgendamentoSaidaDTO dto = new AgendamentoSaidaDTO(
            1, inicio, inicio.plusHours(1), StatusAgendamento.AGENDADO, inicio, 2, 3
        );
        String json = mapper.writeValueAsString(dto);
        org.junit.jupiter.api.Assertions.assertTrue(json.contains("\"dataHoraInicio\":\"2027-01-20T09:30:00\""));
        org.junit.jupiter.api.Assertions.assertTrue(json.contains("\"dataHoraFim\":\"2027-01-20T10:30:00\""));
    }
}
