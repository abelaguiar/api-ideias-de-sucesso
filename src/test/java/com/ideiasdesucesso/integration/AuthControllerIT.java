package com.ideiasdesucesso.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerIT extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper mapper;

    @Test
    void registrarComDadosValidosRetorna201() throws Exception {
        String body = """
                {"nome":"Ana","email":"ana@email.com","senha":"senha1234"}
                """;
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@email.com"))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void registrarComEmailDuplicadoRetorna409() throws Exception {
        String body = """
                {"nome":"Bia","email":"bia@email.com","senha":"senha1234"}
                """;
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType("application/json").content(body)).andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType("application/json").content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void registrarComCamposInvalidosRetorna422() throws Exception {
        String body = """
                {"nome":"","email":"invalido","senha":"123"}
                """;
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType("application/json").content(body))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void loginComCredenciaisCorretasRetorna200() throws Exception {
        TestSupport.registrar(mockMvc, mapper, "Carlos", "carlos@email.com", "senha1234");
        String body = """
                {"email":"carlos@email.com","senha":"senha1234"}
                """;
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json").content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.tipo").value("Bearer"));
    }

    @Test
    void loginComSenhaErradaRetorna401() throws Exception {
        TestSupport.registrar(mockMvc, mapper, "Dora", "dora@email.com", "senha1234");
        String body = """
                {"email":"dora@email.com","senha":"errada99"}
                """;
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType("application/json").content(body))
                .andExpect(status().isUnauthorized());
    }
}
