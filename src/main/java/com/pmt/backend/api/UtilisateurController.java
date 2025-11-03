package com.pmt.backend.api;

import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService service;

    public UtilisateurController(UtilisateurService service) {
        this.service = service;
    }

    @GetMapping
    public List<Utilisateur> listAll() {
        return service.listAll();
    }

    @GetMapping("/{id}")
    public Utilisateur get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<Utilisateur> create(@Valid @RequestBody Utilisateur u) {
        return ResponseEntity.ok(service.create(u));
    }

    @PutMapping("/{id}")
    public Utilisateur update(@PathVariable UUID id, @Valid @RequestBody Utilisateur u) {
        return service.update(id, u);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
