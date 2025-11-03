package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.ForbiddenException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.dto.LoginRequest;
import com.pmt.backend.model.dto.AuthResponse;
import com.pmt.backend.model.dto.RegisterRequest;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Utilisateur u = utilisateurRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + request.email()));
        String stored = u.getMotDePasseHash();
        boolean ok;
        if (StringUtils.hasText(stored) && stored.startsWith("$2")) {
            ok = passwordEncoder.matches(request.motDePasse(), stored);
        } else {
            ok = StringUtils.hasText(stored) && stored.equals(request.motDePasse());
        }
        if (!ok) {
            throw new ForbiddenException("Identifiants invalides");
        }
        return new AuthResponse(u.getId(), u.getNomUtilisateur(), u.getEmail());
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (utilisateurRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Email déjà utilisé");
        }
        if (utilisateurRepository.existsByNomUtilisateurIgnoreCase(request.nomUtilisateur())) {
            throw new ConflictException("Nom d’utilisateur déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setNomUtilisateur(request.nomUtilisateur());
        u.setEmail(request.email());
        u.setMotDePasseHash(passwordEncoder.encode(request.motDePasse()));
        u.setCreeLe(OffsetDateTime.now());
        u.setMajLe(OffsetDateTime.now());
        Utilisateur saved = utilisateurRepository.save(u);
        return new AuthResponse(saved.getId(), saved.getNomUtilisateur(), saved.getEmail());
    }
}
