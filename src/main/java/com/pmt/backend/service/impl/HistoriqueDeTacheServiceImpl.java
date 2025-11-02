package com.pmt.backend.service.impl;

import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.model.Tache;
import com.pmt.backend.repo.HistoriqueDeTacheRepository;
import com.pmt.backend.repo.TacheRepository;
import com.pmt.backend.service.HistoriqueDeTacheService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class HistoriqueDeTacheServiceImpl implements HistoriqueDeTacheService {

    private final HistoriqueDeTacheRepository repo;
    private final TacheRepository tacheRepo;

    public HistoriqueDeTacheServiceImpl(HistoriqueDeTacheRepository repo, TacheRepository tacheRepo) {
        this.repo = repo;
        this.tacheRepo = tacheRepo;
    }

    @Override
    public List<HistoriqueDeTache> listByTache(UUID tacheId) {
        Tache t = tacheRepo.findById(tacheId).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));
        return repo.findByTacheOrderByCreeLeDesc(t);
    }
}
