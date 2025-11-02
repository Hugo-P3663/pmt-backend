package com.pmt.backend.repo;

import com.pmt.backend.model.Tache;
import com.pmt.backend.model.TacheAssignee;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.TacheAssigneeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TacheAssigneeRepository extends JpaRepository<TacheAssignee, TacheAssigneeId> {
    List<TacheAssignee> findByTache(Tache tache);
    List<TacheAssignee> findByUtilisateur(Utilisateur utilisateur);
    boolean existsByTacheAndUtilisateur(Tache tache, Utilisateur utilisateur);
}
