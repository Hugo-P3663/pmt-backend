package com.pmt.backend.api;

import com.pmt.backend.model.Participation;
import com.pmt.backend.service.ParticipationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/participations")
public class ParticipationController {

    private final ParticipationService service;

    public ParticipationController(ParticipationService service) {
        this.service = service;
    }

    @GetMapping("/projets/{projetId}")
    public List<Participation> listByProjet(@RequestHeader("X-User-Id") UUID actorId,
                                            @PathVariable UUID projetId) {
        return service.listByProjet(actorId, projetId);
    }

    @GetMapping("/utilisateurs/{utilisateurId}")
    public List<Participation> listByUtilisateur(@RequestHeader("X-User-Id") UUID actorId,
                                                 @PathVariable UUID utilisateurId) {
        return service.listByUtilisateur(actorId, utilisateurId);
    }

    @PostMapping("/projets/{projetId}/utilisateurs/{utilisateurId}")
    public ResponseEntity<Participation> add(@RequestHeader("X-User-Id") UUID actorId,
                                             @PathVariable UUID projetId,
                                             @PathVariable UUID utilisateurId,
                                             @RequestParam("role") String role) {
        return ResponseEntity.ok(service.add(actorId, projetId, utilisateurId, role));
    }

    @PatchMapping("/projets/{projetId}/utilisateurs/{utilisateurId}/role")
    public Participation changeRole(@RequestHeader("X-User-Id") UUID actorId,
                                    @PathVariable UUID projetId,
                                    @PathVariable UUID utilisateurId,
                                    @RequestParam("role") String role) {
        return service.changeRole(actorId, projetId, utilisateurId, role);
    }

    @DeleteMapping("/projets/{projetId}/utilisateurs/{utilisateurId}")
    public ResponseEntity<Void> remove(@RequestHeader("X-User-Id") UUID actorId,
                                       @PathVariable UUID projetId,
                                       @PathVariable UUID utilisateurId) {
        service.remove(actorId, projetId, utilisateurId);
        return ResponseEntity.noContent().build();
    }
}
