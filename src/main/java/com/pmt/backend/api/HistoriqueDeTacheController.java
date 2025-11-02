package com.pmt.backend.api;

import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.service.HistoriqueDeTacheService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/historique")
public class HistoriqueDeTacheController {

    private final HistoriqueDeTacheService service;

    public HistoriqueDeTacheController(HistoriqueDeTacheService service) {
        this.service = service;
    }

    @GetMapping("/tache/{tacheId}")
    public List<HistoriqueDeTache> listByTache(@PathVariable UUID tacheId) {
        return service.listByTache(tacheId);
    }
}
