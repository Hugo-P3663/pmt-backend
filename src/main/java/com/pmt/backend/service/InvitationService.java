package com.pmt.backend.service;

import com.pmt.backend.model.Invitation;

import java.util.List;
import java.util.UUID;

public interface InvitationService {
    List<Invitation> listByProjet(UUID actorId, UUID projetId);
    Invitation send(UUID actorId, UUID projetId, String email);
    Invitation updateStatut(UUID actorId, UUID invitationId, String statut);
    void delete(UUID actorId, UUID invitationId);
    List<Invitation> listMine(UUID actorId);
}
