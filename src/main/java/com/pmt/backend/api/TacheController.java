package com.pmt.backend.api;

import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;
import com.pmt.backend.service.TacheService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/taches")
public class TacheController {

    private final TacheService service;

    public TacheController(TacheService service) {
        this.service = service;
    }

    @GetMapping
    public List<Tache> listAll(@RequestHeader("X-User-Id") UUID actorId) {
        return service.listAll(actorId);
    }

    @GetMapping("/projets/{projetId}")
    public List<Tache> listByProjet(@RequestHeader("X-User-Id") UUID actorId,
                                    @PathVariable UUID projetId) {
        return service.listByProjet(actorId, projetId);
    }

    @GetMapping("/projets/{projetId}/statuts/{statut}")
    public List<Tache> listByProjetAndStatut(@RequestHeader("X-User-Id") UUID actorId,
                                             @PathVariable UUID projetId,
                                             @PathVariable StatutTache statut) {
        return service.listByProjetAndStatut(actorId, projetId, statut);
    }

    @GetMapping("/{id}")
    public Tache get(@RequestHeader("X-User-Id") UUID actorId,
                     @PathVariable UUID id) {
        return service.get(actorId, id);
    }

    @PostMapping
    public ResponseEntity<Tache> create(@RequestHeader("X-User-Id") UUID actorId,
                                        @Valid @RequestBody Tache t) {
        Tache created = service.create(actorId, t);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Tache update(@RequestHeader("X-User-Id") UUID actorId,
                        @PathVariable UUID id,
                        @Valid @RequestBody Tache t) {
        return service.update(actorId, id, t);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader("X-User-Id") UUID actorId,
                                       @PathVariable UUID id) {
        service.delete(actorId, id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/statut")
    public Tache changeStatut(@RequestHeader("X-User-Id") UUID actorId,
                              @PathVariable UUID id,
                              @RequestParam StatutTache statut) {
        return service.changeStatut(actorId, id, statut);
    }

    @PatchMapping("/{id}/date-fin")
    public Tache setDateFin(@RequestHeader("X-User-Id") UUID actorId,
                            @PathVariable UUID id,
                            @RequestParam(required = false) String dateFinIso8601) {
        return service.setDateFin(actorId, id, dateFinIso8601);
    }
}
