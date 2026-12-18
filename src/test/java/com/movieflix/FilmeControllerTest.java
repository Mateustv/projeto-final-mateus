package com.movieflix;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FilmeControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper mapper;

    private long criarFilme() throws Exception {
        String corpo = mockMvc.perform(post("/filmes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Central do Brasil\",\"genero\":\"Drama\",\"ano\":1998}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(corpo).get("id").asLong();
    }

    @Test
    void deveListarFilmes() throws Exception {
        mockMvc.perform(get("/filmes")).andExpect(status().isOk());
    }

    @Test
    void deveCadastrarFilmeEAvaliar() throws Exception {
        long id = criarFilme();

        mockMvc.perform(post("/filmes/" + id + "/avaliacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"ana\",\"nota\":5}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/filmes/" + id + "/avaliacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.media").value(5.0));
    }

    @Test
    void deveRejeitarNotaInvalida() throws Exception {
        long id = criarFilme();

        mockMvc.perform(post("/filmes/" + id + "/avaliacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"ana\",\"nota\":9}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/filmes/" + id + "/avaliacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\":4}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar404ParaFilmeInexistente() throws Exception {
        mockMvc.perform(post("/filmes/999999/avaliacoes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuario\":\"ana\",\"nota\":3}"))
                .andExpect(status().isNotFound());
    }
}
