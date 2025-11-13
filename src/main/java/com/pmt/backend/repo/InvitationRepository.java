package com.pmt.backend.repo;

import com.pmt.backend.model.Invitation;
import com.pmt.backend.model.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {
    List<Invitation> findByProjet(Projet projet);
    List<Invitation> findByEmail(String email);
    Optional<Invitation> findFirstByProjetAndEmailAndStatutIn(Projet projet, String email, List<String> statuts);
}
