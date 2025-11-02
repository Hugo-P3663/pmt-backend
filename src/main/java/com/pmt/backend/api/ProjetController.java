package com.pmt.backend.api;

import com.pmt.backend.model.Projet;
import com.pmt.backend.service.ProjetService;
import jakarta.validation.Valid;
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
    public List<Projet> list() {
        return service.listAll();
    }

    @GetMapping("/{id}")
    public Projet get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    public Projet create(@Valid @RequestBody Projet p) {
        return service.create(p);
    }

    @PutMapping("/{id}")
    public Projet update(@PathVariable UUID id, @Valid @RequestBody Projet p) {
        return service.update(id, p);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
