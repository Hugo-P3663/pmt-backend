package com.pmt.backend.repo;

import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

// Accès aux tâches (par projet et par statut)
public interface TacheRepository extends JpaRepository<Tache, UUID> {

    // Toutes les tâches d’un projet
    List<Tache> findByProjetId(UUID projetId);

    // Toutes les tâches d’un projet filtrées par statut
    List<Tache> findByProjetIdAndStatut(UUID projetId, StatutTache statut);
}
