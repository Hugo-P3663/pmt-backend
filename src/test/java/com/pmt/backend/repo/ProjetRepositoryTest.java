package com.pmt.backend.repo;

import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Role;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.ParticipationId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.liquibase.LiquibaseAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import jakarta.persistence.EntityManager;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.ANY)
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class ProjetRepositoryTest {

    @DynamicPropertySource
    static void h2Props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        r.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.sql.init.mode", () -> "never");
        r.add("spring.jpa.show-sql", () -> "false");
    }

    @Autowired private ProjetRepository projetRepo;
    @Autowired private UtilisateurRepository userRepo;
    @Autowired private ParticipationRepository participationRepo;
    @Autowired private EntityManager em;

    private Utilisateur createUser(String email, String username) {
        Utilisateur u = new Utilisateur();
        u.setEmail(email);
        u.setNomUtilisateur(username);
        u.setMotDePasseHash("x");
        return userRepo.saveAndFlush(u);
    }

    private Projet createProjet(String nom, Utilisateur admin) {
        Projet p = new Projet();
        p.setNom(nom);
        p.setAdmin(admin);
        return projetRepo.saveAndFlush(p);
    }

    private Participation createParticipation(Utilisateur u, Projet p, Role role) {
        Participation part = new Participation();
        part.setId(new ParticipationId(u.getId(), p.getId()));
        part.setUtilisateur(u);
        part.setProjet(p);
        part.setRole(role);
        part.setRejointLe(OffsetDateTime.parse("2025-01-01T00:00:00Z"));
        return participationRepo.saveAndFlush(part);
    }

    @Test
    @DisplayName("findByAdmin — renvoie les projets d’un admin")
    void findByAdmin_returns_projects() {
        Utilisateur admin1 = createUser("a1@example.com", "a1");
        Utilisateur admin2 = createUser("a2@example.com", "a2");

        Projet p11 = createProjet("P11", admin1);
        Projet p12 = createProjet("P12", admin1);
        Projet p21 = createProjet("P21", admin2);

        em.clear();

        List<Projet> forAdmin1 = projetRepo.findByAdmin(admin1);
        assertEquals(2, forAdmin1.size());
        assertTrue(forAdmin1.stream().allMatch(p -> p.getAdmin().getId().equals(admin1.getId())));

        List<Projet> forAdmin2 = projetRepo.findByAdmin(admin2);
        assertEquals(1, forAdmin2.size());
        assertEquals("P21", forAdmin2.get(0).getNom());
    }

    @Test
    @DisplayName("findByAdminAndNom / existsByAdminAndNom — présence et existence")
    void findByAdminAndNom_and_exists() {
        Utilisateur admin = createUser("a@example.com", "a");
        Projet p = createProjet("PX", admin);
        em.clear();

        Optional<Projet> found = projetRepo.findByAdminAndNom(admin, "PX");
        assertTrue(found.isPresent());
        assertEquals(p.getId(), found.get().getId());

        assertTrue(projetRepo.existsByAdminAndNom(admin, "PX"));
        assertFalse(projetRepo.existsByAdminAndNom(admin, "PY"));
    }

    @Test
    @DisplayName("findAllByParticipant — renvoie les projets où l’utilisateur participe (JOIN sur Participation)")
    void findAllByParticipant_returns_joined_projects() {
        Utilisateur admin = createUser("a@example.com", "a");
        Utilisateur u = createUser("u@example.com", "u");

        Projet p1 = createProjet("P1", admin);
        Projet p2 = createProjet("P2", admin);
        Projet p3 = createProjet("P3", admin);

        createParticipation(u, p1, Role.membre);
        createParticipation(u, p3, Role.observateur);

        em.clear();

        List<Projet> list = projetRepo.findAllByParticipant(u.getId());
        assertEquals(2, list.size());
        var ids = list.stream().map(Projet::getId).toList();
        assertTrue(ids.contains(p1.getId()));
        assertTrue(ids.contains(p3.getId()));
        assertFalse(ids.contains(p2.getId()));
    }
}