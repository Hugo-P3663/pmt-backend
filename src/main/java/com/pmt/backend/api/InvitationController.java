    package com.pmt.backend.api;

    import com.pmt.backend.model.Invitation;
    import com.pmt.backend.service.InvitationService;
    import jakarta.validation.constraints.Email;
    import jakarta.validation.constraints.NotBlank;
    import org.springframework.http.ResponseEntity;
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

        @GetMapping("/moi")
        public List<Invitation> listMine(@RequestHeader("X-User-Id") UUID actorId) {
            return service.listMine(actorId);
        }


        @GetMapping("/projets/{projetId}")
        public List<Invitation> listByProjet(@RequestHeader("X-User-Id") UUID actorId,
                                             @PathVariable UUID projetId) {
            return service.listByProjet(actorId, projetId);
        }

        @PostMapping("/projets/{projetId}")
        public ResponseEntity<Invitation> send(@RequestHeader("X-User-Id") UUID actorId,
                                               @PathVariable UUID projetId,
                                               @RequestParam @NotBlank @Email String email) {
            return ResponseEntity.ok(service.send(actorId, projetId, email));
        }

        @PatchMapping("/{invitationId}/statut")
        public Invitation updateStatut(@RequestHeader("X-User-Id") UUID actorId,
                                       @PathVariable UUID invitationId,
                                       @RequestParam String statut) {
            return service.updateStatut(actorId, invitationId, statut);
        }

        @DeleteMapping("/{invitationId}")
        public ResponseEntity<Void> delete(@RequestHeader("X-User-Id") UUID actorId,
                                           @PathVariable UUID invitationId) {
            service.delete(actorId, invitationId);
            return ResponseEntity.noContent().build();
        }
    }
