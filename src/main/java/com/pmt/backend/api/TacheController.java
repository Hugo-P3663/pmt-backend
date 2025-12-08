package com.pmt.backend.api;

import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;
import com.pmt.backend.service.TacheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/taches")
@Tag(
        name = "Tâches",
        description = "Endpoints pour gérer les tâches des projets (listing, création, mise à jour, statut, échéance)."
)
public class TacheController {

    private final TacheService service;

    public TacheController(TacheService service) {
        this.service = service;
    }

    @Operation(
            summary = "Lister toutes les tâches",
            description = "Retourne toutes les tâches visibles pour l'utilisateur identifié par X-User-Id.",
            parameters = @Parameter(
                    name = "X-User-Id",
                    description = "Identifiant de l'utilisateur appelant.",
                    required = true,
                    example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
            )
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des tâches.",
            content = @Content(schema = @Schema(implementation = Tache.class))
    )
    @GetMapping
    public List<Tache> listAll(@RequestHeader("X-User-Id") UUID actorId) {
        return service.listAll(actorId);
    }

    @Operation(
            summary = "Lister les tâches d'un projet",
            description = "Retourne les tâches d'un projet donné, si l'utilisateur en est participant.",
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
            description = "Liste des tâches du projet.",
            content = @Content(schema = @Schema(implementation = Tache.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : l'utilisateur n'est pas participant du projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Projet introuvable."
    )
    @GetMapping("/projets/{projetId}")
    public List<Tache> listByProjet(@RequestHeader("X-User-Id") UUID actorId,
                                    @PathVariable UUID projetId) {
        return service.listByProjet(actorId, projetId);
    }

    @Operation(
            summary = "Lister les tâches d'un projet par statut",
            description = "Retourne les tâches d'un projet filtrées par statut (a_faire, en_cours, termine).",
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
                    ),
                    @Parameter(
                            name = "statut",
                            description = "Statut des tâches à filtrer.",
                            required = true,
                            example = "en_cours"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des tâches filtrées par statut.",
            content = @Content(schema = @Schema(implementation = Tache.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : l'utilisateur n'est pas participant du projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Projet introuvable."
    )
    @GetMapping("/projets/{projetId}/statuts/{statut}")
    public List<Tache> listByProjetAndStatut(@RequestHeader("X-User-Id") UUID actorId,
                                             @PathVariable UUID projetId,
                                             @PathVariable StatutTache statut) {
        return service.listByProjetAndStatut(actorId, projetId, statut);
    }

    @Operation(
            summary = "Récupérer une tâche",
            description = "Retourne les détails d'une tâche si l'utilisateur participe au projet associé.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur appelant.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "id",
                            description = "Identifiant de la tâche.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Tâche trouvée.",
            content = @Content(schema = @Schema(implementation = Tache.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : l'utilisateur n'est pas participant du projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Tâche introuvable."
    )
    @GetMapping("/{id}")
    public Tache get(@RequestHeader("X-User-Id") UUID actorId,
                     @PathVariable UUID id) {
        return service.get(actorId, id);
    }

    @Operation(
            summary = "Créer une tâche",
            description = "Crée une nouvelle tâche rattachée à un projet, si l'utilisateur a le rôle requis.",
            parameters = @Parameter(
                    name = "X-User-Id",
                    description = "Identifiant de l'utilisateur qui crée la tâche.",
                    required = true,
                    example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
            )
    )
    @ApiResponse(
            responseCode = "201",
            description = "Tâche créée avec succès.",
            content = @Content(schema = @Schema(implementation = Tache.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Requête invalide (projet manquant ou données incorrectes)."
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant pour créer une tâche."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Projet introuvable."
    )
    @PostMapping
    public ResponseEntity<Tache> create(@RequestHeader("X-User-Id") UUID actorId,
                                        @Valid @RequestBody Tache t) {
        Tache created = service.create(actorId, t);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Mettre à jour une tâche",
            description = "Met à jour les informations d'une tâche existante (titre, description, priorité, échéance).",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui met à jour la tâche.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "id",
                            description = "Identifiant de la tâche à mettre à jour.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Tâche mise à jour avec succès.",
            content = @Content(schema = @Schema(implementation = Tache.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Tâche introuvable."
    )
    @PutMapping("/{id}")
    public Tache update(@RequestHeader("X-User-Id") UUID actorId,
                        @PathVariable UUID id,
                        @Valid @RequestBody Tache t) {
        return service.update(actorId, id, t);
    }

    @Operation(
            summary = "Supprimer une tâche",
            description = "Supprime définitivement une tâche, si l'utilisateur a le rôle requis sur le projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui supprime la tâche.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "id",
                            description = "Identifiant de la tâche à supprimer.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    )
            }
    )
    @ApiResponse(
            responseCode = "204",
            description = "Tâche supprimée avec succès."
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Tâche introuvable."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader("X-User-Id") UUID actorId,
                                       @PathVariable UUID id) {
        service.delete(actorId, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Changer le statut d’une tâche",
            description = "Modifie le statut d'une tâche (a_faire, en_cours, termine). "
                    + "Si la tâche passe à 'termine' sans date de fin, celle-ci est positionnée automatiquement.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui change le statut.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "id",
                            description = "Identifiant de la tâche.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    ),
                    @Parameter(
                            name = "statut",
                            description = "Nouveau statut de la tâche.",
                            required = true,
                            example = "termine"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Statut de la tâche mis à jour.",
            content = @Content(schema = @Schema(implementation = Tache.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Tâche introuvable."
    )
    @PatchMapping("/{id}/statut")
    public Tache changeStatut(@RequestHeader("X-User-Id") UUID actorId,
                              @PathVariable UUID id,
                              @RequestParam StatutTache statut) {
        return service.changeStatut(actorId, id, statut);
    }

    @Operation(
            summary = "Définir ou effacer la date de fin d’une tâche",
            description = "Positionne ou efface la date de fin d'une tâche à partir d'une date ISO 8601 (chaîne vide ou null pour effacer).",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui modifie la date de fin.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "id",
                            description = "Identifiant de la tâche.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    ),
                    @Parameter(
                            name = "dateFinIso8601",
                            description = "Nouvelle date de fin au format ISO 8601 (ou vide/null pour la supprimer).",
                            required = false,
                            example = "2025-02-10T17:00:00Z"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Date de fin mise à jour.",
            content = @Content(schema = @Schema(implementation = Tache.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Format de date invalide."
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : rôle insuffisant."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Tâche introuvable."
    )
    @PatchMapping("/{id}/date-fin")
    public Tache setDateFin(@RequestHeader("X-User-Id") UUID actorId,
                            @PathVariable UUID id,
                            @RequestParam(required = false) String dateFinIso8601) {
        return service.setDateFin(actorId, id, dateFinIso8601);
    }
}
