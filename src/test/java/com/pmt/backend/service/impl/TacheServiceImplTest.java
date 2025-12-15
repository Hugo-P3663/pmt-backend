package com.pmt.backend.service.impl;

import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.*;
import com.pmt.backend.repo.HistoriqueDeTacheRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.repo.TacheRepository;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.PermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class TacheServiceImplTest {

    @Mock private TacheRepository repo;
    @Mock private ProjetRepository projetRepo;
    @Mock private UtilisateurRepository utilisateurRepo;
    @Mock private HistoriqueDeTacheRepository histRepo;
    @Mock private PermissionService perm;

    @InjectMocks
    private TacheServiceImpl service;

    private UUID actorId;
    private UUID projetId;
    private UUID tacheId;

    private Projet projet;
    private Tache tache;

    @BeforeEach
    void setUp() {
        actorId = UUID.randomUUID();
        projetId = UUID.randomUUID();
        tacheId = UUID.randomUUID();

        projet = new Projet();
        projet.setId(projetId);
        projet.setNom("Projet Z");

        tache = new Tache();
        tache.setId(tacheId);
        tache.setProjet(projet);
        tache.setTitre("T1");
        tache.setDescription("D1");
        tache.setPriorite("P1");
        tache.setEcheanceLe(OffsetDateTime.parse("2025-12-31T10:00:00Z"));
        tache.setStatut(StatutTache.en_cours);
    }

    @Test
    @DisplayName("listAll — renvoie repo.findAll() (pas de permission exigée)")
    void listAll_returns_all() {
        when(repo.findAll()).thenReturn(List.of(new Tache(), new Tache()));

        List<Tache> res = service.listAll(actorId);

        assertEquals(2, res.size());
        verify(repo).findAll();
        verifyNoInteractions(perm, projetRepo, utilisateurRepo, histRepo);
    }

    @Nested
    @DisplayName("listByProjet")
    class ListByProjetTests {
        @Test
        void list_ok_requires_participant_and_project_exists() {
            doReturn(Optional.of(projet)).when(projetRepo).findById(projetId);
            when(repo.findByProjetId(projetId)).thenReturn(List.of(new Tache()));

            List<Tache> res = service.listByProjet(actorId, projetId);

            assertEquals(1, res.size());
            InOrder order = inOrder(perm, projetRepo, repo);
            order.verify(perm).requireParticipant(projetId, actorId);
            order.verify(projetRepo).findById(projetId);
            order.verify(repo).findByProjetId(projetId);
            order.verifyNoMoreInteractions();
        }

        @Test
        void list_not_found_when_project_absent() {
            doReturn(Optional.empty()).when(projetRepo).findById(projetId);

            assertThrows(NotFoundException.class, () -> service.listByProjet(actorId, projetId));
            verify(repo, never()).findByProjetId(any());
        }
    }

    @Nested
    @DisplayName("listByProjetAndStatut")
    class ListByProjetAndStatutTests {
        @Test
        void list_ok_requires_participant_and_project_exists() {
            doReturn(Optional.of(projet)).when(projetRepo).findById(projetId);
            when(repo.findByProjetIdAndStatut(projetId, StatutTache.en_cours))
                    .thenReturn(List.of(new Tache()));

            List<Tache> res = service.listByProjetAndStatut(actorId, projetId, StatutTache.en_cours);

            assertEquals(1, res.size());
            InOrder order = inOrder(perm, projetRepo, repo);
            order.verify(perm).requireParticipant(projetId, actorId);
            order.verify(projetRepo).findById(projetId);
            order.verify(repo).findByProjetIdAndStatut(projetId, StatutTache.en_cours);
            order.verifyNoMoreInteractions();
        }

        @Test
        void list_not_found_when_project_absent() {
            doReturn(Optional.empty()).when(projetRepo).findById(projetId);

            assertThrows(NotFoundException.class,
                    () -> service.listByProjetAndStatut(actorId, projetId, StatutTache.en_cours));
            verify(repo, never()).findByProjetIdAndStatut(any(), any());
        }
    }

    @Nested
    @DisplayName("get")
    class GetTests {
        @Test
        void get_ok_requires_participant_on_task_project() {
            doReturn(Optional.of(tache)).when(repo).findById(tacheId);

            Tache res = service.get(actorId, tacheId);

            assertEquals(tacheId, res.getId());
            verify(perm).requireParticipant(projetId, actorId);
        }

        @Test
        void get_not_found() {
            doReturn(Optional.empty()).when(repo).findById(tacheId);

            assertThrows(NotFoundException.class, () -> service.get(actorId, tacheId));
        }
    }

    @Nested
    @DisplayName("create")
    class CreateTests {
        @Test
        void create_ok_requires_role_and_project_exists_and_saves() {
            Tache req = new Tache();
            req.setProjet(projet);
            req.setTitre("Nouveau");
            doReturn(Optional.of(projet)).when(projetRepo).findById(projetId);
            when(repo.save(any(Tache.class))).thenAnswer(a -> a.getArgument(0));

            Tache saved = service.create(actorId, req);

            assertEquals(projetId, saved.getProjet().getId());
            verify(perm).requireRole(projetId, actorId, Role.administrateur, Role.membre);
            verify(projetRepo).findById(projetId);
            verify(repo).save(any(Tache.class));
        }

        @Test
        void create_illegal_when_project_missing() {
            Tache req = new Tache();
            assertThrows(IllegalArgumentException.class, () -> service.create(actorId, req));
            req.setProjet(new Projet());
            assertThrows(IllegalArgumentException.class, () -> service.create(actorId, req));
        }

        @Test
        void create_not_found_when_project_absent() {
            Tache req = new Tache();
            Projet ref = new Projet();
            ref.setId(projetId);
            req.setProjet(ref);
            doReturn(Optional.empty()).when(projetRepo).findById(projetId);

            assertThrows(NotFoundException.class, () -> service.create(actorId, req));
            verify(repo, never()).save(any());
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTests {
        @Test
        void update_ok_saves_and_logs_only_changes() {
            doReturn(Optional.of(tache)).when(repo).findById(tacheId);
            when(repo.save(any(Tache.class))).thenAnswer(a -> a.getArgument(0));
            doReturn(Optional.of(new Utilisateur() {{ setId(actorId); }})).when(utilisateurRepo).findById(actorId);

            Tache patch = new Tache();
            patch.setTitre("T2");
            patch.setDescription("D1");
            patch.setPriorite("P2");
            patch.setEcheanceLe(tache.getEcheanceLe());

            ArgumentCaptor<HistoriqueDeTache> histCaptor = ArgumentCaptor.forClass(HistoriqueDeTache.class);

            Tache res = service.update(actorId, tacheId, patch);

            assertEquals("T2", res.getTitre());
            assertEquals("P2", res.getPriorite());

            verify(histRepo, times(2)).save(histCaptor.capture());
            List<HistoriqueDeTache> logs = histCaptor.getAllValues();
            assertTrue(logs.stream().anyMatch(h -> h.getAncienneValeur().startsWith("titre=")
                    && h.getNouvelleValeur().startsWith("titre=")));
            assertTrue(logs.stream().anyMatch(h -> h.getAncienneValeur().startsWith("priorite=")
                    && h.getNouvelleValeur().startsWith("priorite=")));

            InOrder order = inOrder(repo, perm, histRepo);
            order.verify(repo).findById(tacheId);
            order.verify(perm).requireRole(projetId, actorId, Role.administrateur, Role.membre);
            order.verify(repo).save(any(Tache.class));
        }

        @Test
        void update_not_found() {
            doReturn(Optional.empty()).when(repo).findById(tacheId);
            assertThrows(NotFoundException.class, () -> service.update(actorId, tacheId, new Tache()));
            verify(perm, never()).requireRole(any(), any(), any());
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTests {
        @Test
        void delete_ok_requires_role_and_deletes() {
            doReturn(Optional.of(tache)).when(repo).findById(tacheId);

            service.delete(actorId, tacheId);

            InOrder order = inOrder(repo, perm);
            order.verify(repo).findById(tacheId);
            order.verify(perm).requireRole(projetId, actorId, Role.administrateur, Role.membre);
            order.verify(repo).delete(tache);
        }

        @Test
        void delete_not_found() {
            doReturn(Optional.empty()).when(repo).findById(tacheId);
            assertThrows(NotFoundException.class, () -> service.delete(actorId, tacheId));
            verify(repo, never()).delete(any());
        }
    }

    @Nested
    @DisplayName("changeStatut")
    class ChangeStatutTests {
        @Test
        void changeStatut_ok_updates_and_logs_and_sets_echeance_if_termine_without_date() {
            Tache t2 = new Tache();
            t2.setId(tacheId);
            t2.setProjet(projet);
            t2.setStatut(StatutTache.en_cours);
            t2.setEcheanceLe(null);
            doReturn(Optional.of(t2)).when(repo).findById(tacheId);
            when(repo.save(any(Tache.class))).thenAnswer(a -> a.getArgument(0));
            doReturn(Optional.of(new Utilisateur() {{ setId(actorId); }})).when(utilisateurRepo).findById(actorId);

            ArgumentCaptor<HistoriqueDeTache> histCaptor = ArgumentCaptor.forClass(HistoriqueDeTache.class);

            Tache res = service.changeStatut(actorId, tacheId, StatutTache.termine);

            assertEquals(StatutTache.termine, res.getStatut());
            assertNotNull(res.getEcheanceLe());
            verify(histRepo).save(histCaptor.capture());
            HistoriqueDeTache h = histCaptor.getValue();
            assertEquals("modification", h.getTypeChangement());
            assertTrue("EN_COURS".equalsIgnoreCase(h.getAncienneValeur()));
            assertEquals("termine", h.getNouvelleValeur());
        }

        @Test
        void changeStatut_noop_when_same_statut() {
            doReturn(Optional.of(tache)).when(repo).findById(tacheId);

            Tache res = service.changeStatut(actorId, tacheId, StatutTache.en_cours);

            assertSame(tache, res);
            verify(histRepo, never()).save(any());
            verify(repo, never()).save(any());
        }

        @Test
        void changeStatut_not_found() {
            doReturn(Optional.empty()).when(repo).findById(tacheId);
            assertThrows(NotFoundException.class, () -> service.changeStatut(actorId, tacheId, StatutTache.termine));
        }
    }

    @Nested
    @DisplayName("setDateFin")
    class SetDateFinTests {
        @Test
        void setDateFin_sets_and_logs_when_changed() {
            Tache t2 = new Tache();
            t2.setId(tacheId);
            t2.setProjet(projet);
            t2.setEcheanceLe(null);
            doReturn(Optional.of(t2)).when(repo).findById(tacheId);
            when(repo.save(any(Tache.class))).thenAnswer(a -> a.getArgument(0));
            doReturn(Optional.of(new Utilisateur() {{ setId(actorId); }})).when(utilisateurRepo).findById(actorId);

            ArgumentCaptor<HistoriqueDeTache> histCaptor = ArgumentCaptor.forClass(HistoriqueDeTache.class);

            Tache res = service.setDateFin(actorId, tacheId, "2025-11-01T00:00:00Z");

            assertEquals(OffsetDateTime.parse("2025-11-01T00:00:00Z"), res.getEcheanceLe());
            verify(histRepo).save(histCaptor.capture());
            HistoriqueDeTache h = histCaptor.getValue();
            assertEquals("modification", h.getTypeChangement());
            assertNull(h.getAncienneValeur());
            assertEquals("2025-11-01T00:00Z", h.getNouvelleValeur());
        }

        @Test
        void setDateFin_unsets_and_logs_when_changed_to_null() {
            Tache t2 = new Tache();
            t2.setId(tacheId);
            t2.setProjet(projet);
            t2.setEcheanceLe(OffsetDateTime.parse("2025-10-01T00:00:00Z"));
            doReturn(Optional.of(t2)).when(repo).findById(tacheId);
            when(repo.save(any(Tache.class))).thenAnswer(a -> a.getArgument(0));
            doReturn(Optional.of(new Utilisateur() {{ setId(actorId); }})).when(utilisateurRepo).findById(actorId);

            ArgumentCaptor<HistoriqueDeTache> histCaptor = ArgumentCaptor.forClass(HistoriqueDeTache.class);

            Tache res = service.setDateFin(actorId, tacheId, null);

            assertNull(res.getEcheanceLe());
            verify(histRepo).save(histCaptor.capture());
            HistoriqueDeTache h = histCaptor.getValue();
            assertEquals("modification", h.getTypeChangement());
            assertEquals("2025-10-01T00:00Z", h.getAncienneValeur());
            assertNull(h.getNouvelleValeur());
        }

        @Test
        void setDateFin_not_found() {
            doReturn(Optional.empty()).when(repo).findById(tacheId);
            assertThrows(NotFoundException.class, () -> service.setDateFin(actorId, tacheId, "2025-11-01T00:00:00Z"));
        }
    }
}
