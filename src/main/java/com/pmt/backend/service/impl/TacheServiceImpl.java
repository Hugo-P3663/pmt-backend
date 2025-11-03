package com.pmt.backend.service.impl;

import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.*;
import com.pmt.backend.repo.HistoriqueDeTacheRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.repo.TacheRepository;
import com.pmt.backend.repo.UtilisateurRepository;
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

    public TacheServiceImpl(TacheRepository repo,
                            ProjetRepository projetRepo,
                            UtilisateurRepository utilisateurRepo,
                            HistoriqueDeTacheRepository histRepo) {
        this.repo = repo;
        this.projetRepo = projetRepo;
        this.utilisateurRepo = utilisateurRepo;
        this.histRepo = histRepo;
    }

    @Override
    public List<Tache> listAll() {
        return repo.findAll();
    }

    @Override
    public List<Tache> listByProjet(UUID projetId) {
        projetRepo.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        return repo.findByProjetId(projetId);
    }

    @Override
    public List<Tache> listByProjetAndStatut(UUID projetId, StatutTache statut) {
        projetRepo.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        return repo.findByProjetIdAndStatut(projetId, statut);
    }

    @Override
    public Tache get(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + id));
    }

    @Override
    @Transactional
    public Tache create(Tache t) {
        if (t.getProjet() == null || t.getProjet().getId() == null) {
            throw new IllegalArgumentException("projet requis");
        }
        Projet p = projetRepo.findById(t.getProjet().getId())
                .orElseThrow(() -> new NotFoundException("Projet introuvable: " + t.getProjet().getId()));
        t.setProjet(p);
        return repo.save(t);
    }

    @Override
    @Transactional
    public Tache update(UUID id, Tache t) {
        Tache cur = get(id);
        OffsetDateTime now = OffsetDateTime.now();

        if (t.getTitre() != null && !t.getTitre().equals(cur.getTitre())) {
            HistoriqueDeTache h = new HistoriqueDeTache();
            h.setTache(cur);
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
            h.setTypeChangement("echeance");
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
    public void delete(UUID id) {
        Tache cur = get(id);
        repo.delete(cur);
    }

    @Override
    @Transactional
    public Tache changeStatut(UUID id, StatutTache nouveauStatut, UUID auteurId) {
        Tache cur = get(id);
        StatutTache ancien = cur.getStatut();
        if (ancien == nouveauStatut) return cur;

        cur.setStatut(nouveauStatut);

        HistoriqueDeTache h = new HistoriqueDeTache();
        h.setTache(cur);
        if (auteurId != null) {
            utilisateurRepo.findById(auteurId).ifPresent(h::setAuteur);
        }
        h.setTypeChangement("statut");
        h.setAncienneValeur(ancien != null ? ancien.name() : null);
        h.setNouvelleValeur(nouveauStatut.name());
        h.setCreeLe(OffsetDateTime.now());
        histRepo.save(h);

        return repo.save(cur);
    }
}