package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.service.ProjetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjetServiceImpl implements ProjetService {

    private final ProjetRepository repo;

    public ProjetServiceImpl(ProjetRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Projet> listAll() {
        return repo.findAll();
    }

    @Override
    public Projet get(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Projet introuvable: " + id));
    }

    @Override
    @Transactional
    public Projet create(Projet p) {
        Utilisateur admin = p.getAdmin();
        if (admin == null) {
            throw new IllegalArgumentException("admin requis pour créer un projet");
        }
        if (repo.existsByAdminAndNom(admin, p.getNom())) {
            throw new ConflictException("Nom de projet déjà utilisé par cet administrateur: " + p.getNom());
        }
        return repo.save(p);
    }

    @Override
    @Transactional
    public Projet update(UUID id, Projet p) {
        Projet cur = get(id);
        boolean adminChange = p.getAdmin() != null && !p.getAdmin().getId().equals(cur.getAdmin().getId());
        boolean nameChange = p.getNom() != null && !p.getNom().equals(cur.getNom());
        if (adminChange || nameChange) {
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
    public void delete(UUID id) {
        Projet cur = get(id);
        repo.delete(cur);
    }
}
