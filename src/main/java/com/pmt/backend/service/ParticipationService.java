package com.pmt.backend.service;

import com.pmt.backend.model.Participation;

import java.util.List;
import java.util.UUID;

public interface ParticipationService {
    List<Participation> listByProjet(UUID projetId);
    List<Participation> listByUtilisateur(UUID utilisateurId);
    Participation add(UUID projetId, UUID utilisateurId, String role);
    void remove(UUID projetId, UUID utilisateurId);
}
