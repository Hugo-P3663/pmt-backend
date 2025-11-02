package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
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

    public ParticipationServiceImpl(ParticipationRepository repo,
                                    ProjetRepository projetRepo,
                                    UtilisateurRepository utilisateurRepo) {
        this.repo = repo;
        this.projetRepo = projetRepo;
        this.utilisateurRepo = utilisateurRepo;
    }

    @Override
    public List<Participation> listByProjet(UUID projetId) {
        Projet p = projetRepo.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        return repo.findByProjet(p);
    }

    @Override
    public List<Participation> listByUtilisateur(UUID utilisateurId) {
        Utilisateur u = utilisateurRepo.findById(utilisateurId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));
        return repo.findByUtilisateur(u);
    }

    @Override
    @Transactional
    public Participation add(UUID projetId, UUID utilisateurId, String roleValue) {
        Projet p = projetRepo.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        Utilisateur u = utilisateurRepo.findById(utilisateurId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));
        if (repo.existsByUtilisateurAndProjet(u, p)) {
            throw new ConflictException("Participation déjà existante");
        }
        Role role = switch (roleValue) {
            case "administrateur" -> Role.administrateur;
            case "membre" -> Role.membre;
            case "observateur" -> Role.observateur;
            default -> throw new IllegalArgumentException("Rôle invalide: " + roleValue);
        };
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
    public void remove(UUID projetId, UUID utilisateurId) {
        ParticipationId id = new ParticipationId(utilisateurId, projetId);
        Participation cur = repo.findById(id).orElseThrow(() -> new NotFoundException("Participation introuvable"));
        repo.delete(cur);
    }
}
