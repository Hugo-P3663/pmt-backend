package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.ForbiddenException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Role;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.ParticipationId;
import com.pmt.backend.repo.ParticipationRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.PermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class ParticipationServiceImplTest {

    @Mock
    private ParticipationRepository repo;
    @Mock
    private ProjetRepository projetRepo;
    @Mock
    private UtilisateurRepository utilisateurRepo;
    @Mock
    private PermissionService perm;

    @InjectMocks
    private ParticipationServiceImpl service;

    private UUID actorId;
    private UUID projetId;
    private UUID userId;
    private Projet projet;
    private Utilisateur user;

    @BeforeEach
    void setUp() {
        actorId = UUID.randomUUID();
        projetId = UUID.randomUUID();
        userId = UUID.randomUUID();

        projet = new Projet();
        projet.setId(projetId);
        projet.setNom("Projet X");

        user = new Utilisateur();
        user.setId(userId);
        user.setNomUtilisateur("alice");
        user.setEmail("alice@example.com");
    }

    @Nested
    @DisplayName("listByProjet")
    class ListByProjetTests {
        @Test
        void list_ok_requires_participant_and_returns_repo_result() {
            List<Participation> list = List.of(new Participation(), new Participation());
            when(repo.findByProjet_Id(projetId)).thenReturn(list);

            List<Participation> res = service.listByProjet(actorId, projetId);

            assertEquals(2, res.size());
            verify(perm).requireParticipant(projetId, actorId);
            verify(repo).findByProjet_Id(projetId);
            verifyNoMoreInteractions(perm, repo);
            verifyNoInteractions(projetRepo, utilisateurRepo);
        }
    }

    @Nested
    @DisplayName("listByUtilisateur")
    class ListByUtilisateurTests {
        @Test
        void list_forbidden_when_actor_differs() {
            UUID other = UUID.randomUUID();
            assertThrows(ForbiddenException.class, () -> service.listByUtilisateur(actorId, other));
            verifyNoInteractions(repo, utilisateurRepo, projetRepo, perm);
        }

        @Test
        void list_ok_when_self_and_user_exists() {
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.of(user));
            when(repo.findByUtilisateur_Id(userId)).thenReturn(List.of(new Participation()));

            var res = service.listByUtilisateur(userId, userId);

            assertEquals(1, res.size());
            verify(utilisateurRepo).findById(userId);
            verify(repo).findByUtilisateur_Id(userId);
            verifyNoMoreInteractions(utilisateurRepo, repo);
            verifyNoInteractions(projetRepo, perm);
        }

        @Test
        void list_not_found_when_user_absent() {
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.listByUtilisateur(userId, userId));

            verify(utilisateurRepo).findById(userId);
            verifyNoInteractions(repo, projetRepo, perm);
        }
    }

    @Nested
    @DisplayName("add")
    class AddTests {
        @Test
        void add_ok_creates_participation() {
            when(projetRepo.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.of(user));
            when(repo.existsByUtilisateurAndProjet(user, projet)).thenReturn(false);
            when(repo.save(any(Participation.class))).thenAnswer(a -> a.getArgument(0));

            Participation res = service.add(actorId, projetId, userId, "membre");

            assertNotNull(res);
            assertEquals(new ParticipationId(userId, projetId), res.getId());
            assertEquals(user, res.getUtilisateur());
            assertEquals(projet, res.getProjet());
            assertEquals(Role.membre, res.getRole());
            assertNotNull(res.getRejointLe());

            ArgumentCaptor<Participation> captor = ArgumentCaptor.forClass(Participation.class);
            verify(repo).save(captor.capture());
            Participation toSave = captor.getValue();
            assertEquals(user, toSave.getUtilisateur());
            assertEquals(projet, toSave.getProjet());
            assertEquals(Role.membre, toSave.getRole());

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(projetRepo).findById(projetId);
            verify(utilisateurRepo).findById(userId);
            verify(repo).existsByUtilisateurAndProjet(user, projet);
            verifyNoMoreInteractions(repo, projetRepo, utilisateurRepo, perm);
        }

        @Test
        void add_conflict_when_exists() {
            when(projetRepo.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.of(user));
            when(repo.existsByUtilisateurAndProjet(user, projet)).thenReturn(true);

            assertThrows(ConflictException.class, () -> service.add(actorId, projetId, userId, "membre"));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo, never()).save(any());
        }

        @Test
        void add_not_found_when_project_absent() {
            when(projetRepo.findById(projetId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.add(actorId, projetId, userId, "membre"));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verifyNoInteractions(utilisateurRepo, repo);
        }

        @Test
        void add_not_found_when_user_absent() {
            when(projetRepo.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.add(actorId, projetId, userId, "membre"));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo, never()).save(any());
        }

        @Test
        void add_illegal_argument_when_role_invalide() {
            when(projetRepo.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepo.findById(userId)).thenReturn(Optional.of(user));
            when(repo.existsByUtilisateurAndProjet(user, projet)).thenReturn(false);

            assertThrows(IllegalArgumentException.class, () -> service.add(actorId, projetId, userId, "invalide"));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo, never()).save(any());
        }
    }

    @Nested
    @DisplayName("changeRole")
    class ChangeRoleTests {
        @Test
        void changeRole_ok_updates_role() {
            ParticipationId id = new ParticipationId(userId, projetId);
            Participation cur = new Participation();
            cur.setId(id);
            cur.setUtilisateur(user);
            cur.setProjet(projet);
            cur.setRole(Role.membre);

            when(repo.findById(id)).thenReturn(Optional.of(cur));
            when(repo.save(any(Participation.class))).thenAnswer(a -> a.getArgument(0));

            Participation res = service.changeRole(actorId, projetId, userId, "administrateur");

            assertEquals(Role.administrateur, res.getRole());
            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo).findById(id);
            verify(repo).save(cur);
            verifyNoMoreInteractions(repo, perm);
            verifyNoInteractions(projetRepo, utilisateurRepo);
        }

        @Test
        void changeRole_not_found_when_absent() {
            ParticipationId id = new ParticipationId(userId, projetId);
            when(repo.findById(id)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.changeRole(actorId, projetId, userId, "membre"));
            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo, never()).save(any());
        }

        @Test
        void changeRole_illegal_when_downgrading_last_admin() {
            ParticipationId id = new ParticipationId(userId, projetId);
            Participation cur = new Participation();
            cur.setId(id);
            cur.setUtilisateur(user);
            cur.setProjet(projet);
            cur.setRole(Role.administrateur);

            when(repo.findById(id)).thenReturn(Optional.of(cur));
            Participation adminOnly = new Participation();
            adminOnly.setId(new ParticipationId(UUID.randomUUID(), projetId));
            adminOnly.setProjet(projet);
            adminOnly.setRole(Role.administrateur);
            when(repo.findByProjet_Id(projetId)).thenReturn(List.of(adminOnly));

            assertThrows(IllegalStateException.class, () -> service.changeRole(actorId, projetId, userId, "membre"));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo).findById(id);
            verify(repo).findByProjet_Id(projetId);
            verify(repo, never()).save(any());
        }

        @Test
        void changeRole_illegal_argument_when_role_invalide() {
            ParticipationId id = new ParticipationId(userId, projetId);
            Participation cur = new Participation();
            cur.setId(id);
            cur.setUtilisateur(user);
            cur.setProjet(projet);
            cur.setRole(Role.membre);

            when(repo.findById(id)).thenReturn(Optional.of(cur));

            assertThrows(IllegalArgumentException.class, () -> service.changeRole(actorId, projetId, userId, "invalide"));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo).findById(id);
            verify(repo, never()).save(any());
        }
    }

    @Nested
    @DisplayName("remove")
    class RemoveTests {
        @Test
        void remove_ok_deletes_when_not_last_admin() {
            ParticipationId id = new ParticipationId(userId, projetId);
            Participation cur = new Participation();
            cur.setId(id);
            cur.setUtilisateur(user);
            cur.setProjet(projet);
            cur.setRole(Role.membre);

            when(repo.findById(id)).thenReturn(Optional.of(cur));

            service.remove(actorId, projetId, userId);

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo).findById(id);
            verify(repo).delete(cur);
            verifyNoMoreInteractions(repo, perm);
            verifyNoInteractions(projetRepo, utilisateurRepo);
        }

        @Test
        void remove_illegal_when_deleting_last_admin() {
            ParticipationId id = new ParticipationId(userId, projetId);
            Participation cur = new Participation();
            cur.setId(id);
            cur.setUtilisateur(user);
            cur.setProjet(projet);
            cur.setRole(Role.administrateur);

            when(repo.findById(id)).thenReturn(Optional.of(cur));
            Participation adminOnly = new Participation();
            adminOnly.setId(new ParticipationId(UUID.randomUUID(), projetId));
            adminOnly.setProjet(projet);
            adminOnly.setRole(Role.administrateur);
            when(repo.findByProjet_Id(projetId)).thenReturn(List.of(adminOnly));

            assertThrows(IllegalStateException.class, () -> service.remove(actorId, projetId, userId));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo).findById(id);
            verify(repo).findByProjet_Id(projetId);
            verify(repo, never()).delete(any());
        }

        @Test
        void remove_not_found_when_absent() {
            ParticipationId id = new ParticipationId(userId, projetId);
            when(repo.findById(id)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.remove(actorId, projetId, userId));

            verify(perm).requireRole(projetId, actorId, Role.administrateur);
            verify(repo).findById(id);
            verify(repo, never()).delete(any());
        }
    }
}