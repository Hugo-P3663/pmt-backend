package com.pmt.backend.event;

import java.util.UUID;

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
