package com.pmt.backend.service.impl;

import com.pmt.backend.event.TacheAssigneeCreatedEvent;
import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.ForbiddenException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.*;
import com.pmt.backend.model.id.TacheAssigneeId;
import com.pmt.backend.repo.*;
import com.pmt.backend.service.PermissionService;
import com.pmt.backend.service.TacheAssigneeService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TacheAssigneeServiceImpl implements TacheAssigneeService {

    private final TacheAssigneeRepository repo;
    private final TacheRepository tacheRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final HistoriqueDeTacheRepository histRepo;
    private final ApplicationEventPublisher publisher;
    private final ParticipationRepository participationRepo;
    private final PermissionService perm;

    public TacheAssigneeServiceImpl(TacheAssigneeRepository repo,
                                    TacheRepository tacheRepo,
                                    UtilisateurRepository utilisateurRepo,
                                    HistoriqueDeTacheRepository histRepo,
                                    ApplicationEventPublisher publisher,
                                    ParticipationRepository participationRepo,
                                    PermissionService perm) {
        this.repo = repo;
        this.tacheRepo = tacheRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.histRepo = histRepo;
        this.publisher = publisher;
        this.participationRepo = participationRepo;
        this.perm = perm;
    }

    @Override
    public List<TacheAssignee> listByTache(UUID actorId, UUID tacheId) {
        Tache t = tacheRepo.findById(tacheId)
                .orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));
        perm.requireParticipant(t.getProjet().getId(), actorId);
        return repo.findByTache(t);
    }

    @Override
    public List<TacheAssignee> listByUtilisateur(UUID actorId, UUID utilisateurId) {
        Utilisateur u = utilisateurRepo.findById(utilisateurId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));
        return repo.findByUtilisateur(u);
    }

    @Override
    @Transactional
    public TacheAssignee assign(UUID actorId, UUID tacheId, UUID utilisateurId) {
        Tache t = tacheRepo.findById(tacheId)
                .orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));
        UUID projetId = t.getProjet().getId();

        perm.requireRole(projetId, actorId, Role.administrateur, Role.membre);

        Utilisateur u = utilisateurRepo.findById(utilisateurId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));

        if (!participationRepo.existsByUtilisateurAndProjet(u, t.getProjet())) {
            throw new ForbiddenException("Assignation interdite: utilisateur non membre du projet");
        }

        if (repo.existsByTacheAndUtilisateur(t, u)) {
            throw new ConflictException("Déjà assigné");
        }

        TacheAssignee ta = new TacheAssignee();
        ta.setId(new TacheAssigneeId(tacheId, utilisateurId));
        ta.setTache(t);
        ta.setUtilisateur(u);
        ta.setAssigneLe(OffsetDateTime.now());
        TacheAssignee saved = repo.save(ta);

        HistoriqueDeTache h = new HistoriqueDeTache();
        h.setTache(t);
        utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
        h.setTypeChangement("assignation");
        h.setAncienneValeur(null);
        h.setNouvelleValeur(u.getId().toString());
        h.setCreeLe(OffsetDateTime.now());
        histRepo.save(h);

        String actorEmail = utilisateurRepo.findById(actorId).map(Utilisateur::getEmail).orElse(null);
        String echeance = t.getEcheanceLe() != null ? t.getEcheanceLe().toString() : null;
        String statut = t.getStatut() != null ? t.getStatut().name() : null;
        String assigneeUsername = u.getNomUtilisateur();

        publisher.publishEvent(new TacheAssigneeCreatedEvent(
                projetId,
                t.getId(),
                t.getTitre(),
                t.getProjet().getNom(),
                u.getEmail(),
                assigneeUsername,
                statut,
                echeance,
                actorEmail
        ));

        return saved;
    }

    @Override
    @Transactional
    public void unassign(UUID actorId, UUID tacheId, UUID utilisateurId) {
        Tache t = tacheRepo.findById(tacheId)
                .orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));

        perm.requireRole(t.getProjet().getId(), actorId, Role.administrateur, Role.membre);

        TacheAssigneeId id = new TacheAssigneeId(tacheId, utilisateurId);

        TacheAssignee cur = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Assignation introuvable"));

        HistoriqueDeTache h = new HistoriqueDeTache();
        h.setTache(t);
        utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
        h.setTypeChangement("desaffectation");
        h.setAncienneValeur(utilisateurId.toString());
        h.setNouvelleValeur(null);
        h.setCreeLe(OffsetDateTime.now());
        histRepo.save(h);

        repo.deleteById(id);
    }

}
