package com.pmt.backend.service;

import com.pmt.backend.model.dto.AuthResponse;
import com.pmt.backend.model.dto.LoginRequest;
import com.pmt.backend.model.dto.RegisterRequest;

// Service d'authentification : déclare les opérations disponibles pour le login et l'inscription
public interface AuthService {

    // Authentifie un utilisateur à partir de ses identifiants et renvoie les informations d'authentification
    AuthResponse login(LoginRequest request);

    // Enregistre un nouvel utilisateur puis renvoie les informations d'authentification associées
    AuthResponse register(RegisterRequest request);
}
