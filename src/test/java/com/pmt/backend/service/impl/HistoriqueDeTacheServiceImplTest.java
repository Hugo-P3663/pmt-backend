package com.pmt.backend.service.impl;

import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Tache;
import com.pmt.backend.repo.HistoriqueDeTacheRepository;
import com.pmt.backend.repo.TacheRepository;
import com.pmt.backend.service.PermissionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class HistoriqueDeTacheServiceImplTest {

    @Mock
    private HistoriqueDeTacheRepository repo;

    @Mock
    private TacheRepository tacheRepo;

    @Mock
    private PermissionService perm;

    @InjectMocks
    private HistoriqueDeTacheServiceImpl service;

    @Test
    @DisplayName("listByTache — succès avec types mixtes: Tache/Projet en UUID, Historique en Long")
    void listByTache_success_mixed_ids() {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();
        UUID tacheId = UUID.randomUUID();

        Projet p = new Projet();
        p.setId(projetId);
        p.setNom("Projet A");

        Tache t = new Tache();
        t.setId(tacheId);
        t.setProjet(p);

        HistoriqueDeTache h1 = new HistoriqueDeTache();
        h1.setId(1L);
        h1.setTache(t);
        h1.setCreeLe(OffsetDateTime.now().minusHours(1));

        HistoriqueDeTache h2 = new HistoriqueDeTache();
        h2.setId(2L);
        h2.setTache(t);
        h2.setCreeLe(OffsetDateTime.now());

        when(tacheRepo.findById(tacheId)).thenReturn(Optional.of(t));
        when(repo.findByTacheOrderByCreeLeDesc(t)).thenReturn(List.of(h2, h1));

        var result = service.listByTache(actorId, tacheId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(2L, result.get(0).getId());
        assertEquals(1L, result.get(1).getId());

        verify(tacheRepo, times(1)).findById(tacheId);
        verify(perm, times(1)).requireParticipant(projetId, actorId);
        verify(repo, times(1)).findByTacheOrderByCreeLeDesc(t);

        InOrder inOrder = inOrder(tacheRepo, perm, repo);
        inOrder.verify(tacheRepo).findById(tacheId);
        inOrder.verify(perm).requireParticipant(projetId, actorId);
        inOrder.verify(repo).findByTacheOrderByCreeLeDesc(t);
        inOrder.verifyNoMoreInteractions();

        verifyNoMoreInteractions(tacheRepo, perm, repo);
    }

    @Test
    @DisplayName("listByTache — tâche introuvable: NotFoundException, aucun appel permission/repo historique")
    void listByTache_task_not_found() {
        UUID actorId = UUID.randomUUID();
        UUID tacheId = UUID.randomUUID();

        when(tacheRepo.findById(tacheId)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> service.listByTache(actorId, tacheId));
        assertTrue(ex.getMessage().contains(tacheId.toString()));

        verify(tacheRepo, times(1)).findById(tacheId);
        verifyNoInteractions(perm, repo);
        verifyNoMoreInteractions(tacheRepo);
    }
}
