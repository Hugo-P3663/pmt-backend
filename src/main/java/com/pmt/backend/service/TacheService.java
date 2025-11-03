package com.pmt.backend.service;

import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;

import java.util.List;
import java.util.UUID;

public interface TacheService {
    List<Tache> listAll(UUID actorId);
    List<Tache> listByProjet(UUID actorId, UUID projetId);
    List<Tache> listByProjetAndStatut(UUID actorId, UUID projetId, StatutTache statut);
    Tache get(UUID actorId, UUID id);
    Tache create(UUID actorId, Tache t);
    Tache update(UUID actorId, UUID id, Tache t);
    void delete(UUID actorId, UUID id);
    Tache changeStatut(UUID actorId, UUID id, StatutTache nouveauStatut);
    Tache setDateFin(UUID actorId, UUID id, String dateFinIso8601);
}
