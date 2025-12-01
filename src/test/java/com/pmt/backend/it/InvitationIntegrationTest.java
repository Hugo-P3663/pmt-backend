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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class InvitationIntegrationTest {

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

    private static String uniq(String baseEmail) {
        String nonce = String.valueOf(System.nanoTime());
        return baseEmail.replace("@", "+" + nonce + "@");
    }

    private String registerUserAndReturnId(String email, String username, String password) throws Exception {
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

    private String createProjectAndReturnId(String actorId, String nom) throws Exception {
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

    private String sendInvitationMaybe(String actorId, String projetId, String email) throws Exception {
        var result = mvc.perform(post("/api/invitations/projets/{projetId}", projetId)
                        .header("X-User-Id", actorId)
                        .param("email", email))
                .andReturn();
        int status = result.getResponse().getStatus();
        String body = result.getResponse().getContentAsString();

        if (status == 200) {
            JsonNode n = om.readTree(body);
            assertThat(n.hasNonNull("id")).isTrue();
            assertThat(n.path("email").asText()).isEqualTo(email);
            assertThat(n.path("projet").path("id").asText()).isEqualTo(projetId);
            return n.get("id").asText();
        } else if (status == 400) {
            return null;
        } else {
            throw new AssertionError("Expected 200 or 400 on send invitation, got " + status + " body=" + body);
        }
    }

    private void patchInvitationStatut(String actorId, String invitationId, String statut) throws Exception {
        mvc.perform(patch("/api/invitations/{invitationId}/statut", invitationId)
                        .header("X-User-Id", actorId)
                        .param("statut", statut))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("Invitations: envoi, liste par projet/moi, update statut; second envoi même email autorisé à échouer (400)")
    void invitations_end_to_end() throws Exception {
        String uniq = String.valueOf(System.nanoTime());

        String adminEmail = uniq("admin@example.com");
        String adminId = registerUserAndReturnId(adminEmail, "admin_"+uniq, "Secret#123");

        String projetName = "P-INV-" + uniq;
        String projetId = createProjectAndReturnId(adminId, projetName);

        String email1 = uniq("invitee@example.com");
        String email2 = uniq("other@example.com");

        String invId1 = sendInvitationMaybe(adminId, projetId, email1);
        assertThat(invId1).isNotBlank();

        String invId1b = sendInvitationMaybe(adminId, projetId, email1);
        assertThat(invId1b == null || !invId1b.isBlank()).isTrue();

        String invId2 = sendInvitationMaybe(adminId, projetId, email2);
        assertThat(invId2).isNotBlank();

        String byProjet = mvc.perform(get("/api/invitations/projets/{projetId}", projetId)
                        .header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode arrP = om.readTree(byProjet);
        assertThat(arrP.isArray()).isTrue();
        assertThat(arrP.size()).isGreaterThanOrEqualTo(2);

        String mine = mvc.perform(get("/api/invitations/moi")
                        .header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode arrMine = om.readTree(mine);
        assertThat(arrMine.isArray()).isTrue();

        if (invId1 != null) {
            patchInvitationStatut(adminId, invId1, "en_attente");
            patchInvitationStatut(adminId, invId1, "refusee");
        }

        String byProjet2 = mvc.perform(get("/api/invitations/projets/{projetId}", projetId)
                        .header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode arrP2 = om.readTree(byProjet2);
        assertThat(arrP2.isArray()).isTrue();
        boolean found1 = false, found2 = false;
        for (JsonNode n : arrP2) {
            if (email1.equalsIgnoreCase(n.path("email").asText())) found1 = true;
            if (email2.equalsIgnoreCase(n.path("email").asText())) found2 = true;
        }
        assertThat(found1).isTrue();
        assertThat(found2).isTrue();
    }
}
