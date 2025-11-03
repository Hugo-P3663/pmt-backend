package com.pmt.backend.service;

import com.pmt.backend.model.TacheAssignee;

import java.util.List;
import java.util.UUID;

public interface TacheAssigneeService {
    List<TacheAssignee> listByTache(UUID actorId, UUID tacheId);
    List<TacheAssignee> listByUtilisateur(UUID actorId, UUID utilisateurId);
    TacheAssignee assign(UUID actorId, UUID tacheId, UUID utilisateurId);
    void unassign(UUID actorId, UUID tacheId, UUID utilisateurId);
}
