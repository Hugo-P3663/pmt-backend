package com.pmt.backend.repo;

import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.model.Tache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Accès aux historiques de tâches
public interface HistoriqueDeTacheRepository extends JpaRepository<HistoriqueDeTache, Long> {
    // Récupère l'historique d'une tâche, trié du plus récent au plus ancien
    List<HistoriqueDeTache> findByTacheOrderByCreeLeDesc(Tache tache);
}
