package com.pmt.backend.api;

import com.pmt.backend.model.Invitation;
import com.pmt.backend.service.InvitationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/invitations")
@Tag(
        name = "Invitations",
        description = "Endpoints pour gérer les invitations aux projets."
)
public class InvitationController {

    private final InvitationService service;

    public InvitationController(InvitationService service) {
        this.service = service;
    }

    @Operation(
            summary = "Lister mes invitations",
            description = "Retourne toutes les invitations envoyées à l'adresse e‑mail de l'utilisateur identifié par X-User-Id.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur appelant.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des invitations récupérée avec succès.",
            content = @Content(schema = @Schema(implementation = Invitation.class))
    )
    @GetMapping("/moi")
    public List<Invitation> listMine(@RequestHeader("X-User-Id") UUID actorId) {
        return service.listMine(actorId);
    }

    @Operation(
            summary = "Lister les invitations d'un projet",
            description = "Retourne les invitations d'un projet, si l'utilisateur est participant.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur appelant.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "projetId",
                            description = "Identifiant du projet.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des invitations du projet.",
            content = @Content(schema = @Schema(implementation = Invitation.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : utilisateur non participant du projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Projet introuvable."
    )
    @GetMapping("/projets/{projetId}")
    public List<Invitation> listByProjet(@RequestHeader("X-User-Id") UUID actorId,
                                         @PathVariable UUID projetId) {
        return service.listByProjet(actorId, projetId);
    }

    @Operation(
            summary = "Envoyer une invitation à un projet",
            description = "Crée et envoie une invitation pour un projet à l'e‑mail fourni. "
                    + "Réservé aux administrateurs du projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui envoie l'invitation.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "projetId",
                            description = "Identifiant du projet pour lequel l'invitation est envoyée.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    ),
                    @Parameter(
                            name = "email",
                            description = "Adresse e‑mail du destinataire de l'invitation.",
                            required = true,
                            example = "invite@example.com"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Invitation envoyée ou enregistrée avec succès.",
            content = @Content(schema = @Schema(implementation = Invitation.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Requête invalide (e‑mail invalide ou invitation déjà en cours)."
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant sur le projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Projet introuvable."
    )
    @PostMapping("/projets/{projetId}")
    public ResponseEntity<Invitation> send(@RequestHeader("X-User-Id") UUID actorId,
                                           @PathVariable UUID projetId,
                                           @RequestParam @NotBlank @Email String email) {
        return ResponseEntity.ok(service.send(actorId, projetId, email));
    }

    @Operation(
            summary = "Mettre à jour le statut d'une invitation",
            description = "Permet d'accepter ou refuser une invitation, ou de mettre à jour son statut.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui met à jour le statut.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "invitationId",
                            description = "Identifiant de l'invitation à modifier.",
                            required = true,
                            example = "2c9d5b60-1234-4abc-9def-9876543210ff"
                    ),
                    @Parameter(
                            name = "statut",
                            description = "Nouveau statut de l'invitation.",
                            required = true,
                            example = "acceptee"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Statut d'invitation mis à jour.",
            content = @Content(schema = @Schema(implementation = Invitation.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Statut invalide ou invitation ne correspondant pas à l'utilisateur."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Invitation introuvable."
    )
    @PatchMapping("/{invitationId}/statut")
    public Invitation updateStatut(@RequestHeader("X-User-Id") UUID actorId,
                                   @PathVariable UUID invitationId,
                                   @RequestParam String statut) {
        return service.updateStatut(actorId, invitationId, statut);
    }

    @Operation(
            summary = "Supprimer une invitation",
            description = "Supprime une invitation existante. Réservé aux administrateurs du projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui supprime l'invitation.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "invitationId",
                            description = "Identifiant de l'invitation à supprimer.",
                            required = true,
                            example = "2c9d5b60-1234-4abc-9def-9876543210ff"
                    )
            }
    )
    @ApiResponse(
            responseCode = "204",
            description = "Invitation supprimée avec succès."
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant sur le projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Invitation introuvable."
    )
    @DeleteMapping("/{invitationId}")
    public ResponseEntity<Void> delete(@RequestHeader("X-User-Id") UUID actorId,
                                       @PathVariable UUID invitationId) {
        service.delete(actorId, invitationId);
        return ResponseEntity.noContent().build();
    }
}
