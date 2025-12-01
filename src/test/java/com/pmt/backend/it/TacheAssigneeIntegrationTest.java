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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class TacheAssigneeIntegrationTest {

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
        String res = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode n = om.readTree(res);
        assertThat(n.hasNonNull("id")).isTrue();
        return n.get("id").asText();
    }

    private String createProject(String actorId, String nom) throws Exception {
        String body = """
            { "nom":"%s" }
        """.formatted(nom);
        String res = mvc.perform(post("/api/projets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("X-User-Id", actorId))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode n = om.readTree(res);
        assertThat(n.hasNonNull("id")).isTrue();
        return n.get("id").asText();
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
        var result = mvc.perform(post("/api/taches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("X-User-Id", actorId))
                .andReturn();
        int status = result.getResponse().getStatus();
        if (status != 200 && status != 201) {
            throw new AssertionError("Expected 200/201, got " + status + " body=" + result.getResponse().getContentAsString());
        }
        String res = result.getResponse().getContentAsString();
        JsonNode n = om.readTree(res);
        assertThat(n.hasNonNull("id")).isTrue();
        return n.get("id").asText();
    }

    private void addParticipation(String actorId, String projetId, String utilisateurId, String role) throws Exception {
        mvc.perform(post("/api/participations/projets/{projetId}/utilisateurs/{utilisateurId}", projetId, utilisateurId)
                        .header("X-User-Id", actorId)
                        .param("role", role))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Assigner un utilisateur à une tâche puis lister côté tâche et côté utilisateur")
    void assign_and_list() throws Exception {
        String uniq = String.valueOf(System.nanoTime());

        String adminId = register("admin+"+uniq+"@example.com", "admin_"+uniq, "Secret#123");
        String projetId = createProject(adminId, "P-ASS-"+uniq);

        String tacheId = createTask(adminId, projetId, "T-A1-"+uniq);

        String u1 = register("u1+"+uniq+"@example.com", "u1_"+uniq, "Secret#123");
        String u2 = register("u2+"+uniq+"@example.com", "u2_"+uniq, "Secret#123");

        addParticipation(adminId, projetId, u1, "membre");
        addParticipation(adminId, projetId, u2, "observateur");

        mvc.perform(post("/api/taches/{tacheId}/assignees/{utilisateurId}", tacheId, u1)
                        .header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        mvc.perform(post("/api/taches/{tacheId}/assignees/{utilisateurId}", tacheId, u2)
                        .header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        String byTask = mvc.perform(get("/api/taches/{tacheId}/assignees", tacheId)
                        .header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode arrTask = om.readTree(byTask);
        assertThat(arrTask.isArray()).isTrue();
        List<String> userIds = arrTask.findValues("utilisateur").stream()
                .map(n -> n.get("id").asText()).toList();
        assertThat(userIds).contains(u1, u2);
    }
}
