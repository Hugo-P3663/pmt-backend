package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Tache;
import com.pmt.backend.model.TacheAssignee;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.TacheAssigneeId;
import com.pmt.backend.repo.TacheAssigneeRepository;
import com.pmt.backend.repo.TacheRepository;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.TacheAssigneeService;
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

    public TacheAssigneeServiceImpl(TacheAssigneeRepository repo, TacheRepository tacheRepo, UtilisateurRepository utilisateurRepo) {
        this.repo = repo;
        this.tacheRepo = tacheRepo;
        this.utilisateurRepo = utilisateurRepo;
    }

    @Override
    public List<TacheAssignee> listByTache(UUID tacheId) {
        Tache t = tacheRepo.findById(tacheId).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));
        return repo.findByTache(t);
    }

    @Override
    public List<TacheAssignee> listByUtilisateur(UUID utilisateurId) {
        Utilisateur u = utilisateurRepo.findById(utilisateurId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));
        return repo.findByUtilisateur(u);
    }

    @Override
    @Transactional
    public TacheAssignee assign(UUID tacheId, UUID utilisateurId) {
        Tache t = tacheRepo.findById(tacheId).orElseThrow(() -> new NotFoundException("Tâche introuvable: " + tacheId));
        Utilisateur u = utilisateurRepo.findById(utilisateurId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + utilisateurId));
        if (repo.existsByTacheAndUtilisateur(t, u)) {
            throw new ConflictException("Déjà assigné");
        }
        TacheAssignee ta = new TacheAssignee();
        ta.setId(new TacheAssigneeId(tacheId, utilisateurId));
        ta.setTache(t);
        ta.setUtilisateur(u);
        ta.setAssigneLe(OffsetDateTime.now());
        return repo.save(ta);
    }

    @Override
    @Transactional
    public void unassign(UUID tacheId, UUID utilisateurId) {
        TacheAssigneeId id = new TacheAssigneeId(tacheId, utilisateurId);
        TacheAssignee cur = repo.findById(id).orElseThrow(() -> new NotFoundException("Assignation introuvable"));
        repo.delete(cur);
    }
}
