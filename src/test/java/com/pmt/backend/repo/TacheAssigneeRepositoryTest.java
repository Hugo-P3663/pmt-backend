package com.pmt.backend.repo;

import com.pmt.backend.model.*;
import com.pmt.backend.model.id.TacheAssigneeId;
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

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.ANY)
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class TacheAssigneeRepositoryTest {

    @DynamicPropertySource
    static void h2Props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        r.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.sql.init.mode", () -> "never");
        r.add("spring.jpa.show-sql", () -> "false");
    }

    @Autowired private TacheAssigneeRepository assigneeRepo;
    @Autowired private TacheRepository tacheRepo;
    @Autowired private ProjetRepository projetRepo;
    @Autowired private UtilisateurRepository userRepo;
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

    private Tache createTache(Projet p, String titre, StatutTache statut) {
        Tache t = new Tache();
        t.setProjet(p);
        t.setTitre(titre);
        t.setPriorite("P1");
        t.setStatut(statut);
        return tacheRepo.saveAndFlush(t);
    }

    private TacheAssignee assign(Tache t, Utilisateur u) {
        TacheAssignee ta = new TacheAssignee();
        ta.setId(new TacheAssigneeId(t.getId(), u.getId()));
        ta.setTache(t);
        ta.setUtilisateur(u);
        ta.setAssigneLe(OffsetDateTime.parse("2025-01-01T00:00:00Z"));
        return assigneeRepo.saveAndFlush(ta);
    }

    @Test
    @DisplayName("findByTache / findByUtilisateur — renvoie les assignations attendues")
    void findBy_relations() {
        Utilisateur admin = createUser("admin@example.com", "admin");
        Projet p = createProjet("P", admin);
        Tache t1 = createTache(p, "T1", StatutTache.a_faire);
        Tache t2 = createTache(p, "T2", StatutTache.en_cours);

        Utilisateur u1 = createUser("u1@example.com", "u1");
        Utilisateur u2 = createUser("u2@example.com", "u2");

        assign(t1, u1);
        assign(t1, u2);
        assign(t2, u2);

        em.clear();

        List<TacheAssignee> byT1 = assigneeRepo.findByTache(t1);
        assertEquals(2, byT1.size());
        assertTrue(byT1.stream().allMatch(a -> a.getTache().getId().equals(t1.getId())));

        List<TacheAssignee> byU2 = assigneeRepo.findByUtilisateur(u2);
        assertEquals(2, byU2.size());
        assertTrue(byU2.stream().allMatch(a -> a.getUtilisateur().getId().equals(u2.getId())));
    }

    @Test
    @DisplayName("existsByTacheAndUtilisateur — détecte qu’un utilisateur est assigné à une tâche")
    void existsByTacheAndUtilisateur_detects() {
        Utilisateur admin = createUser("a@x.com", "a");
        Projet p = createProjet("P", admin);
        Tache t = createTache(p, "T1", StatutTache.a_faire);
        Utilisateur u = createUser("u@x.com", "u");

        assertFalse(assigneeRepo.existsByTacheAndUtilisateur(t, u));
        assign(t, u);

        em.clear();
        assertTrue(assigneeRepo.existsByTacheAndUtilisateur(t, u));
    }

    @Test
    @DisplayName("Unicité TacheAssigneeId — duplication interdite (flush lève DataIntegrityViolationException)")
    void unique_composite_violation() {
        Utilisateur admin = createUser("a@x.com", "a");
        Projet p = createProjet("P", admin);
        Tache t = createTache(p, "T1", StatutTache.a_faire);
        Utilisateur u = createUser("u@x.com", "u");

        assign(t, u);

        TacheAssignee dup = new TacheAssignee();
        dup.setId(new TacheAssigneeId(t.getId(), u.getId()));
        dup.setTache(t);
        dup.setUtilisateur(u);
        assigneeRepo.save(dup);

        assertThrows(org.springframework.dao.DataIntegrityViolationException.class, () -> assigneeRepo.flush());
    }
}
