package com.pmt.backend.event;

import java.util.UUID;

// Événement déclenché quand une tâche est assignée à un utilisateur
public record TacheAssigneeCreatedEvent(
        UUID projetId,
        UUID tacheId,
        String tacheTitre,
        String projetNom,
        String assigneeEmail,
        String assigneeUsername,
        String statut,
        String echeanceIso8601,
        String actorEmail
) {}
