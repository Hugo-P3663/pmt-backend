package com.pmt.backend.api;

import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;
import com.pmt.backend.service.TacheService;
import jakarta.validation.Valid;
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
    public List<Tache> list() {
        return service.listAll();
    }

    @GetMapping("/projet/{projetId}")
    public List<Tache> listByProjet(@PathVariable UUID projetId,
                                    @RequestParam(name = "statut", required = false) StatutTache statut) {
        return (statut == null)
                ? service.listByProjet(projetId)
                : service.listByProjetAndStatut(projetId, statut);
    }

    @GetMapping("/{id}")
    public Tache get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    public Tache create(@Valid @RequestBody Tache t) {
        return service.create(t);
    }

    @PutMapping("/{id}")
    public Tache update(@PathVariable UUID id, @Valid @RequestBody Tache t) {
        return service.update(id, t);
    }

    @PatchMapping("/{id}/statut")
    public Tache changeStatut(@PathVariable UUID id,
                              @RequestParam("value") StatutTache value,
                              @RequestParam(value = "auteurId", required = false) UUID auteurId) {
        return service.changeStatut(id, value, auteurId);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}