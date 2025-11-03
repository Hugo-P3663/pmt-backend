package com.pmt.backend.service;

import com.pmt.backend.model.HistoriqueDeTache;

import java.util.List;
import java.util.UUID;

public interface HistoriqueDeTacheService {
    List<HistoriqueDeTache> listByTache(UUID actorId, UUID tacheId);
}
