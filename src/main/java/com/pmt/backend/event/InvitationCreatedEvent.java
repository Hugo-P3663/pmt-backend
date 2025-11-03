package com.pmt.backend.event;

import java.util.UUID;

public record InvitationCreatedEvent(
        UUID projetId,
        String projetNom,
        String inviteeEmail,
        String inviterName
) {}
