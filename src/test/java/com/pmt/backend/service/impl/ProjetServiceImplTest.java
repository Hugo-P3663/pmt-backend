package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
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
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock private ProjetRepository repo;
    @Mock private ParticipationRepository participationRepo;
    @Mock private UtilisateurRepository utilisateurRepo;
    @Mock private PermissionService perm;

    @InjectMocks
    private ProjetServiceImpl service;

    private UUID actorId;
    private UUID projetId;
    private Utilisateur actor;
    private Projet projet;

    @BeforeEach
    void setUp() {
        actorId = UUID.randomUUID();
        projetId = UUID.randomUUID();

        actor = new Utilisateur();
        actor.setId(actorId);
        actor.setNomUtilisateur("alice");
        actor.setEmail("alice@example.com");

        projet = new Projet();
        projet.setId(projetId);
        projet.setNom("Projet X");
        projet.setDescription("desc");
        projet.setAdmin(actor);
    }

    @Test
    @DisplayName("listAll — renvoie repo.findAll()")
    void listAll_returns_all() {
        List<Projet> list = List.of(new Projet(), new Projet());
        when(repo.findAll()).thenReturn(list);

        List<Projet> res = service.listAll();

        assertEquals(2, res.size());
        verify(repo).findAll();
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(participationRepo, utilisateurRepo, perm);
    }

    @Test
    @DisplayName("listMine — renvoie repo.findAllByParticipant(actorId)")
    void listMine_returns_for_actor() {
        List<Projet> mine = List.of(new Projet());
        when(repo.findAllByParticipant(actorId)).thenReturn(mine);

        List<Projet> res = service.listMine(actorId);

        assertEquals(1, res.size());
        verify(repo).findAllByParticipant(actorId);
        verifyNoMoreInteractions(repo);
        verifyNoInteractions(participationRepo, utilisateurRepo, perm);
    }

    @Nested
    @DisplayName("get")
    class GetTests {
        @Test
        void get_ok() {
            doReturn(Optional.of(projet)).when(repo).findById(projetId);

            Projet res = service.get(projetId);

            assertEquals(projetId, res.getId());
            verify(repo).findById(projetId);
        }

        @Test
        void get_not_found() {
            doReturn(Optional.empty()).when(repo).findById(projetId);

            assertThrows(NotFoundException.class, () -> service.get(projetId));
        }
    }

    @Nested
    @DisplayName("create")
    class CreateTests {

        @Test
        void create_ok_sets_admin_and_participation_admin() {
            doReturn(Optional.of(actor)).when(utilisateurRepo).findById(actorId);
            when(repo.existsByAdminAndNom(actor, "Projet X")).thenReturn(false);

            Projet toCreate = new Projet();
            toCreate.setNom("Projet X");
            toCreate.setDescription("desc");

            Projet saved = new Projet();
            saved.setId(projetId);
            saved.setNom("Projet X");
            saved.setDescription("desc");
            saved.setAdmin(actor);

            when(repo.save(any(Projet.class))).thenReturn(saved);
            ArgumentCaptor<Participation> partCaptor = ArgumentCaptor.forClass(Participation.class);

            Projet res = service.create(actorId, toCreate);

            assertEquals(projetId, res.getId());
            assertEquals(actor, res.getAdmin());

            InOrder order = inOrder(utilisateurRepo, repo, participationRepo);
            order.verify(utilisateurRepo).findById(actorId);
            order.verify(repo).existsByAdminAndNom(actor, "Projet X");
            order.verify(repo).save(any(Projet.class));
            order.verify(participationRepo).save(partCaptor.capture());
            order.verifyNoMoreInteractions();

            Participation part = partCaptor.getValue();
            assertEquals(new ParticipationId(actorId, projetId), part.getId());
            assertEquals(actor, part.getUtilisateur());
            assertEquals(saved, part.getProjet());
            assertEquals(Role.administrateur, part.getRole());
            assertNotNull(part.getRejointLe());
        }

        @Test
        void create_user_not_found() {
            doReturn(Optional.empty()).when(utilisateurRepo).findById(actorId);

            assertThrows(NotFoundException.class, () -> service.create(actorId, new Projet()));
            verifyNoInteractions(repo, participationRepo);
        }

        @Test
        void create_conflict_name_taken_for_admin() {
            doReturn(Optional.of(actor)).when(utilisateurRepo).findById(actorId);
            Projet toCreate = new Projet();
            toCreate.setNom("Projet X");
            toCreate.setDescription("desc");

            when(repo.existsByAdminAndNom(actor, "Projet X")).thenReturn(true);

            assertThrows(ConflictException.class, () -> service.create(actorId, toCreate));
            verify(repo, never()).save(any());
            verifyNoInteractions(participationRepo);
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTests {

        @Test
        void update_ok_no_conflict_when_name_or_admin_unchanged() {
            doReturn(Optional.of(projet)).when(repo).findById(projetId);

            Projet patch = new Projet();
            patch.setNom("Projet X");
            patch.setDescription("new desc");
            patch.setDebuteLe(OffsetDateTime.now());

            when(repo.save(any(Projet.class))).thenAnswer(a -> a.getArgument(0));

            Projet res = service.update(actorId, projetId, patch);

            assertEquals("Projet X", res.getNom());
            assertEquals("new desc", res.getDescription());
            assertEquals(actor, res.getAdmin());

            InOrder order = inOrder(repo, perm);
            order.verify(repo).findById(projetId);
            order.verify(perm).requireRole(projetId, actorId, Role.administrateur);
            order.verify(repo).save(any(Projet.class));
            order.verifyNoMoreInteractions();
        }

        @Test
        void update_conflict_on_name_with_same_admin() {
            doReturn(Optional.of(projet)).when(repo).findById(projetId);

            Projet patch = new Projet();
            patch.setNom("Projet Y");

            when(repo.existsByAdminAndNom(actor, "Projet Y")).thenReturn(true);

            assertThrows(ConflictException.class, () -> service.update(actorId, projetId, patch));
            verify(repo, never()).save(any());
        }

        @Test
        void update_conflict_on_name_with_admin_change() {
            doReturn(Optional.of(projet)).when(repo).findById(projetId);

            Utilisateur newAdmin = new Utilisateur();
            UUID newAdminId = UUID.randomUUID();
            newAdmin.setId(newAdminId);
            newAdmin.setEmail("bob@example.com");
            newAdmin.setNomUtilisateur("bob");

            Projet patch = new Projet();
            patch.setAdmin(newAdmin);
            patch.setNom("Projet Y");

            when(repo.existsByAdminAndNom(newAdmin, "Projet Y")).thenReturn(true);

            assertThrows(ConflictException.class, () -> service.update(actorId, projetId, patch));
            verify(repo, never()).save(any());
        }

        @Test
        void update_ok_applies_admin_and_name_when_not_conflicting() {
            doReturn(Optional.of(projet)).when(repo).findById(projetId);

            Utilisateur newAdmin = new Utilisateur();
            UUID newAdminId = UUID.randomUUID();
            newAdmin.setId(newAdminId);
            newAdmin.setEmail("bob@example.com");
            newAdmin.setNomUtilisateur("bob");

            Projet patch = new Projet();
            patch.setAdmin(newAdmin);
            patch.setNom("Projet Y");
            patch.setDescription("D2");

            when(repo.existsByAdminAndNom(newAdmin, "Projet Y")).thenReturn(false);
            when(repo.save(any(Projet.class))).thenAnswer(a -> a.getArgument(0));

            Projet res = service.update(actorId, projetId, patch);

            assertEquals("Projet Y", res.getNom());
            assertEquals("D2", res.getDescription());
            assertEquals(newAdmin, res.getAdmin());

            verify(repo).save(any(Projet.class));
        }

        @Test
        void update_not_found_project() {
            doReturn(Optional.empty()).when(repo).findById(projetId);

            assertThrows(NotFoundException.class, () -> service.update(actorId, projetId, new Projet()));
            verify(perm, never()).requireRole(any(), any(), any());
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTests {

        @Test
        void delete_ok_after_requireRole() {
            doReturn(Optional.of(projet)).when(repo).findById(projetId);

            service.delete(actorId, projetId);

            InOrder order = inOrder(repo, perm);
            order.verify(repo).findById(projetId);
            order.verify(perm).requireRole(projetId, actorId, Role.administrateur);
            order.verify(repo).delete(projet);
            order.verifyNoMoreInteractions();
        }

        @Test
        void delete_not_found() {
            doReturn(Optional.empty()).when(repo).findById(projetId);

            assertThrows(NotFoundException.class, () -> service.delete(actorId, projetId));
            verify(perm, never()).requireRole(any(), any(), any());
            verify(repo, never()).delete(any());
        }
    }
}
