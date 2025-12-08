package com.pmt.backend.service;

import com.pmt.backend.model.Role;

import java.util.UUID;

// Service de permissions pour contrôler l'accès aux projets et leurs ressources
public interface PermissionService {

    // Vérifie que l'utilisateur (actorId) participe au projet
    void requireParticipant(UUID projetId, UUID actorId);

    // Vérifie que l'utilisateur possède l'un des rôles autorisés sur le projet
    void requireRole(UUID projetId, UUID actorId, Role... allowed);

    // Indique si l'utilisateur est participant du projet
    boolean isParticipant(UUID projetId, UUID userId);

    // Retourne le rôle de l'utilisateur sur le projet
    Role getRole(UUID projetId, UUID userId);
}
