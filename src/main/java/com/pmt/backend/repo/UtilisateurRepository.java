package com.pmt.backend.repo;

import com.pmt.backend.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

// Accès aux utilisateurs
public interface UtilisateurRepository extends JpaRepository<Utilisateur, UUID> {

    // Recherche un utilisateur par email
    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    // Vérifie si un email est déjà utilisé
    boolean existsByEmailIgnoreCase(String email);

    // Vérifie si un nom d'utilisateur est déjà pris
    boolean existsByNomUtilisateurIgnoreCase(String nomUtilisateur);
}
