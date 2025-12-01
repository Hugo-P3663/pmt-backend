package com.pmt.backend.repo;

import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;
import com.pmt.backend.model.Utilisateur;
import jakarta.persistence.EntityManager;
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

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.ANY)
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class HistoriqueDeTacheRepositoryTest {

    @DynamicPropertySource
    static void h2Props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        r.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.jpa.show-sql", () -> "false");
        r.add("spring.jpa.properties.hibernate.jdbc.time_zone", () -> "UTC");
        r.add("spring.jpa.properties.hibernate.hbm2ddl.charset_name", () -> "UTF-8");
    }

    @Autowired private HistoriqueDeTacheRepository histRepo;
    @Autowired private TacheRepository tacheRepo;
    @Autowired private ProjetRepository projetRepo;
    @Autowired private UtilisateurRepository userRepo;
    @Autowired private EntityManager em;

    private Utilisateur createAdmin(String email) {
        Utilisateur admin = new Utilisateur();
        admin.setEmail(email);
        admin.setNomUtilisateur("admin");
        admin.setMotDePasseHash("x");
        return userRepo.saveAndFlush(admin);
    }

    private Projet createProjet(String nom, Utilisateur admin) {
        Projet p = new Projet();
        p.setNom(nom);
        p.setAdmin(admin);
        return projetRepo.saveAndFlush(p);
    }

    private Tache createTache(Projet projet, String titre, StatutTache statut) {
        Tache t = new Tache();
        t.setProjet(projet);
        t.setTitre(titre);
        t.setPriorite("P1");
        t.setStatut(statut);
        return tacheRepo.saveAndFlush(t);
    }

    private HistoriqueDeTache createHist(Tache t, String type, String oldV, String newV, String atIso) {
        HistoriqueDeTache h = new HistoriqueDeTache();
        h.setTache(t);
        h.setTypeChangement(type);
        h.setAncienneValeur(oldV);
        h.setNouvelleValeur(newV);
        h.setCreeLe(OffsetDateTime.parse(atIso));
        return histRepo.saveAndFlush(h);
    }

    @Test
    @DisplayName("findByTacheOrderByCreeLeDesc renvoie les historiques d’une tâche en ordre décroissant (UTC)")
    void findByTache_order_desc() {
        Utilisateur admin = createAdmin("admin@example.com");
        Projet projet = createProjet("Projet H", admin);

        Tache t1 = createTache(projet, "T1", StatutTache.a_faire);
        Tache t2 = createTache(projet, "T2", StatutTache.en_cours);

        createHist(t1, "modification", "titre=A", "titre=B", "2025-01-01T10:00:00Z");
        createHist(t1, "assignation", null, "user-1", "2025-01-02T10:00:00Z");
        createHist(t1, "modification", "priorite=P1", "priorite=P2", "2025-01-03T10:00:00Z");
        createHist(t2, "assignation", null, "user-2", "2025-01-04T10:00:00Z");

        em.clear();

        List<HistoriqueDeTache> results = histRepo.findByTacheOrderByCreeLeDesc(t1);

        assertEquals(3, results.size(), "Seuls les 3 historiques de T1 doivent être renvoyés");
        assertEquals(Instant.parse("2025-01-03T09:00:00Z"), results.get(0).getCreeLe().toInstant());
        assertEquals(Instant.parse("2025-01-02T09:00:00Z"), results.get(1).getCreeLe().toInstant());
        assertEquals(Instant.parse("2025-01-01T09:00:00Z"), results.get(2).getCreeLe().toInstant());
        assertTrue(results.stream().noneMatch(h -> h.getTache().getId().equals(t2.getId())));
    }
}
