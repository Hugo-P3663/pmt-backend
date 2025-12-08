package com.pmt.backend.service;

import com.pmt.backend.model.HistoriqueDeTache;

import java.util.List;
import java.util.UUID;

// Service permettant de consulter l'historique des changements d'une tâche
public interface HistoriqueDeTacheService {

    // Retourne la liste des entrées d'historique pour une tâche donnée,
    // après vérification des droits de l'acteur (actorId) sur le projet associé
    List<HistoriqueDeTache> listByTache(UUID actorId, UUID tacheId);
}
