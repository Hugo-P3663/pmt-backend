package com.pmt.backend.it;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pmt.backend.repo.UtilisateurRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class AuthIntegrationTest {

    @DynamicPropertySource
    static void h2Props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        r.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.sql.init.mode", () -> "never");
        r.add("spring.jpa.show-sql", () -> "false");
        r.add("spring.flyway.enabled", () -> "false");
        r.add("spring.liquibase.enabled", () -> "false");
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;
    @Autowired UtilisateurRepository userRepo;

    private JsonNode register(String email, String username, String password) throws Exception {
        String body = """
            { "nomUtilisateur":"%s", "email":"%s", "motDePasse":"%s" }
        """.formatted(username, email, password);
        String res = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode json = om.readTree(res);
        assertThat(json.hasNonNull("id")).isTrue();
        assertThat(json.path("email").asText()).isEqualTo(email);
        assertThat(json.path("nomUtilisateur").asText()).isEqualTo(username);
        return json;
    }

    private JsonNode login(String email, String password) throws Exception {
        String body = """
            { "email":"%s", "motDePasse":"%s" }
        """.formatted(email, password);
        String res = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        JsonNode json = om.readTree(res);
        assertThat(json.hasNonNull("id")).isTrue();
        assertThat(json.hasNonNull("email")).isTrue();
        assertThat(json.hasNonNull("nomUtilisateur")).isTrue();
        return json;
    }

    @Test
    @DisplayName("Register -> Login: profil cohérent et utilisateur persistant")
    void register_then_login_and_persisted() throws Exception {
        String uniq = String.valueOf(System.nanoTime());
        String email = "user"+uniq+"@example.com";
        String username = "user"+uniq;

        register(email, username, "Secret#123");

        JsonNode loginResp = login(email, "Secret#123");
        assertThat(loginResp.path("email").asText()).isEqualTo(email);
        assertThat(loginResp.path("nomUtilisateur").asText()).isEqualTo(username);

        var user = userRepo.findByEmailIgnoreCase(email).orElse(null);
        assertThat(user).isNotNull();
        assertThat(user.getEmail()).isEqualTo(email);
        assertThat(user.getNomUtilisateur()).isEqualTo(username);
    }

    @Test
    @DisplayName("Register: validation des champs -> 400 sur payload invalide")
    void register_validates_payload() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "nomUtilisateur":"userok", "email":"bad-email", "motDePasse":"Secret#123" }
                        """))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "nomUtilisateur":"ab", "email":"good@example.com", "motDePasse":"Secret#123" }
                        """))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "nomUtilisateur":"okayname", "email":"ok@example.com", "motDePasse":"" }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Login: mauvais mot de passe -> 4xx")
    void login_wrong_password() throws Exception {
        String uniq = String.valueOf(System.nanoTime());
        String email = "user"+uniq+"@example.com";
        register(email, "user"+uniq, "Secret#123");

        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "email":"%s", "motDePasse":"WRONG" }
                        """.formatted(email)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Login: utilisateur inconnu -> 4xx")
    void login_unknown_user() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "email":"unknown@example.com", "motDePasse":"Secret#123" }
                        """))
                .andExpect(status().is4xxClientError());
    }

    @Nested
    @DisplayName("Sanity checks JSON (sans JWT)")
    class JsonSanity {

        @Test
        @DisplayName("Register retourne JSON id/email/nomUtilisateur avec payload valide")
        void register_returns_expected_fields() throws Exception {
            String uniq = String.valueOf(System.nanoTime());
            String email = "fmt"+uniq+"@example.com";
            String username = "fmtuser"+uniq;

            JsonNode json = register(email, username, "S3cret!abc");
            assertThat(json.hasNonNull("id")).isTrue();
            assertThat(json.path("email").asText()).isEqualTo(email);
            assertThat(json.path("nomUtilisateur").asText()).isEqualTo(username);
        }

        @Test
        @DisplayName("Register invalide retourne 400 (content-type JSON)")
        void controller_content_type_is_json_on_invalid_payload() throws Exception {
            mvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                { "nomUtilisateur":"ct", "email":"ct@example", "motDePasse":"bad" }
                            """))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }
    }
}
