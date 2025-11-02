package com.pmt.backend.repo;

import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.model.Tache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueDeTacheRepository extends JpaRepository<HistoriqueDeTache, Long> {
    List<HistoriqueDeTache> findByTacheOrderByCreeLeDesc(Tache tache);
}
