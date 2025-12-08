package com.pmt.backend.service;

import com.pmt.backend.model.Projet;

import java.util.List;
import java.util.UUID;

// Service de gestion des projets
public interface ProjetService {

    // Liste tous les projets
    List<Projet> listAll();

    // Liste les projets auxquels l'utilisateur identifié par actorId participe
    List<Projet> listMine(UUID actorId);

    // Récupère un projet par son identifiant
    Projet get(UUID id);

    // Crée un nouveau projet pour l'utilisateur donné
    Projet create(UUID actorId, Projet p);

    // Met à jour un projet existant
    Projet update(UUID actorId, UUID id, Projet p);

    // Supprime un projet
    void delete(UUID actorId, UUID id);
}
