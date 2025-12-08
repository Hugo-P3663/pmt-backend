package com.pmt.backend.api;

import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.service.HistoriqueDeTacheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/historiques")
@Tag(
        name = "Historiques de tâches",
        description = "Consultation de l'historique des modifications effectuées sur les tâches."
)
public class HistoriqueDeTacheController {

    private final HistoriqueDeTacheService service;

    public HistoriqueDeTacheController(HistoriqueDeTacheService service) {
        this.service = service;
    }

    @Operation(
            summary = "Lister l'historique d'une tâche",
            description = "Retourne la liste des entrées d'historique pour une tâche donnée, "
                    + "triées du plus récent au plus ancien, si l'utilisateur est participant du projet.",
            parameters = {
                    @Parameter(
                            name = "X-User-Id",
                            description = "Identifiant de l'utilisateur appelant, utilisé pour vérifier les permissions.",
                            required = true,
                            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
                    ),
                    @Parameter(
                            name = "tacheId",
                            description = "Identifiant de la tâche dont on souhaite consulter l'historique.",
                            required = true,
                            example = "1b2f3a45-6789-4abc-def0-1234567890ab"
                    )
            }
    )
    @ApiResponse(
            responseCode = "200",
            description = "Historique récupéré avec succès.",
            content = @Content(schema = @Schema(implementation = HistoriqueDeTache.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Accès refusé : l'utilisateur n'est pas participant du projet."
    )
    @ApiResponse(
            responseCode = "404",
            description = "Tâche introuvable."
    )
    @GetMapping("/taches/{tacheId}")
    public List<HistoriqueDeTache> listByTache(
            @RequestHeader("X-User-Id") UUID actorId,
            @PathVariable UUID tacheId
    ) {
        return service.listByTache(actorId, tacheId);
    }
}
