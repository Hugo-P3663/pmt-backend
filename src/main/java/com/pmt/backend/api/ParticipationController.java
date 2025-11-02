package com.pmt.backend.api;

import com.pmt.backend.model.Participation;
import com.pmt.backend.service.ParticipationService;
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

    @GetMapping("/projet/{projetId}")
    public List<Participation> listByProjet(@PathVariable UUID projetId) {
        return service.listByProjet(projetId);
    }

    @GetMapping("/utilisateur/{utilisateurId}")
    public List<Participation> listByUtilisateur(@PathVariable UUID utilisateurId) {
        return service.listByUtilisateur(utilisateurId);
    }

    @PostMapping
    public Participation add(@RequestParam UUID projetId,
                             @RequestParam UUID utilisateurId,
                             @RequestParam String role) {
        return service.add(projetId, utilisateurId, role);
    }

    @DeleteMapping
    public void remove(@RequestParam UUID projetId,
                       @RequestParam UUID utilisateurId) {
        service.remove(projetId, utilisateurId);
    }
}
