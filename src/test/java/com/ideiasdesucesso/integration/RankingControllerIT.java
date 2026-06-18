package com.ideiasdesucesso.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RankingControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper mapper;

    private static final String DESC = "Descricao com mais de vinte caracteres para validacao";

    @Test
    void rankingIdeiasRetornaOrdenadoPorVotos() throws Exception {
        String autor = TestSupport.registrarELogar(mockMvc, mapper, "Nara", "nara@email.com", "senha1234");
        String ideiaPopular = TestSupport.criarIdeia(mockMvc, mapper, autor, "Popular", DESC);
        TestSupport.criarIdeia(mockMvc, mapper, autor, "Menos popular", DESC);

        String v1 = TestSupport.registrarELogar(mockMvc, mapper, "Otto", "otto@email.com", "senha1234");
        String v2 = TestSupport.registrarELogar(mockMvc, mapper, "Paula", "paula@email.com", "senha1234");
        mockMvc.perform(post("/api/v1/ideias/" + ideiaPopular + "/votar")
                .header("Authorization", "Bearer " + v1)).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/ideias/" + ideiaPopular + "/votar")
                .header("Authorization", "Bearer " + v2)).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/ranking/ideias?limit=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Popular"))
                .andExpect(jsonPath("$[0].totalVotos").value(2));
    }

    @Test
    void rankingUsuariosRetornaContribuintes() throws Exception {
        String autor = TestSupport.registrarELogar(mockMvc, mapper, "Rita", "rita@email.com", "senha1234");
        String ideia = TestSupport.criarIdeia(mockMvc, mapper, autor, "Ideia da Rita", DESC);
        String votante = TestSupport.registrarELogar(mockMvc, mapper, "Suzy", "suzy@email.com", "senha1234");
        mockMvc.perform(post("/api/v1/ideias/" + ideia + "/votar")
                .header("Authorization", "Bearer " + votante)).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/ranking/usuarios?limit=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].totalVotosRecebidos").value(1));
    }
}
