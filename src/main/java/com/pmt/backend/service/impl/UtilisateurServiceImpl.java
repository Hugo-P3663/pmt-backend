package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.UtilisateurService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurRepository repo;

    public UtilisateurServiceImpl(UtilisateurRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Utilisateur> listAll() {
        return repo.findAll();
    }

    @Override
    public Utilisateur get(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + id));
    }

    @Override
    public Utilisateur getByEmail(String emailRaw) {
        String email = normalizeEmail(emailRaw);
        return repo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable (email): " + email));
    }

    @Override
    @Transactional
    public Utilisateur create(Utilisateur u) {
        String email = normalizeEmail(u.getEmail());
        if (!StringUtils.hasText(email)) {
            throw new ConflictException("Email requis");
        }
        if (repo.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email déjà utilisé: " + email);
        }
        u.setEmail(email);
        return repo.save(u);
    }

    @Override
    @Transactional
    public Utilisateur update(UUID id, Utilisateur u) {
        Utilisateur cur = get(id);
        String email = normalizeEmail(u.getEmail());
        if (!StringUtils.hasText(email)) {
            throw new ConflictException("Email requis");
        }
        if (!cur.getEmail().equalsIgnoreCase(email) && repo.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email déjà utilisé: " + email);
        }
        cur.setNomUtilisateur(u.getNomUtilisateur());
        cur.setEmail(email);
        cur.setMotDePasseHash(u.getMotDePasseHash());
        return repo.save(cur);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Utilisateur cur = get(id);
        repo.delete(cur);
    }

    private String normalizeEmail(String email) {
        if (email == null) return null;
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
