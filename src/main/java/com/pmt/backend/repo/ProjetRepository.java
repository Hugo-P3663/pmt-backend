package com.pmt.backend.repo;

import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Accès aux projets
public interface ProjetRepository extends JpaRepository<Projet, UUID> {

    // Projets dont l'utilisateur est administrateur
    List<Projet> findByAdmin(Utilisateur admin);

    // Projet d'un admin avec un nom donné
    Optional<Projet> findByAdminAndNom(Utilisateur admin, String nom);

    // Indique si un projet avec ce nom existe déjà pour cet admin
    boolean existsByAdminAndNom(Utilisateur admin, String nom);

    // Tous les projets où l'utilisateur est participant
    @Query("""
           select distinct p
           from Projet p
           join Participation part on part.projet = p
           where part.utilisateur.id = :utilisateurId
           """)
    List<Projet> findAllByParticipant(UUID utilisateurId);
}
