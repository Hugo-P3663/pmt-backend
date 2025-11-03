package com.pmt.backend.service.impl;

import com.pmt.backend.event.TacheAssigneeCreatedEvent;
import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.model.Tache;
import com.pmt.backend.model.TacheAssignee;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.TacheAssigneeId;
import com.pmt.backend.repo.HistoriqueDeTacheRepository;
import com.pmt.backend.repo.TacheAssigneeRepository;
import com.pmt.backend.repo.TacheRepository;
import com.pmt.backend.repo.UtilisateurRepository;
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

    public TacheAssigneeServiceImpl(TacheAssigneeRepository repo,
                                    TacheRepository tacheRepo,
                                    UtilisateurRepository utilisateurRepo,
                                    HistoriqueDeTacheRepository histRepo,
                                    ApplicationEventPublisher publisher) {
        this.repo = repo;
        this.tacheRepo = tacheRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.histRepo = histRepo;
        this.publisher = publisher;
    }

    @Override
    public List<TacheAssignee> listByTache(UUID tacheId) {
        Tache t = tacheRepo.findById(tacheId)
                .orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));
        return repo.findByTache(t);
    }

    @Override
    public List<TacheAssignee> listByUtilisateur(UUID utilisateurId) {
        Utilisateur u = utilisateurRepo.findById(utilisateurId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));
        return repo.findByUtilisateur(u);
    }

    @Override
    @Transactional
    public TacheAssignee assign(UUID tacheId, UUID utilisateurId) {
        Tache t = tacheRepo.findById(tacheId)
                .orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));
        Utilisateur u = utilisateurRepo.findById(utilisateurId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));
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
        h.setTypeChangement("assignation");
        h.setAncienneValeur(null);
        h.setNouvelleValeur(u.getId().toString());
        h.setCreeLe(OffsetDateTime.now());
        histRepo.save(h);

        String actorEmail = null;
        String echeance = t.getEcheanceLe() != null ? t.getEcheanceLe().toString() : null;
        String statut = t.getStatut() != null ? t.getStatut().name() : null;

        String assigneeUsername = u.getNomUtilisateur();

        publisher.publishEvent(new TacheAssigneeCreatedEvent(
                t.getProjet().getId(),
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
    public void unassign(UUID tacheId, UUID utilisateurId) {
        TacheAssigneeId id = new TacheAssigneeId(tacheId, utilisateurId);
        TacheAssignee cur = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Assignation introuvable"));
        repo.delete(cur);

        Tache t = tacheRepo.findById(tacheId)
                .orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));

        HistoriqueDeTache h = new HistoriqueDeTache();
        h.setTache(t);
        h.setTypeChangement("desassignation");
        h.setAncienneValeur(utilisateurId.toString());
        h.setNouvelleValeur(null);
        h.setCreeLe(OffsetDateTime.now());
        histRepo.save(h);
    }
}