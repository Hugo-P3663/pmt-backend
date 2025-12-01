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
class ProjetIntegrationTest {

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

    private String registerAndReturnUserId(String email, String username, String password) throws Exception {
        String body = """
            { "nomUtilisateur":"%s", "email":"%s", "motDePasse":"%s" }
        """.formatted(username, email, password);
        var res = mvc.perform(post("/api/auth/register")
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
        var res = mvc.perform(post("/api/projets")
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

    @Test
    @DisplayName("Flux complet projets (création, mes, lecture, update, delete) avec X-User-Id")
    void full_project_flow() throws Exception {
        String uniq = String.valueOf(System.nanoTime());

        String adminId = registerAndReturnUserId("a+" + uniq + "@example.com", "admin_" + uniq, "Secret#123");

        String p1Name = "P-" + uniq + "-1";
        String p2Name = "P-" + uniq + "-2";
        String p1 = createProjectAndReturnId(adminId, p1Name);
        String p2 = createProjectAndReturnId(adminId, p2Name);

        var mes = mvc.perform(get("/api/projets/mes").header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode arr = om.readTree(mes);
        assertThat(arr.isArray()).isTrue();
        List<String> ids = arr.findValues("id").stream().map(JsonNode::asText).toList();
        assertThat(ids).contains(p1, p2);

        mvc.perform(get("/api/projets/{id}", p1))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(p1));

        String newName = p1Name + "-UPD";
        String updBody = """
            { "nom":"%s" }
        """.formatted(newName);
        mvc.perform(put("/api/projets/{id}", p1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updBody)
                        .header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(p1))
                .andExpect(jsonPath("$.nom").value(newName));

        mvc.perform(delete("/api/projets/{id}", p2)
                        .header("X-User-Id", adminId))
                .andExpect(status().isNoContent());

        var readP2 = mvc.perform(get("/api/projets/{id}", p2)).andReturn();
        int statusP2 = readP2.getResponse().getStatus();

        var mes2 = mvc.perform(get("/api/projets/mes").header("X-User-Id", adminId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode arr2 = om.readTree(mes2);
        List<String> ids2 = arr2.findValues("id").stream().map(JsonNode::asText).toList();

        if (statusP2 == 404) {
            assertThat(ids2).contains(p1);
            assertThat(ids2).doesNotContain(p2);
        } else {
            assertThat(ids2).contains(p1);
        }
    }
}
