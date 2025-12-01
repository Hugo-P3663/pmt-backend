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
class ParticipationIntegrationTest {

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

    private void addParticipation(String actorId, String projetId, String utilisateurId, String role) throws Exception {
        mvc.perform(post("/api/participations/projets/{projetId}/utilisateurs/{utilisateurId}", projetId, utilisateurId)
                        .header("X-User-Id", actorId)
                        .param("role", role))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Participations: add, list by projet/utilisateur, change role, remove")
    void participations_end_to_end() throws Exception {
        String uniq = String.valueOf(System.nanoTime());

        String adminEmail = "admin+"+uniq+"@example.com";
        String adminId = register(adminEmail, "admin_"+uniq, "Secret#123");
        String projetId = createProject(adminId, "P-PART-"+uniq);

        String u1 = register("u1+"+uniq+"@example.com", "u1_"+uniq, "Secret#123");
        String u2 = register("u2+"+uniq+"@example.com", "u2_"+uniq, "Secret#123");

        addParticipation(adminId, projetId, u1, "membre");
        addParticipation(adminId, projetId, u2, "observateur");

        String byProjet = mvc.perform(get("/api/participations/projets/{projetId}", projetId)
                        .header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode arrProjet = om.readTree(byProjet);
        assertThat(arrProjet.isArray()).isTrue();
        assertThat(arrProjet.size()).isGreaterThanOrEqualTo(2);
        List<String> userIds = arrProjet.findValues("utilisateur").stream()
                .map(n -> n.get("id").asText()).toList();
        assertThat(userIds).contains(u1, u2);

        String byUser = mvc.perform(get("/api/participations/utilisateurs/{utilisateurId}", u1)
                        .header("X-User-Id", u1))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode arrUser = om.readTree(byUser);
        assertThat(arrUser.isArray()).isTrue();
        assertThat(arrUser.size()).isGreaterThanOrEqualTo(1);
        assertThat(arrUser.get(0).path("utilisateur").path("id").asText()).isEqualTo(u1);

        mvc.perform(patch("/api/participations/projets/{projetId}/utilisateurs/{utilisateurId}/role", projetId, u2)
                        .header("X-User-Id", adminId)
                        .param("role", "membre"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        mvc.perform(delete("/api/participations/projets/{projetId}/utilisateurs/{utilisateurId}", projetId, u2)
                        .header("X-User-Id", adminId))
                .andExpect(status().isNoContent());

        String byProjet2 = mvc.perform(get("/api/participations/projets/{projetId}", projetId)
                        .header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode after = om.readTree(byProjet2);
        List<String> userIdsAfter = after.findValues("utilisateur").stream()
                .map(n -> n.get("id").asText()).toList();
        assertThat(userIdsAfter).contains(u1);
        assertThat(userIdsAfter).doesNotContain(u2);
    }
}
