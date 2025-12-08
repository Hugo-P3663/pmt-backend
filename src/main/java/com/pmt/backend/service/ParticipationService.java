package com.pmt.backend.service;

import com.pmt.backend.model.Participation;

import java.util.List;
import java.util.UUID;

// Service métier pour gérer les participations utilisateur - projet
public interface ParticipationService {

    // Liste les participations pour un projet donné
    List<Participation> listByProjet(UUID actorId, UUID projetId);

    // Liste les projets auxquels un utilisateur participe
    List<Participation> listByUtilisateur(UUID actorId, UUID utilisateurId);

    // Ajoute un utilisateur à un projet avec le rôle fourni
    Participation add(UUID actorId, UUID projetId, UUID utilisateurId, String roleValue);

    // Modifie le rôle d'un utilisateur sur un projet
    Participation changeRole(UUID actorId, UUID projetId, UUID utilisateurId, String roleValue);

    // Retire un utilisateur d'un projet
    void remove(UUID actorId, UUID projetId, UUID utilisateurId);
}
