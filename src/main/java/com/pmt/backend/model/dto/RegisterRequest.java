package com.pmt.backend.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Requête d'inscription d'un nouvel utilisateur.
 */
@Schema(
        name = "RegisterRequest",
        description = "Données nécessaires pour créer un nouveau compte utilisateur."
)
public record RegisterRequest(

        @Schema(
                description = "Nom d'utilisateur choisi. Doit contenir entre 3 et 40 caractères.",
                example = "hugo"
        )
        @NotBlank
        @Size(min = 3, max = 40)
        String nomUtilisateur,

        @Schema(
                description = "Adresse e-mail de l'utilisateur.",
                example = "hugo.pradier@example.com"
        )
        @NotBlank
        @Email
        String email,

        @Schema(
                description = "Mot de passe de l'utilisateur. Doit contenir entre 6 et 100 caractères.",
                example = "MotDePasse"
        )
        @NotBlank
        @Size(min = 6, max = 100)
        String motDePasse
) { }
