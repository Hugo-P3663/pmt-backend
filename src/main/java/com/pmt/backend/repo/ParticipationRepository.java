package com.pmt.backend.repo;

import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.ParticipationId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

// Accès aux participations utilisateur - projet
public interface ParticipationRepository extends JpaRepository<Participation, ParticipationId> {

    // Toutes les participations pour un projet donné
    List<Participation> findByProjet(Projet projet);

    // Tous les projets auxquels un utilisateur participe
    List<Participation> findByUtilisateur(Utilisateur utilisateur);

    // Vérifie si un utilisateur participe déjà à un projet
    boolean existsByUtilisateurAndProjet(Utilisateur utilisateur, Projet projet);

    // Participations d’un utilisateur via son id
    List<Participation> findByUtilisateur_Id(UUID utilisateurId);

    // Participations liées à un projet via son id
    List<Participation> findByProjet_Id(UUID projetId);
}
