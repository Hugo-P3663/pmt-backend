package com.pmt.backend.repo;

import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.ParticipationId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ParticipationRepository extends JpaRepository<Participation, ParticipationId> {
    List<Participation> findByProjet(Projet projet);
    List<Participation> findByUtilisateur(Utilisateur utilisateur);
    boolean existsByUtilisateurAndProjet(Utilisateur utilisateur, Projet projet);
    List<Participation> findByUtilisateur_Id(UUID utilisateurId);
    List<Participation> findByProjet_Id(UUID projetId);
}
