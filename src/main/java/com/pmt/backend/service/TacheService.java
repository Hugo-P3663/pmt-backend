package com.pmt.backend.service;

import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;

import java.util.List;
import java.util.UUID;

public interface TacheService {
    List<Tache> listAll();
    List<Tache> listByProjet(UUID projetId);
    List<Tache> listByProjetAndStatut(UUID projetId, StatutTache statut);
    Tache get(UUID id);
    Tache create(Tache t);
    Tache update(UUID id, Tache t);
    void delete(UUID id);

    Tache changeStatut(UUID id, StatutTache nouveauStatut, UUID auteurId);
}
