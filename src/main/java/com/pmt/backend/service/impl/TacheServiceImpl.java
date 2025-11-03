package com.pmt.backend.service.impl;

import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.*;
import com.pmt.backend.repo.HistoriqueDeTacheRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.repo.TacheRepository;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.PermissionService;
import com.pmt.backend.service.TacheService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TacheServiceImpl implements TacheService {
    private final TacheRepository repo;
    private final ProjetRepository projetRepo;
    private final UtilisateurRepository utilisateurRepo;
    private final HistoriqueDeTacheRepository histRepo;
    private final PermissionService perm;

    public TacheServiceImpl(TacheRepository repo,
                            ProjetRepository projetRepo,
                            UtilisateurRepository utilisateurRepo,
                            HistoriqueDeTacheRepository histRepo,
                            PermissionService perm) {
        this.repo = repo;
        this.projetRepo = projetRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.histRepo = histRepo;
        this.perm = perm;
    }

    @Override
    public List<Tache> listAll(UUID actorId) {
        return repo.findAll();
    }

    @Override
    public List<Tache> listByProjet(UUID actorId, UUID projetId) {
        perm.requireParticipant(projetId, actorId);
        projetRepo.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        return repo.findByProjetId(projetId);
    }

    @Override
    public List<Tache> listByProjetAndStatut(UUID actorId, UUID projetId, StatutTache statut) {
        perm.requireParticipant(projetId, actorId);
        projetRepo.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        return repo.findByProjetIdAndStatut(projetId, statut);
    }

    @Override
    public Tache get(UUID actorId, UUID id) {
        Tache t = repo.findById(id).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + id));
        perm.requireParticipant(t.getProjet().getId(), actorId);
        return t;
    }

    @Override
    @Transactional
    public Tache create(UUID actorId, Tache t) {
        if (t.getProjet() == null || t.getProjet().getId() == null) {
            throw new IllegalArgumentException("projet requis");
        }
        UUID projetId = t.getProjet().getId();
        perm.requireRole(projetId, actorId, Role.administrateur, Role.membre);
        Projet p = projetRepo.findById(projetId)
                .orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        t.setProjet(p);
        return repo.save(t);
    }

    @Override
    @Transactional
    public Tache update(UUID actorId, UUID id, Tache t) {
        Tache cur = repo.findById(id).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + id));
        perm.requireRole(cur.getProjet().getId(), actorId, Role.administrateur, Role.membre);

        OffsetDateTime now = OffsetDateTime.now();

        if (t.getTitre() != null && !t.getTitre().equals(cur.getTitre())) {
            HistoriqueDeTache h = new HistoriqueDeTache();
            h.setTache(cur);
            utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
            h.setTypeChangement("titre");
            h.setAncienneValeur(cur.getTitre());
            h.setNouvelleValeur(t.getTitre());
            h.setCreeLe(now);
            histRepo.save(h);
            cur.setTitre(t.getTitre());
        }

        if (t.getDescription() != null && !t.getDescription().equals(cur.getDescription())) {
            HistoriqueDeTache h = new HistoriqueDeTache();
            h.setTache(cur);
            utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
            h.setTypeChangement("description");
            h.setAncienneValeur(cur.getDescription());
            h.setNouvelleValeur(t.getDescription());
            h.setCreeLe(now);
            histRepo.save(h);
            cur.setDescription(t.getDescription());
        }

        if (t.getPriorite() != null && !t.getPriorite().equals(cur.getPriorite())) {
            HistoriqueDeTache h = new HistoriqueDeTache();
            h.setTache(cur);
            utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
            h.setTypeChangement("priorite");
            h.setAncienneValeur(cur.getPriorite());
            h.setNouvelleValeur(t.getPriorite());
            h.setCreeLe(now);
            histRepo.save(h);
            cur.setPriorite(t.getPriorite());
        }

        if ((t.getEcheanceLe() != null && !t.getEcheanceLe().equals(cur.getEcheanceLe()))
                || (t.getEcheanceLe() == null && cur.getEcheanceLe() != null)) {
            HistoriqueDeTache h = new HistoriqueDeTache();
            h.setTache(cur);
            utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
            h.setTypeChangement("date_fin");
            h.setAncienneValeur(cur.getEcheanceLe() != null ? cur.getEcheanceLe().toString() : null);
            h.setNouvelleValeur(t.getEcheanceLe() != null ? t.getEcheanceLe().toString() : null);
            h.setCreeLe(now);
            histRepo.save(h);
            cur.setEcheanceLe(t.getEcheanceLe());
        }

        if (t.getStatut() != null && t.getStatut() != cur.getStatut()) {
            StatutTache ancien = cur.getStatut();
            cur.setStatut(t.getStatut());
            HistoriqueDeTache h = new HistoriqueDeTache();
            h.setTache(cur);
            utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
            h.setTypeChangement("statut");
            h.setAncienneValeur(ancien != null ? ancien.name() : null);
            h.setNouvelleValeur(t.getStatut().name());
            h.setCreeLe(now);
            histRepo.save(h);
        }

        return repo.save(cur);
    }

    @Override
    @Transactional
    public void delete(UUID actorId, UUID id) {
        Tache cur = repo.findById(id).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + id));
        perm.requireRole(cur.getProjet().getId(), actorId, Role.administrateur, Role.membre);
        repo.delete(cur);
    }

    @Override
    @Transactional
    public Tache changeStatut(UUID actorId, UUID id, StatutTache nouveauStatut) {
        Tache cur = repo.findById(id).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + id));
        perm.requireRole(cur.getProjet().getId(), actorId, Role.administrateur, Role.membre);
        StatutTache ancien = cur.getStatut();
        if (ancien == nouveauStatut) return cur;

        cur.setStatut(nouveauStatut);

        if (nouveauStatut == StatutTache.termine && cur.getEcheanceLe() == null) {
            cur.setEcheanceLe(OffsetDateTime.now());
        }

        HistoriqueDeTache h = new HistoriqueDeTache();
        h.setTache(cur);
        utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
        h.setTypeChangement("statut");
        h.setAncienneValeur(ancien != null ? ancien.name() : null);
        h.setNouvelleValeur(nouveauStatut.name());
        h.setCreeLe(OffsetDateTime.now());
        histRepo.save(h);

        return repo.save(cur);
    }

    @Override
    @Transactional
    public Tache setDateFin(UUID actorId, UUID id, String dateFinIso8601) {
        Tache cur = repo.findById(id).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + id));
        perm.requireRole(cur.getProjet().getId(), actorId, Role.administrateur, Role.membre);

        OffsetDateTime oldVal = cur.getEcheanceLe();
        OffsetDateTime newVal = null;
        if (dateFinIso8601 != null && !dateFinIso8601.isBlank()) {
            newVal = OffsetDateTime.parse(dateFinIso8601);
        }

        boolean changed = (oldVal == null && newVal != null) || (oldVal != null && !oldVal.equals(newVal));
        if (changed) {
            HistoriqueDeTache h = new HistoriqueDeTache();
            h.setTache(cur);
            utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
            h.setTypeChangement("date_fin");
            h.setAncienneValeur(oldVal != null ? oldVal.toString() : null);
            h.setNouvelleValeur(newVal != null ? newVal.toString() : null);
            h.setCreeLe(OffsetDateTime.now());
            histRepo.save(h);
            cur.setEcheanceLe(newVal);
        }
        return repo.save(cur);
    }
}
