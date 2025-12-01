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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import jakarta.persistence.EntityManager;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.ANY)
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class ParticipationRepositoryTest {

    @DynamicPropertySource
    static void h2Props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        r.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.sql.init.mode", () -> "never");
        r.add("spring.jpa.show-sql", () -> "false");
    }

    @Autowired private ParticipationRepository participationRepo;
    @Autowired private UtilisateurRepository userRepo;
    @Autowired private ProjetRepository projetRepo;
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
    @DisplayName("save/findById — persiste et relit une participation (clé composite)")
    void save_and_find_by_id_composite() {
        Utilisateur admin = createUser("admin@example.com", "admin");
        Projet projet = createProjet("P1", admin);
        Utilisateur u = createUser("user@example.com", "user");

        createParticipation(u, projet, Role.membre);
        em.clear();

        var found = participationRepo.findById(new ParticipationId(u.getId(), projet.getId()))
                .orElseThrow();
        assertEquals(Role.membre, found.getRole());
        assertEquals(u.getId(), found.getUtilisateur().getId());
        assertEquals(projet.getId(), found.getProjet().getId());
    }

    @Test
    @DisplayName("findByProjet — renvoie les participations du projet")
    void findByProjet_returns_list() {
        Utilisateur admin = createUser("a@x.com", "a");
        Projet p1 = createProjet("P1", admin);
        Projet p2 = createProjet("P2", admin);

        Utilisateur u1 = createUser("u1@x.com", "u1");
        Utilisateur u2 = createUser("u2@x.com", "u2");

        createParticipation(u1, p1, Role.membre);
        createParticipation(u2, p1, Role.observateur);
        createParticipation(u1, p2, Role.membre);

        em.clear();

        List<Participation> forP1 = participationRepo.findByProjet(p1);
        assertEquals(2, forP1.size());
        assertTrue(forP1.stream().allMatch(pp -> pp.getProjet().getId().equals(p1.getId())));
    }

    @Test
    @DisplayName("findByUtilisateur — renvoie les participations de l’utilisateur")
    void findByUtilisateur_returns_list() {
        Utilisateur admin = createUser("a@x.com", "a");
        Projet p1 = createProjet("P1", admin);
        Projet p2 = createProjet("P2", admin);

        Utilisateur u1 = createUser("u1@x.com", "u1");
        Utilisateur u2 = createUser("u2@x.com", "u2");

        createParticipation(u1, p1, Role.membre);
        createParticipation(u1, p2, Role.observateur);
        createParticipation(u2, p2, Role.membre);

        em.clear();

        List<Participation> forU1 = participationRepo.findByUtilisateur(u1);
        assertEquals(2, forU1.size());
        assertTrue(forU1.stream().allMatch(pp -> pp.getUtilisateur().getId().equals(u1.getId())));
    }

    @Test
    @DisplayName("findByProjetId — renvoie les participations par projetId")
    void findByProjetId_returns() {
        Utilisateur admin = createUser("a@x.com", "a");
        Projet p = createProjet("P", admin);
        Utilisateur u = createUser("u@x.com", "u");

        createParticipation(u, p, Role.membre);
        em.clear();

        List<Participation> list = participationRepo.findByProjet_Id(p.getId());
        assertEquals(1, list.size());
        assertEquals(p.getId(), list.get(0).getProjet().getId());
    }

    @Test
    @DisplayName("findByUtilisateurId — renvoie les participations par utilisateurId")
    void findByUtilisateurId_returns() {
        Utilisateur admin = createUser("a@x.com", "a");
        Projet p = createProjet("P", admin);
        Utilisateur u = createUser("u@x.com", "u");

        createParticipation(u, p, Role.membre);
        em.clear();

        List<Participation> list = participationRepo.findByUtilisateur_Id(u.getId());
        assertEquals(1, list.size());
        assertEquals(u.getId(), list.get(0).getUtilisateur().getId());
    }

    @Test
    @DisplayName("existsByUtilisateurAndProjet — détecte l’adhésion")
    void existsByUtilisateurAndProjet_detects_membership() {
        Utilisateur admin = createUser("a@x.com", "a");
        Projet p = createProjet("P", admin);
        Utilisateur u = createUser("u@x.com", "u");

        assertFalse(participationRepo.existsByUtilisateurAndProjet(u, p));
        createParticipation(u, p, Role.membre);
        em.clear();

        assertTrue(participationRepo.existsByUtilisateurAndProjet(u, p));
    }

    @Test
    @DisplayName("Unicité ParticipationId — duplication interdite")
    void unique_participation_id_violates_on_duplicate() {
        Utilisateur admin = createUser("a@x.com", "a");
        Projet p = createProjet("P", admin);
        Utilisateur u = createUser("u@x.com", "u");

        createParticipation(u, p, Role.membre);

        Participation dup = new Participation();
        dup.setId(new ParticipationId(u.getId(), p.getId()));
        dup.setUtilisateur(u);
        dup.setProjet(p);
        dup.setRole(Role.membre);

        participationRepo.save(dup);
        assertThrows(DataIntegrityViolationException.class, () -> participationRepo.flush());
    }
}
