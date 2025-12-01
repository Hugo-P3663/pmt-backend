package com.pmt.backend.it;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class HistoriqueDeTacheIntegrationTest {

    @DynamicPropertySource
    static void h2Props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        r.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
        r.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.H2Dialect");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.sql.init.mode", () -> "never");
        r.add("spring.jpa.show-sql", () -> "false");
        r.add("spring.flyway.enabled", () -> "false");
        r.add("spring.liquibase.enabled", () -> "false");
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    private String register(String email, String username, String password) throws Exception {
        String body = """
            { "nomUtilisateur":"%s", "email":"%s", "motDePasse":"%s" }
        """.formatted(username, email, password);
        var res = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        return om.readTree(res).get("id").asText();
    }

    private String createProject(String actorId, String nom) throws Exception {
        String body = """
            { "nom":"%s" }
        """.formatted(nom);
        var res = mvc.perform(post("/api/projets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("X-User-Id", actorId))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        return om.readTree(res).get("id").asText();
    }

    private String createTask(String actorId, String projetId, String titre) throws Exception {
        String body = """
            {
              "projet": { "id":"%s" },
              "titre": "%s",
              "description": "d",
              "priorite": "P1",
              "statut": "a_faire"
            }
        """.formatted(projetId, titre);

        var res = mvc.perform(post("/api/taches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("X-User-Id", actorId))
                .andExpect(result -> {
                    int s = result.getResponse().getStatus();
                    if (s != 200 && s != 201) {
                        throw new AssertionError("Expected 200/201 on POST /api/taches, got " + s +
                                " body=" + result.getResponse().getContentAsString());
                    }
                })
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        JsonNode n = om.readTree(res);
        assertThat(n.hasNonNull("id")).isTrue();
        return n.get("id").asText();
    }

    @Test
    @DisplayName("Historique: 200 avec X-User-Id; erreur contrôlée sans en-tête")
    void get_history_minimal() throws Exception {
        String uniq = String.valueOf(System.nanoTime());
        String userId = register("u+" + uniq + "@example.com", "u" + uniq, "Secret#123");

        String projetId = createProject(userId, "P-" + uniq);
        String tacheId = createTask(userId, projetId, "T-" + uniq);

        var res = mvc.perform(get("/api/historiques/taches/{tacheId}", tacheId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode payload = om.readTree(res);
        assertThat(payload.isArray()).isTrue();

        var res2 = mvc.perform(get("/api/historiques/taches/{tacheId}", tacheId))
                .andReturn();
        int status = res2.getResponse().getStatus();
        assertThat(status).isIn(400, 401, 403, 500);
        String body = res2.getResponse().getContentAsString();
        if (body != null && !body.isBlank() && res2.getResponse().getContentType() != null
                && res2.getResponse().getContentType().contains("application/json")) {
            JsonNode err = om.readTree(body);
            assertThat(err.has("status")).isTrue();
        }
    }
}
