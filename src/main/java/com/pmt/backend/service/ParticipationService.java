package com.pmt.backend.service;

import com.pmt.backend.model.Participation;

import java.util.List;
import java.util.UUID;

public interface ParticipationService {
    List<Participation> listByProjet(UUID actorId, UUID projetId);
    List<Participation> listByUtilisateur(UUID actorId, UUID utilisateurId);
    Participation add(UUID actorId, UUID projetId, UUID utilisateurId, String roleValue);
    Participation changeRole(UUID actorId, UUID projetId, UUID utilisateurId, String roleValue);
    void remove(UUID actorId, UUID projetId, UUID utilisateurId);
}