package com.pmt.backend.service.impl;

import com.pmt.backend.event.TacheAssigneeCreatedEvent;
import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.ForbiddenException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.*;
import com.pmt.backend.model.id.TacheAssigneeId;
import com.pmt.backend.repo.*;
import com.pmt.backend.service.PermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class TacheAssigneeServiceImplTest {

    @Mock private TacheAssigneeRepository repo;
    @Mock private TacheRepository tacheRepo;
    @Mock private UtilisateurRepository utilisateurRepo;
    @Mock private HistoriqueDeTacheRepository histRepo;
    @Mock private ApplicationEventPublisher publisher;
    @Mock private ParticipationRepository participationRepo;
    @Mock private PermissionService perm;

    @InjectMocks
    private TacheAssigneeServiceImpl service;

    private UUID actorId;
    private UUID tacheId;
    private UUID userId;
    private UUID projetId;

    private Utilisateur actor;
    private Utilisateur assignee;
    private Projet projet;
    private Tache tache;

    @BeforeEach
    void setUp() {
        actorId = UUID.randomUUID();
        tacheId = UUID.randomUUID();
        userId = UUID.randomUUID();
        projetId = UUID.randomUUID();

        actor = new Utilisateur();
        actor.setId(actorId);
        actor.setEmail("actor@x.com");
        actor.setNomUtilisateur("actor");

        assignee = new Utilisateur();
        assignee.setId(userId);
        assignee.setEmail("assignee@x.com");
        assignee.setNomUtilisateur("bob");

        projet = new Projet();
        projet.setId(projetId);
        projet.setNom("Projet Y");

        tache = new Tache();
        tache.setId(tacheId);
        tache.setProjet(projet);
        tache.setTitre("Corriger bug");
        tache.setStatut(StatutTache.en_cours);
        tache.setEcheanceLe(OffsetDateTime.parse("2025-12-31T10:00:00Z"));
    }

    @Nested
    @DisplayName("listByTache")
    class ListByTacheTests {

        @Test
        void list_ok_requires_participant_and_returns_assignations() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.of(tache));
            when(repo.findByTache(tache)).thenReturn(List.of(new TacheAssignee(), new TacheAssignee()));

            List<TacheAssignee> res = service.listByTache(actorId, tacheId);

            assertEquals(2, res.size());
            InOrder inOrder = inOrder(tacheRepo, perm, repo);
            inOrder.verify(tacheRepo).findById(tacheId);
            inOrder.verify(perm).requireParticipant(projetId, actorId);
            inOrder.verify(repo).findByTache(tache);
            inOrder.verifyNoMoreInteractions();
        }

        @Test
        void list_not_found_when_task_absent() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.listByTache(actorId, tacheId));
            verifyNoInteractions(perm, repo);
        }
    }

    @Nested
    @DisplayName("listByUtilisateur")
    class ListByUtilisateurTests {

        @Test
        void list_ok_returns_assignations_for_user() {
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.of(assignee));
            when(repo.findByUtilisateur(assignee)).thenReturn(List.of(new TacheAssignee()));

            List<TacheAssignee> res = service.listByUtilisateur(actorId, userId);

            assertEquals(1, res.size());
            verify(utilisateurRepo).findById(userId);
            verify(repo).findByUtilisateur(assignee);
            verifyNoMoreInteractions(utilisateurRepo, repo);
            verifyNoInteractions(tacheRepo, perm, histRepo, publisher, participationRepo);
        }

        @Test
        void list_not_found_when_user_absent() {
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.listByUtilisateur(actorId, userId));
            verify(repo, never()).findByUtilisateur(any());
            verify(utilisateurRepo).findById(userId);
        }
    }

    @Nested
    @DisplayName("assign")
    class AssignTests {

        @Test
        void assign_ok_saves_and_logs_and_publishes_event() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.of(tache));
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.of(assignee));
            when(participationRepo.existsByUtilisateurAndProjet(assignee, projet)).thenReturn(true);
            when(repo.existsByTacheAndUtilisateur(tache, assignee)).thenReturn(false);
            when(repo.save(any(TacheAssignee.class))).thenAnswer(a -> a.getArgument(0));
            when(utilisateurRepo.findById(actorId)).thenReturn(Optional.of(actor));

            ArgumentCaptor<HistoriqueDeTache> histCaptor = ArgumentCaptor.forClass(HistoriqueDeTache.class);
            ArgumentCaptor<TacheAssigneeCreatedEvent> evtCaptor = ArgumentCaptor.forClass(TacheAssigneeCreatedEvent.class);

            TacheAssignee res = service.assign(actorId, tacheId, userId);

            assertNotNull(res);
            assertEquals(new TacheAssigneeId(tacheId, userId), res.getId());
            assertEquals(tacheId, res.getTache().getId());
            assertEquals(userId, res.getUtilisateur().getId());
            assertNotNull(res.getAssigneLe());

            verify(perm).requireRole(projetId, actorId, Role.administrateur, Role.membre);
            verify(histRepo).save(histCaptor.capture());
            verify(publisher).publishEvent(evtCaptor.capture());

            HistoriqueDeTache h = histCaptor.getValue();
            assertEquals(tacheId, h.getTache().getId());
            assertEquals("assignation", h.getTypeChangement());
            assertNull(h.getAncienneValeur());
            assertEquals(userId.toString(), h.getNouvelleValeur());
            assertNotNull(h.getCreeLe());
            assertEquals(actorId, h.getAuteur().getId());

            TacheAssigneeCreatedEvent ev = evtCaptor.getValue();
            assertEquals(projetId, ev.projetId());
            assertEquals(tacheId, ev.tacheId());
            assertEquals("Corriger bug", ev.tacheTitre());
            assertEquals("Projet Y", ev.projetNom());
            assertEquals("assignee@x.com", ev.assigneeEmail());
            assertEquals("bob", ev.assigneeUsername());
            assertTrue("EN_COURS".equalsIgnoreCase(ev.statut()));
            assertEquals("2025-12-31T10:00Z", ev.echeanceIso8601());
            assertEquals("actor@x.com", ev.actorEmail());

            verifyNoMoreInteractions(publisher, histRepo, repo, tacheRepo, utilisateurRepo, perm, participationRepo);
        }

        @Test
        void assign_not_found_when_task_absent() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.assign(actorId, tacheId, userId));
            verifyNoInteractions(perm, utilisateurRepo, repo, histRepo, publisher, participationRepo);
        }

        @Test
        void assign_not_found_when_user_absent() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.of(tache));
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.assign(actorId, tacheId, userId));
            verifyNoInteractions(histRepo, publisher);
        }

        @Test
        void assign_forbidden_when_user_not_member() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.of(tache));
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.of(assignee));
            when(participationRepo.existsByUtilisateurAndProjet(assignee, projet)).thenReturn(false);

            assertThrows(ForbiddenException.class, () -> service.assign(actorId, tacheId, userId));
            verify(repo, never()).save(any());
            verifyNoInteractions(histRepo, publisher);
        }

        @Test
        void assign_conflict_when_already_assigned() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.of(tache));
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.of(assignee));
            when(participationRepo.existsByUtilisateurAndProjet(assignee, projet)).thenReturn(true);
            when(repo.existsByTacheAndUtilisateur(tache, assignee)).thenReturn(true);

            assertThrows(ConflictException.class, () -> service.assign(actorId, tacheId, userId));
            verify(repo, never()).save(any());
            verifyNoInteractions(histRepo, publisher);
        }
    }

    @Nested
    @DisplayName("unassign")
    class UnassignTests {

        @Test
        void unassign_ok_deletes_and_logs() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.of(tache));
            TacheAssigneeId id = new TacheAssigneeId(tacheId, userId);
            TacheAssignee cur = new TacheAssignee();
            cur.setId(id);
            cur.setTache(tache);

            when(repo.findById(id)).thenReturn(Optional.of(cur));
            when(utilisateurRepo.findById(actorId)).thenReturn(Optional.of(actor));

            service.unassign(actorId, tacheId, userId);

            InOrder order = inOrder(tacheRepo, perm, repo, histRepo);
            order.verify(tacheRepo).findById(tacheId);
            order.verify(perm).requireRole(projetId, actorId, Role.administrateur, Role.membre);
            order.verify(repo).findById(id);
            order.verify(histRepo).save(any(HistoriqueDeTache.class));
            order.verify(repo).deleteById(id);
            order.verifyNoMoreInteractions();
        }

        @Test
        void unassign_not_found_when_task_absent() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.unassign(actorId, tacheId, userId));
            verifyNoInteractions(perm, repo, histRepo);
        }

        @Test
        void unassign_not_found_when_assignment_absent() {
            when(tacheRepo.findById(tacheId)).thenReturn(Optional.of(tache));
            TacheAssigneeId id = new TacheAssigneeId(tacheId, userId);
            when(repo.findById(id)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.unassign(actorId, tacheId, userId));
            verify(repo, never()).deleteById(any());
        }
    }
}
