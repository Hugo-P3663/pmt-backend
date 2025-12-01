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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class UtilisateurIntegrationTest {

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

    private String createUserReturningId(String email, String username) throws Exception {
        var res = mvc.perform(post("/api/utilisateurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "email":"%s", "nomUtilisateur":"%s", "motDePasseHash":"Secret#123" }
                        """.formatted(email, username)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode node = om.readTree(res);
        assertThat(node.hasNonNull("id")).isTrue();
        assertThat(node.path("email").asText()).isEqualTo(email);
        assertThat(node.path("nomUtilisateur").asText()).isEqualTo(username);
        return node.get("id").asText();
    }

    @Test
    @DisplayName("Créer un utilisateur puis le relire par id")
    void create_then_get_by_id() throws Exception {
        String uniq = String.valueOf(System.nanoTime());
        String email = "u"+uniq+"@example.com";
        String id = createUserReturningId(email, "u"+uniq);

        var res = mvc.perform(get("/api/utilisateurs/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        JsonNode n = om.readTree(res);
        assertThat(n.get("id").asText()).isEqualTo(id);
        assertThat(n.get("email").asText()).isEqualTo(email);
    }

    @Test
    @DisplayName("Chercher par email retourne l’utilisateur (objet ou liste)")
    void find_by_email() throws Exception {
        String uniq = String.valueOf(System.nanoTime());
        String email = "search"+uniq+"@example.com";
        String id = createUserReturningId(email, "search"+uniq);

        var res = mvc.perform(get("/api/utilisateurs")
                        .param("email", email))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        JsonNode arrayOrObj = om.readTree(res);
        if (arrayOrObj.isArray()) {
            assertThat(arrayOrObj).isNotEmpty();
            boolean found = false;
            for (JsonNode n : arrayOrObj) {
                if (email.equalsIgnoreCase(n.path("email").asText())) {
                    found = true;
                    break;
                }
            }
            assertThat(found).isTrue();
        } else {
            assertThat(arrayOrObj.path("email").asText()).isEqualTo(email);
            assertThat(arrayOrObj.path("id").asText()).isEqualTo(id);
        }
    }

    @Test
    @DisplayName("Validation métier: vide/dupliqué -> 409 Conflict (contrat actuel)")
    void invalid_payload_returns_conflict_on_business_rules() throws Exception {
        String uniq = String.valueOf(System.nanoTime());
        String okEmail = "ok"+uniq+"@example.com";

        mvc.perform(post("/api/utilisateurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "email":"", "nomUtilisateur":"okname", "motDePasseHash":"Secret#123" }
                        """))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/utilisateurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "email":"%s", "nomUtilisateur":"user1", "motDePasseHash":"Secret#123" }
                        """.formatted(okEmail)))
                .andExpect(status().isOk());

        mvc.perform(post("/api/utilisateurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "email":"%s", "nomUtilisateur":"user2", "motDePasseHash":"Secret#123" }
                        """.formatted(okEmail)))
                .andExpect(status().isConflict());
    }
}
