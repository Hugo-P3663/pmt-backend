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

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ImportAutoConfiguration(exclude = { FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class })
@ActiveProfiles("test")
class TacheIntegrationTest {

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

    private String expect200or201(String path, String json, String headerName, String headerValue) throws Exception {
        var req = post(path).contentType(MediaType.APPLICATION_JSON).content(json);
        if (headerName != null) req = req.header(headerName, headerValue);
        var resStr = mvc.perform(req)
                .andExpect(result -> {
                    int s = result.getResponse().getStatus();
                    if (s != 200 && s != 201) {
                        throw new AssertionError("Expected 200/201 on POST " + path + ", got " + s +
                                " body=" + result.getResponse().getContentAsString());
                    }
                })
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode node = om.readTree(resStr);
        assertThat(node.hasNonNull("id")).isTrue();
        return node.get("id").asText();
    }

    @Test
    @DisplayName("Flux complet: créer utilisateur, projet, tâches; lister et filtrer; changer statut")
    void full_flow_respects_controllers_contract() throws Exception {
        String uniq = String.valueOf(System.nanoTime());

        String userId = expect200or201("/api/utilisateurs", """
            { "email":"admin-%s@example.com", "nomUtilisateur":"admin_%s", "motDePasseHash":"Secret#123" }
        """.formatted(uniq, uniq), null, null);

        String projetId = expect200or201("/api/projets", """
            { "nom":"P-T-%s", "description":"test" }
        """.formatted(uniq), "X-User-Id", userId);

        String due = OffsetDateTime.parse("2025-12-31T10:00:00Z").toString();
        String t1 = expect200or201("/api/taches", """
            {
              "projet": { "id": "%s" },
              "titre": "T1-%s",
              "description": "d",
              "priorite": "P1",
              "statut": "a_faire",
              "echeanceLe": "%s"
            }
        """.formatted(projetId, uniq, due), "X-User-Id", userId);

        String t2 = expect200or201("/api/taches", """
            {
              "projet": { "id": "%s" },
              "titre": "T2-%s",
              "description": "d",
              "priorite": "P2",
              "statut": "en_cours"
            }
        """.formatted(projetId, uniq), "X-User-Id", userId);

        String t3 = expect200or201("/api/taches", """
            {
              "projet": { "id": "%s" },
              "titre": "T3-%s",
              "description": "d",
              "priorite": "P1",
              "statut": "en_cours"
            }
        """.formatted(projetId, uniq), "X-User-Id", userId);

        assertThat(t1).isNotBlank();
        assertThat(t2).isNotBlank();
        assertThat(t3).isNotBlank();

        var all = mvc.perform(get("/api/taches/projets/{projetId}", projetId)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode arr = om.readTree(all);
        assertThat(arr.isArray()).isTrue();
        assertThat(arr).hasSize(3);

        var enCours = mvc.perform(get("/api/taches/projets/{projetId}/statuts/{statut}", projetId, "en_cours")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode arrEnCours = om.readTree(enCours);
        assertThat(arrEnCours.isArray()).isTrue();
        assertThat(arrEnCours).hasSize(2);
        for (JsonNode n : arrEnCours) {
            assertThat(n.get("statut").asText()).isEqualTo("en_cours");
        }

        mvc.perform(patch("/api/taches/{id}/statut", t1)
                        .header("X-User-Id", userId)
                        .param("statut", "termine"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        var getT1 = mvc.perform(get("/api/taches/{id}", t1)
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode one = om.readTree(getT1);
        assertThat(one.get("id").asText()).isEqualTo(t1);
        assertThat(one.get("statut").asText()).isEqualTo("termine");
    }
}
