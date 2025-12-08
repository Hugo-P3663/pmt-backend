package com.pmt.backend.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Réponse renvoyée après une authentification réussie (login ou register).
 */
@Schema(
        name = "AuthResponse",
        description = "Informations de base sur l'utilisateur pour une authentification."
)
public record AuthResponse(

        @Schema(
                description = "Identifiant unique de l'utilisateur.",
                example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
        )
        UUID id,

        @Schema(
                description = "Nom d'utilisateur.",
                example = "hugo"
        )
        String nomUtilisateur,

        @Schema(
                description = "Adresse e-mail de l'utilisateur.",
                example = "hugo.pradier@example.com"
        )
        String email
) { }
