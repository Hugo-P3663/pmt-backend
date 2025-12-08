package com.pmt.backend.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Rôle d'un utilisateur dans un projet.
 */
@Schema(
        name = "Role",
        description = "Rôle d'un utilisateur au sein d'un projet qui détermine ses permissions."
)
public enum Role {

    @Schema(description = "Administrateur du projet : peut gérer le projet, les membres et les tâches.")
    administrateur,

    @Schema(description = "Membre actif : peut créer et modifier des tâches du projet.")
    membre,

    @Schema(description = "Observateur : accès en lecture seule au contenu du projet.")
    observateur
}
