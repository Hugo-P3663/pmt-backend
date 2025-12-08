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
import com.pmt.backend.service.PermissionService;
import com.pmt.backend.service.ProjetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ProjetServiceImpl implements ProjetService {
    private final ProjetRepository repo;
    private final ParticipationRepository participationRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final PermissionService perm;

    public ProjetServiceImpl(ProjetRepository repo,
                             ParticipationRepository participationRepo,
                             UtilisateurRepository utilisateurRepo,
                             PermissionService perm) {
        this.repo = repo;
        this.participationRepo = participationRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.perm = perm;
    }

    @Override
    public List<Projet> listAll() {
        return repo.findAll();
    }

    @Override
    public List<Projet> listMine(UUID actorId) {
        return repo.findAllByParticipant(actorId);
    }

    @Override
    public Projet get(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Projet introuvable: " + id));
    }

    @Override
    @Transactional
    public Projet create(UUID actorId, Projet p) {
        Utilisateur actor = utilisateurRepo.findById(actorId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + actorId));
        p.setAdmin(actor);

        // Empêche l'admin de créer deux projets avec le même nom
        if (repo.existsByAdminAndNom(actor, p.getNom())) {
            throw new ConflictException("Nom de projet déjà utilisé par cet administrateur: " + p.getNom());
        }

        Projet saved = repo.save(p);

        // Ajoute automatiquement l'admin comme participant administrateur du projet
        Participation part = new Participation();
        part.setId(new ParticipationId(actor.getId(), saved.getId()));
        part.setUtilisateur(actor);
        part.setProjet(saved);
        part.setRole(Role.administrateur);
        part.setRejointLe(OffsetDateTime.now());
        participationRepo.save(part);

        return saved;
    }

    @Override
    @Transactional
    public Projet update(UUID actorId, UUID id, Projet p) {
        Projet cur = get(id);
        // Seul un administrateur du projet peut le modifier
        perm.requireRole(cur.getId(), actorId, Role.administrateur);

        boolean adminChange = p.getAdmin() != null && !p.getAdmin().getId().equals(cur.getAdmin().getId());
        boolean nameChange = p.getNom() != null && !p.getNom().equals(cur.getNom());
        if (adminChange || nameChange) {
            // Vérifie qu'on ne crée pas un doublon
            Utilisateur admin = adminChange ? p.getAdmin() : cur.getAdmin();
            String nom = nameChange ? p.getNom() : cur.getNom();
            if (repo.existsByAdminAndNom(admin, nom)) {
                throw new ConflictException("Nom de projet déjà utilisé par cet administrateur: " + nom);
            }
        }
        if (p.getAdmin() != null) cur.setAdmin(p.getAdmin());
        if (p.getNom() != null) cur.setNom(p.getNom());
        cur.setDescription(p.getDescription());
        cur.setDebuteLe(p.getDebuteLe());
        return repo.save(cur);
    }

    @Override
    @Transactional
    public void delete(UUID actorId, UUID id) {
        Projet cur = get(id);
        // Suppression réservée à un administrateur du projet
        perm.requireRole(cur.getId(), actorId, Role.administrateur);
        repo.delete(cur);
    }
}
