package com.pmt.backend.service;

import com.pmt.backend.model.TacheAssignee;

import java.util.List;
import java.util.UUID;

// Service métier pour gérer les utilisateurs assignés aux tâches
public interface TacheAssigneeService {

    // Liste les utilisateurs assignés pour une tâche donnée
    List<TacheAssignee> listByTache(UUID actorId, UUID tacheId);

    // Liste les assignations de taches pour un utilisateur donné
    List<TacheAssignee> listByUtilisateur(UUID actorId, UUID utilisateurId);

    // Assigne un utilisateur à une tâche
    TacheAssignee assign(UUID actorId, UUID tacheId, UUID utilisateurId);

    // Retire l’assignation d’un utilisateur pour une tâche
    void unassign(UUID actorId, UUID tacheId, UUID utilisateurId);
}
