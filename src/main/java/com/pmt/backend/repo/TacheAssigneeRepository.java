package com.pmt.backend.repo;

import com.pmt.backend.model.Tache;
import com.pmt.backend.model.TacheAssignee;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.TacheAssigneeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Accès aux relations tâche - utilisateur assigné
public interface TacheAssigneeRepository extends JpaRepository<TacheAssignee, TacheAssigneeId> {

    // Tous les assignés pour une tâche donnée
    List<TacheAssignee> findByTache(Tache tache);

    // Toutes les tâches assignées à un utilisateur donné
    List<TacheAssignee> findByUtilisateur(Utilisateur utilisateur);

    // Vérifie si une tâche est déjà assignée à un utilisateur
    boolean existsByTacheAndUtilisateur(Tache tache, Utilisateur utilisateur);
}
