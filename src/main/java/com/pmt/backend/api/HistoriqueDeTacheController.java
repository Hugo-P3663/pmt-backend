package com.pmt.backend.api;

import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.service.HistoriqueDeTacheService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/historiques")
public class HistoriqueDeTacheController {

    private final HistoriqueDeTacheService service;

    public HistoriqueDeTacheController(HistoriqueDeTacheService service) {
        this.service = service;
    }

    @GetMapping("/taches/{tacheId}")
    public List<HistoriqueDeTache> listByTache(@RequestHeader("X-User-Id") UUID actorId,
                                               @PathVariable UUID tacheId) {
        return service.listByTache(actorId, tacheId);
    }
}
