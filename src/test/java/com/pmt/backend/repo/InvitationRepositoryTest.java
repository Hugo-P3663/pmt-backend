package com.pmt.backend.repo;

import com.pmt.backend.model.Invitation;
import com.pmt.backend.model.Projet;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.ANY)
@ImportAutoConfiguration(exclude = {FlywayAutoConfiguration.class, LiquibaseAutoConfiguration.class})
@ActiveProfiles("test")
class InvitationRepositoryTest {

    @DynamicPropertySource
    static void h2Props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
        r.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
        r.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        r.add("spring.sql.init.mode", () -> "never");
        r.add("spring.jpa.show-sql", () -> "false");
    }

    @Autowired private InvitationRepository invitationRepo;
    @Autowired private ProjetRepository projetRepo;
    @Autowired private UtilisateurRepository userRepo;
    @Autowired private EntityManager em;

    private Utilisateur createAdmin(String adminEmail) {
        Utilisateur admin = new Utilisateur();
        admin.setEmail(adminEmail);
        admin.setNomUtilisateur("admin");
        admin.setMotDePasseHash("x");
        return userRepo.saveAndFlush(admin);
    }

    private Projet createProjet(String nom, String adminEmail) {
        Utilisateur admin = createAdmin(adminEmail);
        Projet p = new Projet();
        p.setNom(nom);
        p.setAdmin(admin);
        return projetRepo.saveAndFlush(p);
    }

    private Invitation createInvitation(Projet projet, String email, String statut, OffsetDateTime sentAt) {
        Invitation inv = new Invitation();
        inv.setProjet(projet);
        inv.setEmail(email);
        inv.setStatut(statut);
        inv.setEnvoyeLe(sentAt);
        return invitationRepo.saveAndFlush(inv);
    }

    @Test
    @DisplayName("findByProjet — retourne uniquement les invitations du projet")
    void findByProjet_only_project_invitations() {
        Projet p1 = createProjet("P1", "a1@example.com");
        Projet p2 = createProjet("P2", "a2@example.com");

        createInvitation(p1, "u1@example.com", "en_attente", OffsetDateTime.parse("2025-01-01T10:00:00Z"));
        createInvitation(p1, "u2@example.com", "envoyee", OffsetDateTime.parse("2025-01-01T11:00:00Z"));
        createInvitation(p2, "u3@example.com", "en_attente", OffsetDateTime.parse("2025-01-02T10:00:00Z"));

        em.clear();

        List<Invitation> p1Inv = invitationRepo.findByProjet(p1);
        assertEquals(2, p1Inv.size());
        assertTrue(p1Inv.stream().allMatch(i -> i.getProjet().getId().equals(p1.getId())));

        List<Invitation> p2Inv = invitationRepo.findByProjet(p2);
        assertEquals(1, p2Inv.size());
        assertEquals("u3@example.com", p2Inv.get(0).getEmail());
    }

    @Test
    @DisplayName("findByEmail — retourne toutes les invitations liées à un email")
    void findByEmail_returns_all_for_email() {
        Projet p1 = createProjet("P1", "a1@example.com");
        Projet p2 = createProjet("P2", "a2@example.com");

        createInvitation(p1, "user@example.com", "en_attente", OffsetDateTime.parse("2025-01-01T10:00:00Z"));
        createInvitation(p2, "user@example.com", "envoyee", OffsetDateTime.parse("2025-01-02T10:00:00Z"));
        createInvitation(p2, "other@example.com", "refusee", OffsetDateTime.parse("2025-01-03T10:00:00Z"));

        em.clear();

        List<Invitation> list = invitationRepo.findByEmail("user@example.com");
        assertEquals(2, list.size());
        assertTrue(list.stream().allMatch(i -> "user@example.com".equals(i.getEmail())));
    }

    @Test
    @DisplayName("findFirstByProjetAndEmailAndStatutIn — retourne la première invitation correspondant aux statuts")
    void findFirstByProjetAndEmailAndStatutIn_returns_first_matching() {
        Projet p = createProjet("P", "admin@example.com");

        createInvitation(p, "invitee@example.com", "refusee", OffsetDateTime.parse("2025-01-01T10:00:00Z"));
        Invitation pending = createInvitation(p, "invitee@example.com", "en_attente", OffsetDateTime.parse("2025-01-02T10:00:00Z"));
        Invitation sent = createInvitation(p, "invitee@example.com", "envoyee", OffsetDateTime.parse("2025-01-03T10:00:00Z"));

        em.clear();

        List<String> statuts = List.of("en_attente", "envoyee");
        Optional<Invitation> opt = invitationRepo.findFirstByProjetAndEmailAndStatutIn(p, "invitee@example.com", statuts);
        assertTrue(opt.isPresent());
        assertEquals("invitee@example.com", opt.get().getEmail());
        assertTrue(statuts.contains(opt.get().getStatut()));
    }
}
