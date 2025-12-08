package com.pmt.backend.api;

import com.pmt.backend.model.Projet;
import com.pmt.backend.service.ProjetService;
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
@RequestMapping("/api/projets")
@Tag(
        name = "Projets",
        description = "Endpoints pour gérer les projets."
)
public class ProjetController {

    private final ProjetService service;

    public ProjetController(ProjetService service) {
        this.service = service;
    }

    @Operation(
            summary = "Lister tous les projets",
            description = "Retourne la liste de tous les projets disponibles (sans filtrage par utilisateur)."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des projets récupérée.",
            content = @Content(schema = @Schema(implementation = Projet.class))
    )
    @GetMapping
    public List<Projet> listAll() {
        return service.listAll();
    }

    @Operation(
            summary = "Lister mes projets",
            description = "Retourne les projets auxquels l'utilisateur identifié par X-User-Id participe.",
            parameters = @Parameter(
                    name = "X-User-Id",
                    description = "Identifiant de l'utilisateur appelant.",
                    required = true,
                    example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
            )
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des projets de l'utilisateur.",
            content = @Content(schema = @Schema(implementation = Projet.class))
    )
    @GetMapping("/mes")
    public List<Projet> listMine(@RequestHeader("X-User-Id") UUID actorId) {
        return service.listMine(actorId);
    }

    @Operation(
            summary = "Récupérer un projet",
            description = "Retourne les détails d'un projet à partir de son identifiant.",
            parameters = @Parameter(
                    name = "id",
                    description = "Identifiant du projet.",
                    required = true,
                    example = "1b2f3a45-6789-4abc-def0-1234567890ab"
            )
    )
    @ApiResponse(
            responseCode = "200",
            description = "Projet trouvé.",
            content = @Content(schema = @Schema(implementation = Projet.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Projet introuvable."
    )
    @GetMapping("/{id}")
    public Projet get(@PathVariable UUID id) {
        return service.get(id);
    }

    @Operation(
            summary = "Créer un projet",
            description = "Crée un nouveau projet et définit l'utilisateur (X-User-Id) comme administrateur.",
            parameters = @Parameter(
                    name = "X-User-Id",
                    description = "Identifiant de l'utilisateur qui crée le projet (futur administrateur).",
                    required = true,
                    example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
            )
    )
    @ApiResponse(
            responseCode = "201",
            description = "Projet créé avec succès.",
            content = @Content(schema = @Schema(implementation = Projet.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Un projet du même nom existe déjà pour cet administrateur."
    )
    @PostMapping
    public ResponseEntity<Projet> create(@RequestHeader("X-User-Id") UUID actorId,
                                         @Valid @RequestBody Projet p) {
        Projet created = service.create(actorId, p);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "Mettre à jour un projet",
            description = "Met à jour le nom, la description, les dates ou l'administrateur d'un projet. "
                    + "Réservé aux administrateurs du projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur effectuant la mise à jour.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "id",
                            description = "Identifiant du projet à mettre à jour.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Projet mis à jour avec succès.",
            content = @Content(schema = @Schema(implementation = Projet.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : l'utilisateur n'est pas administrateur du projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Projet introuvable."
    )
    @ApiResponse(
            responseCode = "409",
            description = "Un projet du même nom existe déjà pour le nouvel administrateur."
    )
    @PutMapping("/{id}")
    public Projet update(@RequestHeader("X-User-Id") UUID actorId,
                         @PathVariable UUID id,
                         @Valid @RequestBody Projet p) {
        return service.update(actorId, id, p);
    }

    @Operation(
            summary = "Supprimer un projet",
            description = "Supprime définitivement un projet. Réservé aux administrateurs du projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur qui supprime le projet.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "id",
                            description = "Identifiant du projet à supprimer.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    )
            }
    )
    @ApiResponse(
            responseCode = "204",
            description = "Projet supprimé avec succès."
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : l'utilisateur n'est pas administrateur du projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Projet introuvable."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader("X-User-Id") UUID actorId,
                                       @PathVariable UUID id) {
        service.delete(actorId, id);
        return ResponseEntity.noContent().build();
    }
}
