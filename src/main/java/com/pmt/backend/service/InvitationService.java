package com.pmt.backend.service;

import com.pmt.backend.model.Invitation;

import java.util.List;
import java.util.UUID;

// Service métier pour gérer les invitations à rejoindre un projet
public interface InvitationService {

    // Liste toutes les invitations liées à un projet, après contrôle des droits de l'acteur
    List<Invitation> listByProjet(UUID actorId, UUID projetId);

    // Envoie une nouvelle invitation pour un projet à l'adresse email donnée
    Invitation send(UUID actorId, UUID projetId, String email);

    // Met à jour le statut d'une invitation
    Invitation updateStatut(UUID actorId, UUID invitationId, String statut);

    // Supprime une invitation (annulation par un administrateur, par exemple)
    void delete(UUID actorId, UUID invitationId);

    // Liste les invitations adressées à l'utilisateur identifié par actorId
    List<Invitation> listMine(UUID actorId);
}
