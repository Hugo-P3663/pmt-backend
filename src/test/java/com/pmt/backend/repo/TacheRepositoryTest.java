package com.pmt.backend.repo;

import com.pmt.backend.model.Projet;
import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;
import com.pmt.backend.model.Utilisateur;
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
class TacheRepositoryTest {

    @DynamicPropertySource
    static void h2Props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        r.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.sql.init.mode", () -> "never");
        r.add("spring.jpa.show-sql", () -> "false");
    }

    @Autowired private TacheRepository tacheRepo;
    @Autowired private ProjetRepository projetRepo;
    @Autowired private UtilisateurRepository userRepo;
    @Autowired private EntityManager em;

    private Utilisateur createUser(String email) {
        Utilisateur u = new Utilisateur();
        u.setNomUtilisateur(email.split("@")[0]);
        u.setEmail(email);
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
        t.setDescription("desc");
        t.setPriorite("P1");
        t.setEcheanceLe(OffsetDateTime.parse("2025-12-31T10:00:00Z"));
        t.setStatut(statut);
        return tacheRepo.saveAndFlush(t);
    }

    @Test
    @DisplayName("findByProjetId — renvoie toutes les tâches du projet")
    void findByProjetId_returns_all_for_project() {
        Utilisateur admin = createUser("admin@example.com");
        Projet p1 = createProjet("P1", admin);
        Projet p2 = createProjet("P2", admin);

        createTache(p1, "T1", StatutTache.a_faire);
        createTache(p1, "T2", StatutTache.en_cours);
        createTache(p2, "T3", StatutTache.termine);

        em.clear();

        List<Tache> list = tacheRepo.findByProjetId(p1.getId());
        assertEquals(2, list.size());
        assertTrue(list.stream().allMatch(t -> t.getProjet().getId().equals(p1.getId())));
    }

    @Test
    @DisplayName("findByProjetIdAndStatut — filtre par statut enum")
    void findByProjetIdAndStatut_filters_by_enum() {
        Utilisateur admin = createUser("admin2@example.com");
        Projet p = createProjet("P", admin);

        createTache(p, "T1", StatutTache.a_faire);
        createTache(p, "T2", StatutTache.en_cours);
        createTache(p, "T3", StatutTache.en_cours);

        em.clear();

        List<Tache> enCours = tacheRepo.findByProjetIdAndStatut(p.getId(), StatutTache.en_cours);
        assertEquals(2, enCours.size());
        assertTrue(enCours.stream().allMatch(t -> t.getStatut() == StatutTache.en_cours));
    }
}
