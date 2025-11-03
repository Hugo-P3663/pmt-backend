package com.pmt.backend.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 40) String nomUtilisateur,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 100) String motDePasse
) { }
