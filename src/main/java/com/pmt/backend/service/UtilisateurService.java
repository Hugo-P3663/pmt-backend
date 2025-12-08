package com.pmt.backend.service;

import com.pmt.backend.model.Utilisateur;

import java.util.List;
import java.util.UUID;

// Service métier pour la gestion des utilisateurs de l'application
public interface UtilisateurService {

    // Liste tous les utilisateurs
    List<Utilisateur> listAll();

    // Récupère un utilisateur par son identifiant technique
    Utilisateur get(UUID id);

    // Récupère un utilisateur à partir de son adresse email
    Utilisateur getByEmail(String email);

    // Crée un nouvel utilisateur
    Utilisateur create(Utilisateur u);

    // Met à jour un utilisateur existant
    Utilisateur update(UUID id, Utilisateur u);

    // Supprime un utilisateur
    void delete(UUID id);
}
