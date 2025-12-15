package com.pmt.backend.service.impl;

import com.pmt.backend.event.InvitationCreatedEvent;
import com.pmt.backend.exception.BadRequestException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Invitation;
import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Role;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.ParticipationId;
import com.pmt.backend.repo.InvitationRepository;
import com.pmt.backend.repo.ParticipationRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.PermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class InvitationServiceImplTest {

    @Mock private InvitationRepository repo;
    @Mock private UtilisateurRepository userRepo;
    @Mock private ProjetRepository projetRepo;
    @Mock private ParticipationRepository participationRepo;
    @Mock private ApplicationEventPublisher publisher;
    @Mock private PermissionService perm;

    @InjectMocks
    private InvitationServiceImpl service;

    private UUID actorId;
    private UUID projetId;
    private UUID invitationId;
    private Projet projet;
    private Utilisateur user;

    @BeforeEach
    void setUp() {
        actorId = UUID.randomUUID();
        projetId = UUID.randomUUID();
        invitationId = UUID.randomUUID();

        projet = new Projet();
        projet.setId(projetId);
        projet.setNom("Projet X");

        user = new Utilisateur();
        user.setId(actorId);
        user.setNomUtilisateur("alice");
        user.setEmail("alice@example.com");
    }

    @Nested
    @DisplayName("listByProjet")
    class ListByProjetTests {

        @Test
        void list_ok_requires_participant_and_returns_list() {
            when(projetRepo.findById(projetId)).thenReturn(Optional.of(projet));
            List<Invitation> invitations = List.of(new Invitation(), new Invitation());
            when(repo.findByProjet(projet)).thenReturn(invitations);

            List<Invitation> result = service.listByProjet(actorId, projetId);

            assertNotNull(result);
            assertEquals(2, result.size());

            InOrder inOrder = inOrder(perm, projetRepo, repo);
            inOrder.verify(perm).requireParticipant(projetId, actorId);
            inOrder.verify(projetRepo).findById(projetId);
            inOrder.verify(repo).findByProjet(projet);
            inOrder.verifyNoMoreInteractions();

            verifyNoMoreInteractions(perm, projetRepo, repo);
        }

        @Test
        void list_not_found_when_project_absent() {
            when(projetRepo.findById(projetId)).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> service.listByProjet(actorId, projetId));
            assertTrue(ex.getMessage().contains(projetId.toString()));

            verify(perm, times(1)).requireParticipant(projetId, actorId);
            verify(projetRepo, times(1)).findById(projetId);
            verifyNoInteractions(repo);
        }
    }

    @Nested
    @DisplayName("send")
    class SendTests {

        @Test
        void send_ok_normalizes_email_checks_active_invites_publishes_event() {
            String raw = "  Bob@Example.com  ";
            String normalized = "bob@example.com";

            when(projetRepo.findById(projetId)).thenReturn(Optional.of(projet));
            when(repo.findFirstByProjetAndEmailAndStatutIn(eq(projet), eq(normalized), anyList()))
                    .thenReturn(Optional.empty());

            Invitation saved = new Invitation();
            saved.setId(invitationId);
            saved.setProjet(projet);
            saved.setEmail(normalized);
            saved.setStatut("envoyee");
            saved.setEnvoyeLe(OffsetDateTime.now());
            when(repo.save(any(Invitation.class))).thenReturn(saved);

            ArgumentCaptor<Invitation> invCaptor = ArgumentCaptor.forClass(Invitation.class);
            ArgumentCaptor<InvitationCreatedEvent> eventCaptor = ArgumentCaptor.forClass(InvitationCreatedEvent.class);

            Invitation result = service.send(actorId, projetId, raw);

            assertNotNull(result);
            assertEquals(invitationId, result.getId());
            assertEquals("envoyee", result.getStatut());
            assertEquals(normalized, result.getEmail());
            assertEquals(projetId, result.getProjet().getId());

            InOrder inOrder = inOrder(perm, projetRepo, repo, publisher);
            inOrder.verify(perm).requireRole(projetId, actorId, Role.administrateur);
            inOrder.verify(projetRepo).findById(projetId);
            inOrder.verify(repo).findFirstByProjetAndEmailAndStatutIn(eq(projet), eq(normalized), anyList());
            inOrder.verify(repo).save(invCaptor.capture());
            inOrder.verify(publisher).publishEvent(eventCaptor.capture());
            inOrder.verifyNoMoreInteractions();

            Invitation toPersist = invCaptor.getValue();
            assertEquals(normalized, toPersist.getEmail());
            assertEquals("envoyee", toPersist.getStatut());
            assertNotNull(toPersist.getEnvoyeLe());
            assertEquals(projetId, toPersist.getProjet().getId());

            InvitationCreatedEvent ev = eventCaptor.getValue();
            assertEquals(projetId, ev.projetId());
            assertEquals("Projet X", ev.projetNom());
            assertEquals(normalized, ev.inviteeEmail());

            verifyNoMoreInteractions(perm, projetRepo, repo, publisher);
        }

        @Test
        void send_bad_request_when_email_blank_or_null() {
            when(projetRepo.findById(projetId)).thenReturn(Optional.of(projet));

            assertThrows(BadRequestException.class, () -> service.send(actorId, projetId, "   "));
            assertThrows(BadRequestException.class, () -> service.send(actorId, projetId, null));

            verify(perm, times(2)).requireRole(projetId, actorId, Role.administrateur);
            verify(projetRepo, times(2)).findById(projetId);
            verifyNoInteractions(repo, publisher);
        }

        @Test
        void send_bad_request_when_active_invitation_exists() {
            String email = "bob@example.com";
            Invitation existing = new Invitation();
            existing.setId(UUID.randomUUID());
            existing.setProjet(projet);
            existing.setEmail(email);
            existing.setStatut("envoyee");

            when(projetRepo.findById(projetId)).thenReturn(Optional.of(projet));
            when(repo.findFirstByProjetAndEmailAndStatutIn(eq(projet), eq(email), anyList()))
                    .thenReturn(Optional.of(existing));

            assertThrows(BadRequestException.class, () -> service.send(actorId, projetId, email));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(projetRepo).findById(projetId);
            verify(repo).findFirstByProjetAndEmailAndStatutIn(eq(projet), eq(email), anyList());
            verifyNoMoreInteractions(perm, projetRepo, repo);
            verifyNoInteractions(publisher);
        }

        @Test
        void send_not_found_when_project_absent() {
            when(projetRepo.findById(projetId)).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> service.send(actorId, projetId, "a@b.com"));
            assertTrue(ex.getMessage().contains(projetId.toString()));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(projetRepo).findById(projetId);
            verifyNoInteractions(repo, publisher);
        }
    }

    @Nested
    @DisplayName("updateStatut")
    class UpdateStatutTests {

        @Test
        void update_acceptee_adds_participation_if_missing_and_sets_reponduLe() {
            UUID invId = invitationId;
            Invitation cur = new Invitation();
            cur.setId(invId);
            cur.setProjet(projet);
            cur.setEmail("alice@example.com");
            cur.setStatut("en_attente");

            when(repo.findById(invId)).thenReturn(Optional.of(cur));
            when(userRepo.findById(actorId)).thenReturn(Optional.of(user));
            when(participationRepo.existsByUtilisateurAndProjet(user, projet)).thenReturn(false);
            when(repo.save(any(Invitation.class))).thenAnswer(a -> a.getArgument(0));

            ArgumentCaptor<Participation> partCaptor = ArgumentCaptor.forClass(Participation.class);
            ArgumentCaptor<Invitation> invCaptor = ArgumentCaptor.forClass(Invitation.class);

            Invitation result = service.updateStatut(actorId, invId, "  Acceptee ");

            assertNotNull(result);
            assertEquals("acceptee", result.getStatut());
            assertNotNull(result.getReponduLe());

            verify(repo).findById(invId);
            verify(userRepo).findById(actorId);
            verify(participationRepo).existsByUtilisateurAndProjet(user, projet);
            verify(participationRepo).save(partCaptor.capture());
            verify(repo).save(invCaptor.capture());

            Participation savedP = partCaptor.getValue();
            assertEquals(new ParticipationId(actorId, projetId), savedP.getId());
            assertEquals(user, savedP.getUtilisateur());
            assertEquals(projet, savedP.getProjet());
            assertEquals(Role.membre, savedP.getRole());
            assertNotNull(savedP.getRejointLe());

            Invitation toSave = invCaptor.getValue();
            assertEquals("acceptee", toSave.getStatut());
            assertNotNull(toSave.getReponduLe());

            verifyNoMoreInteractions(repo, userRepo, participationRepo);
        }

        @Test
        void update_acceptee_does_not_duplicate_participation_if_exists() {
            Invitation cur = new Invitation();
            cur.setId(invitationId);
            cur.setProjet(projet);
            cur.setEmail("alice@example.com");
            cur.setStatut("en_attente");

            when(repo.findById(invitationId)).thenReturn(Optional.of(cur));
            when(userRepo.findById(actorId)).thenReturn(Optional.of(user));
            when(participationRepo.existsByUtilisateurAndProjet(user, projet)).thenReturn(true);
            when(repo.save(any(Invitation.class))).thenAnswer(a -> a.getArgument(0));

            Invitation res = service.updateStatut(actorId, invitationId, "acceptee");

            assertEquals("acceptee", res.getStatut());
            assertNotNull(res.getReponduLe());

            verify(participationRepo, never()).save(any());
        }

        @Test
        void update_acceptee_bad_request_if_email_mismatch() {
            Invitation cur = new Invitation();
            cur.setId(invitationId);
            cur.setProjet(projet);
            cur.setEmail("bob@example.com");
            cur.setStatut("en_attente");

            when(repo.findById(invitationId)).thenReturn(Optional.of(cur));
            when(userRepo.findById(actorId)).thenReturn(Optional.of(user));

            assertThrows(BadRequestException.class,
                    () -> service.updateStatut(actorId, invitationId, "acceptee"));

            verify(participationRepo, never()).save(any());
            verify(repo, never()).save(any());
        }

        @Test
        void update_terminal_status_sets_reponduLe() {
            Invitation cur = new Invitation();
            cur.setId(invitationId);
            cur.setProjet(projet);
            cur.setEmail("alice@example.com");
            cur.setStatut("en_attente");

            when(repo.findById(invitationId)).thenReturn(Optional.of(cur));
            when(repo.save(any(Invitation.class))).thenAnswer(a -> a.getArgument(0));

            for (String term : List.of("refusee", "expiree", "echouee")) {
                Invitation res = service.updateStatut(actorId, invitationId, term);
                assertEquals(term, res.getStatut());
                assertNotNull(res.getReponduLe());
            }
        }

        @Test
        void update_active_status_does_not_set_reponduLe() {
            Invitation cur = new Invitation();
            cur.setId(invitationId);
            cur.setProjet(projet);
            cur.setEmail("alice@example.com");
            cur.setStatut("en_attente");

            when(repo.findById(invitationId)).thenReturn(Optional.of(cur));
            when(repo.save(any(Invitation.class))).thenAnswer(a -> a.getArgument(0));

            for (String active : List.of("envoyee", "en_attente")) {
                Invitation res = service.updateStatut(actorId, invitationId, active);
                assertEquals(active, res.getStatut());
                assertNull(res.getReponduLe());
            }
        }

        @Test
        void update_not_found_when_invitation_absent() {
            when(repo.findById(invitationId)).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> service.updateStatut(actorId, invitationId, "acceptee"));
            assertTrue(ex.getMessage().contains(invitationId.toString()));
        }

        @Test
        void update_bad_request_when_statut_invalide() {
            when(repo.findById(invitationId)).thenReturn(Optional.of(new Invitation()));

            assertThrows(BadRequestException.class,
                    () -> service.updateStatut(actorId, invitationId, "inconnu"));
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTests {

        @Test
        void delete_ok_requires_admin_and_deletes() {
            Invitation cur = new Invitation();
            cur.setId(invitationId);
            cur.setProjet(projet);

            when(repo.findById(invitationId)).thenReturn(Optional.of(cur));

            service.delete(actorId, invitationId);

            InOrder inOrder = inOrder(repo, perm);
            inOrder.verify(repo).findById(invitationId);
            inOrder.verify(perm).requireRole(projetId, actorId, Role.administrateur);
            inOrder.verify(repo).delete(cur);
            inOrder.verifyNoMoreInteractions();

            verifyNoMoreInteractions(repo, perm);
        }

        @Test
        void delete_not_found_when_invitation_absent() {
            when(repo.findById(invitationId)).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> service.delete(actorId, invitationId));
            assertTrue(ex.getMessage().contains(invitationId.toString()));

            verify(perm, never()).requireRole(any(), any(), any());
            verify(repo, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("listMine")
    class ListMineTests {

        @Test
        void listMine_ok_uses_user_email_normalized() {
            when(userRepo.findById(actorId)).thenReturn(Optional.of(user));
            List<Invitation> list = List.of(new Invitation());
            when(repo.findByEmail("alice@example.com")).thenReturn(list);

            List<Invitation> result = service.listMine(actorId);

            assertEquals(1, result.size());
            verify(userRepo).findById(actorId);
            verify(repo).findByEmail("alice@example.com");
            verifyNoMoreInteractions(userRepo, repo);
        }

        @Test
        void listMine_not_found_when_user_absent() {
            when(userRepo.findById(actorId)).thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class,
                    () -> service.listMine(actorId));
            assertTrue(ex.getMessage().contains(actorId.toString()));

            verify(repo, never()).findByEmail(anyString());
        }
    }
}
