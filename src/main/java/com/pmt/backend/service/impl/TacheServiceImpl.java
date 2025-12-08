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
        // Retourne toutes les tâches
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
        // Seuls administrateur et membre peuvent créer des tâches pour un projet
        perm.requireRole(projetId, actorId, Role.administrateur, Role.membre);
        Projet p = projetRepo.findById(projetId)
                .orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        t.setProjet(p);
        return repo.save(t);
    }

    @Override
    @Transactional
    public Tache update(UUID actorId, UUID id, Tache req) {
        Tache cur = repo.findById(id).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + id));
        perm.requireRole(cur.getProjet().getId(), actorId, Role.administrateur, Role.membre);

        // Sauvegarde des anciennes valeurs pour enregistrer un historique des modifications
        String oldTitre = cur.getTitre();
        String oldDesc = cur.getDescription();
        String oldPriorite = cur.getPriorite();
        String oldEcheance = cur.getEcheanceLe() != null ? cur.getEcheanceLe().toString() : null;

        cur.setTitre(req.getTitre());
        cur.setDescription(req.getDescription());
        cur.setPriorite(req.getPriorite());
        cur.setEcheanceLe(req.getEcheanceLe());

        Tache saved = repo.save(cur);

        // Trace les changements champ par champ dans l’historique
        logChange(saved, actorId, "titre", oldTitre, saved.getTitre());
        logChange(saved, actorId, "description", oldDesc, saved.getDescription());
        logChange(saved, actorId, "priorite", oldPriorite, saved.getPriorite());
        logChange(saved, actorId, "echeanceLe", oldEcheance, saved.getEcheanceLe() != null ? saved.getEcheanceLe().toString() : null);

        return saved;
    }

    private void logChange(Tache t, UUID actorId, String champ, String oldV, String newV) {
        boolean unchanged = (oldV == null && newV == null) || (oldV != null && oldV.equals(newV));
        if (unchanged) return;

        HistoriqueDeTache h = new HistoriqueDeTache();
        h.setTache(t);
        utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
        h.setTypeChangement("modification");
        h.setAncienneValeur(champ + "=" + (oldV == null ? "" : oldV));
        h.setNouvelleValeur(champ + "=" + (newV == null ? "" : newV));
        h.setCreeLe(OffsetDateTime.now());
        histRepo.save(h);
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
        // Si la tâche est marquée terminée sans date de fin, on met la date courante
        if (nouveauStatut == StatutTache.termine && cur.getEcheanceLe() == null) {
            cur.setEcheanceLe(OffsetDateTime.now());
        }

        HistoriqueDeTache h = new HistoriqueDeTache();
        h.setTache(cur);
        utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
        h.setTypeChangement("modification");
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
        OffsetDateTime newVal = dateFinIso8601 != null && !dateFinIso8601.isBlank()
                ? OffsetDateTime.parse(dateFinIso8601) : null;

        // Log dans l’historique uniquement si la valeur change réellement
        if ((oldVal == null && newVal != null) || (oldVal != null && !oldVal.equals(newVal))) {
            HistoriqueDeTache h = new HistoriqueDeTache();
            h.setTache(cur);
            utilisateurRepo.findById(actorId).ifPresent(h::setAuteur);
            h.setTypeChangement("modification");
            h.setAncienneValeur(oldVal != null ? oldVal.toString() : null);
            h.setNouvelleValeur(newVal != null ? newVal.toString() : null);
            h.setCreeLe(OffsetDateTime.now());
            histRepo.save(h);
            cur.setEcheanceLe(newVal);
        }
        return repo.save(cur);
    }
}
