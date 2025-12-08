package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.ForbiddenException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Role;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.ParticipationId;
import com.pmt.backend.repo.ParticipationRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.ParticipationService;
import com.pmt.backend.service.PermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ParticipationServiceImpl implements ParticipationService {

    private final ParticipationRepository repo;
    private final ProjetRepository projetRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final PermissionService perm;

    public ParticipationServiceImpl(ParticipationRepository repo,
                                    ProjetRepository projetRepo,
                                    UtilisateurRepository utilisateurRepo,
                                    PermissionService perm) {
        this.repo = repo;
        this.projetRepo = projetRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.perm = perm;
    }

    @Override
    public List<Participation> listByProjet(UUID actorId, UUID projetId) {
        // Seuls les participants au projet peuvent voir ses membres
        perm.requireParticipant(projetId, actorId);
        return repo.findByProjet_Id(projetId);
    }

    @Override
    public List<Participation> listByUtilisateur(UUID actorId, UUID utilisateurId) {
        // Un utilisateur ne peut voir que ses propres participations
        if (!actorId.equals(utilisateurId)) {
            throw new ForbiddenException("Accès refusé");
        }
        utilisateurRepo.findById(utilisateurId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));
        return repo.findByUtilisateur_Id(utilisateurId);
    }

    @Override
    @Transactional
    public Participation add(UUID actorId, UUID projetId, UUID utilisateurId, String roleValue) {
        // Seul un administrateur du projet peut ajouter des participants
        perm.requireRole(projetId, actorId, Role.administrateur);

        Projet p = projetRepo.findById(projetId)
                .orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        Utilisateur u = utilisateurRepo.findById(utilisateurId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));

        if (repo.existsByUtilisateurAndProjet(u, p)) {
            throw new ConflictException("Participation déjà existante");
        }

        Role role = toRole(roleValue);
        Participation part = new Participation();
        part.setId(new ParticipationId(utilisateurId, projetId));
        part.setUtilisateur(u);
        part.setProjet(p);
        part.setRole(role);
        part.setRejointLe(OffsetDateTime.now());
        return repo.save(part);
    }

    @Override
    @Transactional
    public Participation changeRole(UUID actorId, UUID projetId, UUID utilisateurId, String roleValue) {
        // Seul un administrateur du projet peut changer les rôles
        perm.requireRole(projetId, actorId, Role.administrateur);

        ParticipationId id = new ParticipationId(utilisateurId, projetId);
        Participation cur = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Participation introuvable"));

        Role newRole = toRole(roleValue);

        // Empêche de retirer le dernier administrateur du projet
        if (cur.getRole() == Role.administrateur && newRole != Role.administrateur) {
            long admins = repo.findByProjet_Id(projetId).stream()
                    .filter(p -> p.getRole() == Role.administrateur)
                    .count();
            if (admins <= 1) {
                throw new IllegalStateException("Impossible de rétrograder le dernier administrateur du projet");
            }
        }

        cur.setRole(newRole);
        return repo.save(cur);
    }

    @Override
    @Transactional
    public void remove(UUID actorId, UUID projetId, UUID utilisateurId) {
        // Seul un administrateur du projet peut retirer un participant
        perm.requireRole(projetId, actorId, Role.administrateur);

        ParticipationId id = new ParticipationId(utilisateurId, projetId);
        Participation cur = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Participation introuvable"));

        // Empêche de supprimer le dernier administrateur du projet
        if (cur.getRole() == Role.administrateur) {
            long admins = repo.findByProjet_Id(projetId).stream()
                    .filter(p -> p.getRole() == Role.administrateur)
                    .count();
            if (admins <= 1) {
                throw new IllegalStateException("Impossible de supprimer le dernier administrateur du projet");
            }
        }

        repo.delete(cur);
    }

    // Conversion d’une chaîne de caractères en énumération Role
    private Role toRole(String roleValue) {
        return switch (roleValue) {
            case "administrateur" -> Role.administrateur;
            case "membre" -> Role.membre;
            case "observateur" -> Role.observateur;
            default -> throw new IllegalArgumentException("Rôle invalide: " + roleValue);
        };
    }
}
