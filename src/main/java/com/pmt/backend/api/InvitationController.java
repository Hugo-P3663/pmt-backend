package com.pmt.backend.api;

import com.pmt.backend.model.Invitation;
import com.pmt.backend.service.InvitationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {

    private final InvitationService service;

    public InvitationController(InvitationService service) {
        this.service = service;
    }

    @GetMapping("/projet/{projetId}")
    public List<Invitation> listByProjet(@PathVariable UUID projetId) {
        return service.listByProjet(projetId);
    }

    @PostMapping
    public Invitation send(@RequestParam UUID projetId, @RequestParam String email) {
        return service.send(projetId, email);
    }

    @PatchMapping("/{id}/statut")
    public Invitation updateStatut(@PathVariable("id") UUID invitationId, @RequestParam String statut) {
        return service.updateStatut(invitationId, statut);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") UUID invitationId) {
        service.delete(invitationId);
    }
}
