package com.pmt.backend.service;

import com.pmt.backend.model.Invitation;

import java.util.List;
import java.util.UUID;

public interface InvitationService {
    List<Invitation> listByProjet(UUID projetId);
    Invitation send(UUID projetId, String email);
    Invitation updateStatut(UUID invitationId, String statut);
    void delete(UUID invitationId);
}
