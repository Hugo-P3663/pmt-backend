package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ForbiddenException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Role;
import com.pmt.backend.model.id.ParticipationId;
import com.pmt.backend.repo.ParticipationRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.PermissionService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

@Service
public class PermissionServiceImpl implements PermissionService {

    private final ParticipationRepository participationRepository;
    private final ProjetRepository projetRepository;
    private final UtilisateurRepository utilisateurRepository;

    public PermissionServiceImpl(ParticipationRepository participationRepository,
                                 ProjetRepository projetRepository,
                                 UtilisateurRepository utilisateurRepository) {
        this.participationRepository = participationRepository;
        this.projetRepository = projetRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public void requireParticipant(UUID projetId, UUID actorId) {
        projetRepository.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        utilisateurRepository.findById(actorId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + actorId));
        ParticipationId pid = new ParticipationId(actorId, projetId);
        if (participationRepository.findById(pid).isEmpty()) {
            throw new ForbiddenException("Accès refusé: non participant du projet");
        }
    }

    @Override
    public void requireRole(UUID projetId, UUID actorId, Role... allowed) {
        projetRepository.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        utilisateurRepository.findById(actorId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + actorId));
        ParticipationId pid = new ParticipationId(actorId, projetId);
        Participation p = participationRepository.findById(pid)
                .orElseThrow(() -> new ForbiddenException("Accès refusé: non participant du projet"));
        Set<Role> set = EnumSet.noneOf(Role.class);
        set.addAll(Arrays.asList(allowed));
        if (!set.contains(p.getRole())) {
            throw new ForbiddenException("Accès refusé: rôle insuffisant");
        }
    }

    @Override
    public boolean isParticipant(UUID projetId, UUID userId) {
        return participationRepository.findById(new ParticipationId(userId, projetId)).isPresent();
    }

    @Override
    public Role getRole(UUID projetId, UUID userId) {
        return participationRepository.findById(new ParticipationId(userId, projetId))
                .map(Participation::getRole)
                .orElseThrow(() -> new ForbiddenException("Non participant du projet"));
    }
}