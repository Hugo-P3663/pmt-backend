package com.pmt.backend.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Requête d'authentification contenant les identifiants de connexion.
 */
@Schema(
        name = "LoginRequest",
        description = "Données nécessaires pour authentifier un utilisateur (email et mot de passe)."
)
public record LoginRequest(

        @Schema(
                description = "Adresse e-mail de l'utilisateur.",
                example = "hugo.pradier@example.com"
        )
        @Email
        @NotBlank
        String email,

        @Schema(
                description = "Mot de passe de l'utilisateur.",
                example = "MotDePasse"
        )
        @NotBlank
        String motDePasse
) { }
