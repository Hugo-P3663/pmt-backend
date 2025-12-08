package com.pmt.backend.service.impl;

import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.model.Tache;
import com.pmt.backend.repo.HistoriqueDeTacheRepository;
import com.pmt.backend.repo.TacheRepository;
import com.pmt.backend.service.HistoriqueDeTacheService;
import com.pmt.backend.service.PermissionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class HistoriqueDeTacheServiceImpl implements HistoriqueDeTacheService {

    private final HistoriqueDeTacheRepository repo;
    private final TacheRepository tacheRepo;
    private final PermissionService perm;

    public HistoriqueDeTacheServiceImpl(HistoriqueDeTacheRepository repo,
                                        TacheRepository tacheRepo,
                                        PermissionService perm) {
        this.repo = repo;
        this.tacheRepo = tacheRepo;
        this.perm = perm;
    }

    @Override
    public List<HistoriqueDeTache> listByTache(UUID actorId, UUID tacheId) {
        // Récupère la tâche ou lance une 404 si elle n’existe pas
        Tache t = tacheRepo.findById(tacheId)
                .orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));

        // Vérifie que l’acteur est bien participant au projet de la tâche
        perm.requireParticipant(t.getProjet().getId(), actorId);

        // Retourne l’historique trié du plus récent au plus ancien
        return repo.findByTacheOrderByCreeLeDesc(t);
    }
}
