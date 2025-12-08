package com.pmt.backend.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Statut d'une tâche dans le flux de travail.
 */
@Schema(
        name = "StatutTache",
        description = "Statut d'avancement d'une tâche dans le projet."
)
public enum StatutTache {

    @Schema(description = "La tâche est planifiée mais pas encore commencée.")
    a_faire,

    @Schema(description = "La tâche est actuellement en cours de réalisation.")
    en_cours,

    @Schema(description = "La tâche est terminée.")
    termine
}
