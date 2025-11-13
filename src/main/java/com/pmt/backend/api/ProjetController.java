package com.pmt.backend.api;

import com.pmt.backend.model.Projet;
import com.pmt.backend.service.ProjetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projets")
public class ProjetController {

    private final ProjetService service;

    public ProjetController(ProjetService service) {
        this.service = service;
    }

    @GetMapping
    public List<Projet> listAll() {
        return service.listAll();
    }

    @GetMapping("/mes")
    public List<Projet> listMine(@RequestHeader("X-User-Id") UUID actorId) {
        return service.listMine(actorId);
    }

    @GetMapping("/{id}")
    public Projet get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<Projet> create(@RequestHeader("X-User-Id") UUID actorId,
                                         @Valid @RequestBody Projet p) {
        Projet created = service.create(actorId, p);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Projet update(@RequestHeader("X-User-Id") UUID actorId,
                         @PathVariable UUID id,
                         @Valid @RequestBody Projet p) {
        return service.update(actorId, id, p);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader("X-User-Id") UUID actorId,
                                       @PathVariable UUID id) {
        service.delete(actorId, id);
        return ResponseEntity.noContent().build();
    }
}
