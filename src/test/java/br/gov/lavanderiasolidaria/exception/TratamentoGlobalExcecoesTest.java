package br.gov.lavanderiasolidaria.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

class TratamentoGlobalExcecoesTest {

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ControladorTeste())
            .setControllerAdvice(new TratamentoGlobalExcecoes())
            .build();
    }

    @Test
    void padronizaErroDeRequisicaoInvalida() throws Exception {
        mockMvc.perform(get("/teste/400"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.mensagem").value("Dados inválidos enviados."))
            .andExpect(jsonPath("$.caminho").value("/teste/400"));
    }

    @Test
    void padronizaErroDeRecursoNaoEncontrado() throws Exception {
        mockMvc.perform(get("/teste/404"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.mensagem").value("Registro não encontrado."));
    }

    @Test
    void padronizaErroDeConflito() throws Exception {
        mockMvc.perform(get("/teste/409"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.mensagem").value("Operação em conflito."));
    }

    @RestController
    static class ControladorTeste {
        @GetMapping("/teste/400")
        void erro400() { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados inválidos enviados."); }
        @GetMapping("/teste/404")
        void erro404() { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro não encontrado."); }
        @GetMapping("/teste/409")
        void erro409() { throw new ResponseStatusException(HttpStatus.CONFLICT, "Operação em conflito."); }
    }
}
