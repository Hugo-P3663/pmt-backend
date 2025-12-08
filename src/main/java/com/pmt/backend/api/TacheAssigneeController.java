package com.pmt.backend.api;

import com.pmt.backend.model.TacheAssignee;
import com.pmt.backend.service.TacheAssigneeService;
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
@RequestMapping("/api/taches/{tacheId}/assignees")
@Tag(
        name = "Assignations de tâches",
        description = "Gestion des utilisateurs assignés aux tâches (liste, assignation, désassignation)."
)
public class TacheAssigneeController {

    private final TacheAssigneeService service;

    public TacheAssigneeController(TacheAssigneeService service) {
        this.service = service;
    }

    @Operation(
            summary = "Lister les utilisateurs assignés à une tâche",
            description = "Retourne la liste des assignations pour une tâche donnée, si l'utilisateur est participant du projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur appelant.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "tacheId",
                            description = "Identifiant de la tâche.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des utilisateurs assignés à la tâche.",
            content = @Content(schema = @Schema(implementation = TacheAssignee.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : l'utilisateur n'est pas participant du projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Tâche introuvable."
    )
    @GetMapping
    public List<TacheAssignee> listByTache(@RequestHeader("X-User-Id") UUID actorId,
                                           @PathVariable UUID tacheId) {
        return service.listByTache(actorId, tacheId);
    }

    @Operation(
            summary = "Assigner un utilisateur à une tâche",
            description = "Assigne un utilisateur membre du projet à la tâche, si l'appelant a le rôle requis.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui effectue l'assignation.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "tacheId",
                            description = "Identifiant de la tâche à laquelle assigner l'utilisateur.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    ),
                    @Parameter(
                            name = "utilisateurId",
                            description = "Identifiant de l'utilisateur à assigner.",
                            required = true,
                            example = "2c9d5b60-1234-4abc-9def-9876543210ff"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Assignation créée avec succès.",
            content = @Content(schema = @Schema(implementation = TacheAssignee.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant ou utilisateur non membre du projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Tâche ou utilisateur introuvable."
    )
    @ApiResponse(
            responseCode = "409",
            description = "L'utilisateur est déjà assigné à la tâche."
    )
    @PostMapping("/{utilisateurId}")
    public ResponseEntity<TacheAssignee> assign(@RequestHeader("X-User-Id") UUID actorId,
                                                @PathVariable UUID tacheId,
                                                @PathVariable UUID utilisateurId) {
        return ResponseEntity.ok(service.assign(actorId, tacheId, utilisateurId));
    }

    @Operation(
            summary = "Désassigner un utilisateur d'une tâche",
            description = "Retire l'assignation d'un utilisateur pour une tâche donnée.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui effectue la désassignation.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "tacheId",
                            description = "Identifiant de la tâche.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    ),
                    @Parameter(
                            name = "utilisateurId",
                            description = "Identifiant de l'utilisateur à désassigner.",
                            required = true,
                            example = "2c9d5b60-1234-4abc-9def-9876543210ff"
                    )
            }
    )
    @ApiResponse(
            responseCode = "204",
            description = "Assignation supprimée avec succès."
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Assignation ou tâche introuvable."
    )
    @DeleteMapping("/{utilisateurId}")
    public ResponseEntity<Void> unassign(@RequestHeader("X-User-Id") UUID actorId,
                                         @PathVariable UUID tacheId,
                                         @PathVariable UUID utilisateurId) {
        service.unassign(actorId, tacheId, utilisateurId);
        return ResponseEntity.noContent().build();
    }
}
