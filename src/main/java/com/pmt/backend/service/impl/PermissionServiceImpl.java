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
        // Vérifie que le projet et l'utilisateur existent
        projetRepository.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        utilisateurRepository.findById(actorId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + actorId));

        // Refuse l’accès si l’utilisateur n’est pas participant au projet
        ParticipationId pid = new ParticipationId(actorId, projetId);
        if (participationRepository.findById(pid).isEmpty()) {
            throw new ForbiddenException("Accès refusé: non participant du projet");
        }
    }

    @Override
    public void requireRole(UUID projetId, UUID actorId, Role... allowed) {
        // Vérifie que le projet et l'utilisateur existent
        projetRepository.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        utilisateurRepository.findById(actorId).orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + actorId));

        // Récupère la participation pour connaître le rôle réel
        ParticipationId pid = new ParticipationId(actorId, projetId);
        Participation p = participationRepository.findById(pid)
                .orElseThrow(() -> new ForbiddenException("Accès refusé: non participant du projet"));

        // Construit l'ensemble des rôles autorisés et vérifie si le rôle de l'utilisateur en fait partie
        Set<Role> set = EnumSet.noneOf(Role.class);
        set.addAll(Arrays.asList(allowed));
        if (!set.contains(p.getRole())) {
            throw new ForbiddenException("Accès refusé: rôle insuffisant");
        }
    }

    @Override
    public boolean isParticipant(UUID projetId, UUID userId) {
        // Retourne true si l'utilisateur participe au projet
        return participationRepository.findById(new ParticipationId(userId, projetId)).isPresent();
    }

    @Override
    public Role getRole(UUID projetId, UUID userId) {
        // Retourne le rôle de l'utilisateur sur le projet ou une erreur si non participant
        return participationRepository.findById(new ParticipationId(userId, projetId))
                .map(Participation::getRole)
                .orElseThrow(() -> new ForbiddenException("Non participant du projet"));
    }
}
