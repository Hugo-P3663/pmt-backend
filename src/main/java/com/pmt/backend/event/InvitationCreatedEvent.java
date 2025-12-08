package com.pmt.backend.event;

import java.util.UUID;

// Événement déclenché quand une invitation à un projet est créée
public record InvitationCreatedEvent(
        UUID projetId,
        String projetNom,
        String inviteeEmail,
        String inviterName
) {}
