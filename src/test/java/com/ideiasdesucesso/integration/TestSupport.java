package com.ideiasdesucesso.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Utilitários compartilhados entre os testes de integração para criar usuários e obter tokens.
 */
final class TestSupport {

    private TestSupport() {
    }

    static String registrar(MockMvc mockMvc, ObjectMapper mapper, String nome, String email, String senha)
            throws Exception {
        String body = """
                {"nome":"%s","email":"%s","senha":"%s"}
                """.formatted(nome, email, senha);
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = mapper.readTree(response);
        return node.get("id").asText();
    }

    static String login(MockMvc mockMvc, ObjectMapper mapper, String email, String senha) throws Exception {
        String body = """
                {"email":"%s","senha":"%s"}
                """.formatted(email, senha);
        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("token").asText();
    }

    static String registrarELogar(MockMvc mockMvc, ObjectMapper mapper, String nome, String email, String senha)
            throws Exception {
        registrar(mockMvc, mapper, nome, email, senha);
        return login(mockMvc, mapper, email, senha);
    }

    static String criarIdeia(MockMvc mockMvc, ObjectMapper mapper, String token, String titulo, String descricao)
            throws Exception {
        String body = """
                {"titulo":"%s","descricao":"%s"}
                """.formatted(titulo, descricao);
        String response = mockMvc.perform(post("/api/v1/ideias")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(response).get("id").asText();
    }
}
