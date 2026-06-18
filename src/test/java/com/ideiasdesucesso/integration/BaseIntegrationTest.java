package com.ideiasdesucesso.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
public abstract class BaseIntegrationTest {

    /**
     * Singleton container: iniciado uma única vez por JVM e reutilizado por todas as
     * classes de teste. Evita que o container seja reiniciado entre classes enquanto o
     * contexto Spring (em cache) ainda aponta para a porta antiga.
     */
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("ideias_test")
            .withUsername("test")
            .withPassword("test");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void configurarPropriedades(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("jwt.secret", () -> "secret-de-teste-integracao-com-32-bytes!!");
        registry.add("jwt.expiration", () -> "3600000");
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void limparBaseDeDados() {
        // CASCADE remove ideias e votos via FK ON DELETE CASCADE, garantindo isolamento.
        jdbcTemplate.execute("TRUNCATE TABLE usuarios CASCADE");
    }
}
