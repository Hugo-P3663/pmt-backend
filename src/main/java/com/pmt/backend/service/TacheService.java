package com.pmt.backend.service;

import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;

import java.util.List;
import java.util.UUID;

// Service de gestion des tâches d'un projet
public interface TacheService {

    // Liste toutes les tâches accessibles pour l'utilisateur
    List<Tache> listAll(UUID actorId);

    // Liste les tâches d'un projet donné
    List<Tache> listByProjet(UUID actorId, UUID projetId);

    // Liste les tâches d'un projet filtrées par statut
    List<Tache> listByProjetAndStatut(UUID actorId, UUID projetId, StatutTache statut);

    // Récupère une tâche par son identifiant en vérifiant les droits de l'utilisateur
    Tache get(UUID actorId, UUID id);

    // Crée une nouvelle tâche dans un projet, pour un acteur donné
    Tache create(UUID actorId, Tache t);

    // Met à jour les informations d'une tâche existante
    Tache update(UUID actorId, UUID id, Tache t);

    // Supprime une tâche
    void delete(UUID actorId, UUID id);

    // Modifie le statut d'une tâche
    Tache changeStatut(UUID actorId, UUID id, StatutTache nouveauStatut);

    // Définit ou modifie la date de fin d'une tâche
    Tache setDateFin(UUID actorId, UUID id, String dateFinIso8601);
}
