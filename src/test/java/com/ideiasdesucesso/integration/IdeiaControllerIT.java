package com.ideiasdesucesso.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class IdeiaControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper mapper;

    private static final String DESC = "Descricao com mais de vinte caracteres para passar na validacao";

    @Test
    void criarIdeiaAutenticadoRetorna201() throws Exception {
        String token = TestSupport.registrarELogar(mockMvc, mapper, "Eva", "eva@email.com", "senha1234");
        String body = """
                {"titulo":"Minha ideia","descricao":"%s"}
                """.formatted(DESC);
        mockMvc.perform(post("/api/v1/ideias")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Minha ideia"))
                .andExpect(jsonPath("$.totalVotos").value(0));
    }

    @Test
    void criarIdeiaSemAutenticacaoRetorna401() throws Exception {
        String body = """
                {"titulo":"Sem auth","descricao":"%s"}
                """.formatted(DESC);
        mockMvc.perform(post("/api/v1/ideias")
                        .contentType("application/json").content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listarIdeiasRetorna200() throws Exception {
        mockMvc.perform(get("/api/v1/ideias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void buscarIdeiaInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/api/v1/ideias/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void votarEmIdeiaDeOutroUsuarioRetorna200() throws Exception {
        String tokenAutor = TestSupport.registrarELogar(mockMvc, mapper, "Fred", "fred@email.com", "senha1234");
        String ideiaId = TestSupport.criarIdeia(mockMvc, mapper, tokenAutor, "Ideia votavel", DESC);
        String tokenVotante = TestSupport.registrarELogar(mockMvc, mapper, "Gina", "gina@email.com", "senha1234");

        mockMvc.perform(post("/api/v1/ideias/" + ideiaId + "/votar")
                        .header("Authorization", "Bearer " + tokenVotante))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVotos").value(1));
    }

    @Test
    void votarNaPropriaIdeiaRetorna400() throws Exception {
        String token = TestSupport.registrarELogar(mockMvc, mapper, "Hugo", "hugo@email.com", "senha1234");
        String ideiaId = TestSupport.criarIdeia(mockMvc, mapper, token, "Ideia propria", DESC);

        mockMvc.perform(post("/api/v1/ideias/" + ideiaId + "/votar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void votarDuasVezesRetorna409() throws Exception {
        String tokenAutor = TestSupport.registrarELogar(mockMvc, mapper, "Ivo", "ivo@email.com", "senha1234");
        String ideiaId = TestSupport.criarIdeia(mockMvc, mapper, tokenAutor, "Ideia dupla", DESC);
        String tokenVotante = TestSupport.registrarELogar(mockMvc, mapper, "Joana", "joana@email.com", "senha1234");

        mockMvc.perform(post("/api/v1/ideias/" + ideiaId + "/votar")
                .header("Authorization", "Bearer " + tokenVotante)).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/ideias/" + ideiaId + "/votar")
                        .header("Authorization", "Bearer " + tokenVotante))
                .andExpect(status().isConflict());
    }

    @Test
    void removerIdeiaComoDonoRetorna204() throws Exception {
        String token = TestSupport.registrarELogar(mockMvc, mapper, "Kim", "kim@email.com", "senha1234");
        String ideiaId = TestSupport.criarIdeia(mockMvc, mapper, token, "Ideia remover", DESC);

        mockMvc.perform(delete("/api/v1/ideias/" + ideiaId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void removerIdeiaDeOutroUsuarioRetorna403() throws Exception {
        String tokenDono = TestSupport.registrarELogar(mockMvc, mapper, "Leo", "leo@email.com", "senha1234");
        String ideiaId = TestSupport.criarIdeia(mockMvc, mapper, tokenDono, "Ideia alheia", DESC);
        String tokenOutro = TestSupport.registrarELogar(mockMvc, mapper, "Mia", "mia@email.com", "senha1234");

        mockMvc.perform(delete("/api/v1/ideias/" + ideiaId)
                        .header("Authorization", "Bearer " + tokenOutro))
                .andExpect(status().isForbidden());
    }
}
