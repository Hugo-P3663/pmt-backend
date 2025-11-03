package com.pmt.backend.model.dto;

import java.util.UUID;

public record AuthResponse(
        UUID id,
        String nomUtilisateur,
        String email
) { }
