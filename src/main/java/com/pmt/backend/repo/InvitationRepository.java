package com.pmt.backend.repo;

import com.pmt.backend.model.Invitation;
import com.pmt.backend.model.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Accès aux invitations
public interface InvitationRepository extends JpaRepository<Invitation, UUID> {

    // Toutes les invitations liées à un projet donné
    List<Invitation> findByProjet(Projet projet);

    // Toutes les invitations envoyées à une adresse email donnée
    List<Invitation> findByEmail(String email);

    // Première invitation correspondant au projet, à l’email et à un statut parmi la liste donnée
    Optional<Invitation> findFirstByProjetAndEmailAndStatutIn(Projet projet, String email, List<String> statuts);
}
