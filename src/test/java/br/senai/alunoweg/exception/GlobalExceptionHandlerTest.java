package br.senai.alunoweg.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    record Pedido(@NotBlank String descricao) {
    }

    @RestController
    static class FakeController {
        @PostMapping("/fake")
        void criar(@Valid @RequestBody Pedido pedido) {
        }

        @GetMapping("/conflito")
        void conflito() {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Transição inválida.");
        }

        @GetMapping("/quebra")
        void quebra() {
            throw new IllegalStateException("segredo interno");
        }
    }

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new FakeController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void validacaoRetornaCamposInvalidos() throws Exception {
        mvc.perform(post("/fake").contentType(MediaType.APPLICATION_JSON).content("{\"descricao\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO"))
                .andExpect(jsonPath("$.campos[0].campo").value("descricao"));
    }

    @Test
    void responseStatusExceptionMantemStatusEMensagem() throws Exception {
        mvc.perform(get("/conflito"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("CONFLICT"))
                .andExpect(jsonPath("$.mensagem").value("Transição inválida."));
    }

    @Test
    void erroInesperadoNaoVazaDetalhe() throws Exception {
        mvc.perform(get("/quebra"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("ERRO_INTERNO"))
                .andExpect(jsonPath("$.mensagem").value("Erro inesperado. Tente novamente."));
    }
}
