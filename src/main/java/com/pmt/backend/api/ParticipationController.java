package com.pmt.backend.api;

import com.pmt.backend.model.Participation;
import com.pmt.backend.service.ParticipationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/participations")
@Tag(
        name = "Participations",
        description = "Gestion des membres des projets."
)
public class ParticipationController {

    private final ParticipationService service;

    public ParticipationController(ParticipationService service) {
        this.service = service;
    }

    @Operation(
            summary = "Lister les participations d'un projet",
            description = "Retourne la liste des utilisateurs participant à un projet, avec leur rôle.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur appelant.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "projetId",
                            description = "Identifiant du projet dont on souhaite lister les participations.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des participations du projet.",
            content = @Content(schema = @Schema(implementation = Participation.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : l'utilisateur n'est pas participant du projet."
    )
    @GetMapping("/projets/{projetId}")
    public List<Participation> listByProjet(@RequestHeader("X-User-Id") UUID actorId,
                                            @PathVariable UUID projetId) {
        return service.listByProjet(actorId, projetId);
    }

    @Operation(
            summary = "Lister les projets d'un utilisateur",
            description = "Retourne les participations de l'utilisateur aux différents projets.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur appelant.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "utilisateurId",
                            description = "Identifiant de l'utilisateur dont on souhaite lister les participations.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des participations de l'utilisateur.",
            content = @Content(schema = @Schema(implementation = Participation.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : un utilisateur ne peut voir que ses propres participations."
    )
    @GetMapping("/utilisateurs/{utilisateurId}")
    public List<Participation> listByUtilisateur(@RequestHeader("X-User-Id") UUID actorId,
                                                 @PathVariable UUID utilisateurId) {
        return service.listByUtilisateur(actorId, utilisateurId);
    }

    @Operation(
            summary = "Ajouter un utilisateur à un projet",
            description = "Ajoute un utilisateur à un projet avec un rôle donné. "
                    + "Réservé aux administrateurs du projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui effectue l'ajout.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "projetId",
                            description = "Identifiant du projet dans lequel ajouter l'utilisateur.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    ),
                    @Parameter(
                            name = "utilisateurId",
                            description = "Identifiant de l'utilisateur à ajouter au projet.",
                            required = true,
                            example = "2c9d5b60-1234-4abc-9def-9876543210ff"
                    ),
                    @Parameter(
                            name = "role",
                            description = "Rôle à attribuer à l'utilisateur (administrateur, membre, observateur).",
                            required = true,
                            example = "membre"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Participation créée avec succès.",
            content = @Content(schema = @Schema(implementation = Participation.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant sur le projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Projet ou utilisateur introuvable."
    )
    @ApiResponse(
            responseCode = "409",
            description = "Participation déjà existante."
    )
    @PostMapping("/projets/{projetId}/utilisateurs/{utilisateurId}")
    public ResponseEntity<Participation> add(@RequestHeader("X-User-Id") UUID actorId,
                                             @PathVariable UUID projetId,
                                             @PathVariable UUID utilisateurId,
                                             @RequestParam("role") String role) {
        return ResponseEntity.ok(service.add(actorId, projetId, utilisateurId, role));
    }

    @Operation(
            summary = "Changer le rôle d'un utilisateur sur un projet",
            description = "Modifie le rôle d'un utilisateur existant sur un projet. "
                    + "Ne permet pas de rétrograder le dernier administrateur du projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur effectuant le changement (doit être administrateur).",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "projetId",
                            description = "Identifiant du projet concerné.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    ),
                    @Parameter(
                            name = "utilisateurId",
                            description = "Identifiant de l'utilisateur dont on change le rôle.",
                            required = true,
                            example = "2c9d5b60-1234-4abc-9def-9876543210ff"
                    ),
                    @Parameter(
                            name = "role",
                            description = "Nouveau rôle (administrateur, membre, observateur).",
                            required = true,
                            example = "administrateur"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Rôle mis à jour avec succès.",
            content = @Content(schema = @Schema(implementation = Participation.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Requête invalide (rôle inconnu)."
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant ou tentative de rétrograder le dernier administrateur."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Participation introuvable."
    )
    @PatchMapping("/projets/{projetId}/utilisateurs/{utilisateurId}/role")
    public Participation changeRole(@RequestHeader("X-User-Id") UUID actorId,
                                    @PathVariable UUID projetId,
                                    @PathVariable UUID utilisateurId,
                                    @RequestParam("role") String role) {
        return service.changeRole(actorId, projetId, utilisateurId, role);
    }

    @Operation(
            summary = "Retirer un utilisateur d'un projet",
            description = "Supprime la participation d'un utilisateur à un projet. "
                    + "Ne permet pas de supprimer le dernier administrateur du projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui retire le membre (doit être administrateur).",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "projetId",
                            description = "Identifiant du projet.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    ),
                    @Parameter(
                            name = "utilisateurId",
                            description = "Identifiant de l'utilisateur à retirer du projet.",
                            required = true,
                            example = "2c9d5b60-1234-4abc-9def-9876543210ff"
                    )
            }
    )
    @ApiResponse(
            responseCode = "204",
            description = "Participation supprimée avec succès."
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant ou tentative de supprimer le dernier administrateur."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Participation introuvable."
    )
    @DeleteMapping("/projets/{projetId}/utilisateurs/{utilisateurId}")
    public ResponseEntity<Void> remove(@RequestHeader("X-User-Id") UUID actorId,
                                       @PathVariable UUID projetId,
                                       @PathVariable UUID utilisateurId) {
        service.remove(actorId, projetId, utilisateurId);
        return ResponseEntity.noContent().build();
    }
}
