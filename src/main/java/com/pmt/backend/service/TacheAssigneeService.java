package com.pmt.backend.service;

import com.pmt.backend.model.TacheAssignee;

import java.util.List;
import java.util.UUID;

public interface TacheAssigneeService {
    List<TacheAssignee> listByTache(UUID tacheId);
    List<TacheAssignee> listByUtilisateur(UUID utilisateurId);
    TacheAssignee assign(UUID tacheId, UUID utilisateurId);
    void unassign(UUID tacheId, UUID utilisateurId);
}
