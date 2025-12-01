package com.pmt.backend.repo;

import com.pmt.backend.model.Utilisateur;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.ANY)
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@EntityScan(basePackages = "com.pmt.backend.model")
@EnableJpaRepositories(basePackages = "com.pmt.backend.repo")
@ActiveProfiles("test")
class UtilisateurRepositoryTest {

    @DynamicPropertySource
    static void h2Props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        r.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.sql.init.mode", () -> "never");
        r.add("spring.jpa.show-sql", () -> "false");
    }

    @Autowired
    private UtilisateurRepository repo;

    @Autowired
    private TestEntityManager em;

    private Utilisateur createUser(String username, String email) {
        Utilisateur u = new Utilisateur();
        u.setNomUtilisateur(username);
        u.setEmail(email);
        u.setMotDePasseHash("x");
        return repo.saveAndFlush(u);
    }

    @Test
    @DisplayName("findByEmailIgnoreCase — retrouve l’utilisateur quelle que soit la casse")
    void findByEmailIgnoreCase_finds_user() {
        createUser("alice", "Alice@Example.com");

        Optional<Utilisateur> lower = repo.findByEmailIgnoreCase("alice@example.com");
        Optional<Utilisateur> upper = repo.findByEmailIgnoreCase("ALICE@EXAMPLE.COM");

        assertTrue(lower.isPresent());
        assertTrue(upper.isPresent());
        assertEquals(lower.get().getId(), upper.get().getId());
    }

    @Test
    @DisplayName("existsByEmailIgnoreCase — true quelle que soit la casse")
    void existsByEmailIgnoreCase_true_case_insensitive() {
        createUser("bob", "Bob@Example.com");

        assertTrue(repo.existsByEmailIgnoreCase("bob@example.com"));
        assertTrue(repo.existsByEmailIgnoreCase("BOB@EXAMPLE.COM"));
        assertFalse(repo.existsByEmailIgnoreCase("other@example.com"));
    }

    @Test
    @DisplayName("existsByNomUtilisateurIgnoreCase — true quelle que soit la casse")
    void existsByNomUtilisateurIgnoreCase_true_case_insensitive() {
        createUser("Charlie", "c@example.com");

        assertTrue(repo.existsByNomUtilisateurIgnoreCase("charlie"));
        assertTrue(repo.existsByNomUtilisateurIgnoreCase("CHARLIE"));
        assertFalse(repo.existsByNomUtilisateurIgnoreCase("charlie2"));
    }
}
