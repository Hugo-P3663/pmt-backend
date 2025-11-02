package com.pmt.backend.repo;

import com.pmt.backend.model.Projet;
import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TacheRepository extends JpaRepository<Tache, UUID> {
    List<Tache> findByProjet(Projet projet);
    List<Tache> findByProjetAndStatut(Projet projet, StatutTache statut);
}
