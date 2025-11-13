package com.pmt.backend.repo;

import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjetRepository extends JpaRepository<Projet, UUID> {
    List<Projet> findByAdmin(Utilisateur admin);
    Optional<Projet> findByAdminAndNom(Utilisateur admin, String nom);
    boolean existsByAdminAndNom(Utilisateur admin, String nom);
    @Query("""
           select distinct p
           from Projet p
           join Participation part on part.projet = p
           where part.utilisateur.id = :utilisateurId
           """)
    List<Projet> findAllByParticipant(UUID utilisateurId);
}
