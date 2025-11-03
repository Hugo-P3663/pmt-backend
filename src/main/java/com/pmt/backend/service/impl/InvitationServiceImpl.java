package com.pmt.backend.service.impl;

import com.pmt.backend.event.InvitationCreatedEvent;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Invitation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Role;
import com.pmt.backend.repo.InvitationRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.service.InvitationService;
import com.pmt.backend.service.PermissionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class InvitationServiceImpl implements InvitationService {

    private final InvitationRepository repo;
    private final ProjetRepository projetRepo;
    private final ApplicationEventPublisher publisher;
    private final PermissionService perm;

    public InvitationServiceImpl(InvitationRepository repo,
                                 ProjetRepository projetRepo,
                                 ApplicationEventPublisher publisher,
                                 PermissionService perm) {
        this.repo = repo;
        this.projetRepo = projetRepo;
        this.publisher = publisher;
        this.perm = perm;
    }

    @Override
    public List<Invitation> listByProjet(UUID actorId, UUID projetId) {
        perm.requireParticipant(projetId, actorId);
        Projet p = projetRepo.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        return repo.findByProjet(p);
    }

    @Override
    @Transactional
    public Invitation send(UUID actorId, UUID projetId, String email) {
        perm.requireRole(projetId, actorId, Role.administrateur);
        Projet p = projetRepo.findById(projetId).orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));
        Invitation i = new Invitation();
        i.setProjet(p);
        i.setEmail(email);
        i.setStatut("envoyee");
        i.setEnvoyeLe(OffsetDateTime.now());
        Invitation saved = repo.save(i);
        String inviterName = (p.getAdmin() != null) ? p.getAdmin().getNomUtilisateur() : null;
        publisher.publishEvent(new InvitationCreatedEvent(p.getId(), p.getNom(), email, inviterName));
        return saved;
    }

    @Override
    @Transactional
    public Invitation updateStatut(UUID invitationId, String statut) {
        Invitation cur = repo.findById(invitationId).orElseThrow(() -> new NotFoundException("Invitation introuvable: " + invitationId));
        cur.setStatut(statut);
        if ("acceptee".equalsIgnoreCase(statut) || "refusee".equalsIgnoreCase(statut) || "expiree".equalsIgnoreCase(statut)) {
            cur.setReponduLe(OffsetDateTime.now());
        }
        return repo.save(cur);
    }

    @Override
    @Transactional
    public void delete(UUID actorId, UUID invitationId) {
        Invitation cur = repo.findById(invitationId).orElseThrow(() -> new NotFoundException("Invitation introuvable: " + invitationId));
        perm.requireRole(cur.getProjet().getId(), actorId, Role.administrateur);
        repo.delete(cur);
    }
}
