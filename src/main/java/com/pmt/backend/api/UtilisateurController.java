package com.pmt.backend.api;

import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.service.UtilisateurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/utilisateurs")
@Tag(
        name = "Utilisateurs",
        description = "Endpoints pour administrer les comptes utilisateurs."
)
public class UtilisateurController {

    private final UtilisateurService service;

    public UtilisateurController(UtilisateurService service) {
        this.service = service;
    }

    @Operation(
            summary = "Lister tous les utilisateurs",
            description = "Retourne la liste complète des utilisateurs enregistrés dans la plateforme."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des utilisateurs.",
            content = @Content(schema = @Schema(implementation = Utilisateur.class))
    )
    @GetMapping
    public List<Utilisateur> listAll() {
        return service.listAll();
    }

    @Operation(
            summary = "Récupérer un utilisateur par son identifiant",
            description = "Retourne les informations d'un utilisateur à partir de son identifiant technique.",
            parameters = @Parameter(
                    name = "id",
                    description = "Identifiant de l'utilisateur.",
                    required = true,
                    example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
            )
    )
    @ApiResponse(
            responseCode = "200",
            description = "Utilisateur trouvé.",
            content = @Content(schema = @Schema(implementation = Utilisateur.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Utilisateur introuvable."
    )
    @GetMapping("/{id}")
    public Utilisateur get(@PathVariable UUID id) {
        return service.get(id);
    }

    @Operation(
            summary = "Créer un nouvel utilisateur",
            description = "Crée un nouvel utilisateur à partir des données fournies dans le corps de la requête."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Utilisateur créé avec succès.",
            content = @Content(schema = @Schema(implementation = Utilisateur.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Un utilisateur avec le même e‑mail existe déjà."
    )
    @PostMapping
    public ResponseEntity<Utilisateur> create(@Valid @RequestBody Utilisateur u) {
        return ResponseEntity.ok(service.create(u));
    }

    @Operation(
            summary = "Mettre à jour un utilisateur",
            description = "Met à jour les informations d'un utilisateur existant.",
            parameters = @Parameter(
                    name = "id",
                    description = "Identifiant de l'utilisateur à mettre à jour.",
                    required = true,
                    example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
            )
    )
    @ApiResponse(
            responseCode = "200",
            description = "Utilisateur mis à jour avec succès.",
            content = @Content(schema = @Schema(implementation = Utilisateur.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Utilisateur introuvable."
    )
    @PutMapping("/{id}")
    public Utilisateur update(@PathVariable UUID id, @Valid @RequestBody Utilisateur u) {
        return service.update(id, u);
    }

    @Operation(
            summary = "Supprimer un utilisateur",
            description = "Supprime définitivement un utilisateur par son identifiant.",
            parameters = @Parameter(
                    name = "id",
                    description = "Identifiant de l'utilisateur à supprimer.",
                    required = true,
                    example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
            )
    )
    @ApiResponse(
            responseCode = "204",
            description = "Utilisateur supprimé avec succès."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Utilisateur introuvable."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
