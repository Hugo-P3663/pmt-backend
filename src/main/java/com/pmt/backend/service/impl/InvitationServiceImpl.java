package com.pmt.backend.service.impl;

import com.pmt.backend.event.InvitationCreatedEvent;
import com.pmt.backend.exception.BadRequestException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Invitation;
import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Role;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.ParticipationId;
import com.pmt.backend.repo.InvitationRepository;
import com.pmt.backend.repo.ParticipationRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.repo.UtilisateurRepository;
import com.pmt.backend.service.InvitationService;
import com.pmt.backend.service.PermissionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class InvitationServiceImpl implements InvitationService {

    // Statuts considérés comme "actifs"
    private static final List<String> ACTIVE_STATUSES = Arrays.asList("envoyee", "en_attente");
    // Statuts finaux : l'invitation est terminée et ne doit plus être réutilisée
    private static final List<String> TERMINAL_STATUSES = Arrays.asList("acceptee", "refusee", "expiree", "echouee");

    private final InvitationRepository repo;
    private final UtilisateurRepository userRepo;
    private final ProjetRepository projetRepo;
    private final ParticipationRepository participationRepo;
    private final ApplicationEventPublisher publisher;
    private final PermissionService perm;

    public InvitationServiceImpl(InvitationRepository repo,
                                 UtilisateurRepository userRepo,
                                 ProjetRepository projetRepo,
                                 ParticipationRepository participationRepo,
                                 ApplicationEventPublisher publisher,
                                 PermissionService perm) {
        this.repo = repo;
        this.userRepo = userRepo;
        this.projetRepo = projetRepo;
        this.participationRepo = participationRepo;
        this.publisher = publisher;
        this.perm = perm;
    }

    @Override
    public List<Invitation> listByProjet(UUID actorId, UUID projetId) {
        // Vérifie que l'utilisateur est bien participant du projet
        perm.requireParticipant(projetId, actorId);

        // Charge le projet ou renvoie 404 s'il n'existe pas
        Projet p = projetRepo.findById(projetId)
                .orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));

        // Liste toutes les invitations liées à ce projet
        return repo.findByProjet(p);
    }

    @Override
    @Transactional
    public Invitation send(UUID actorId, UUID projetId, String emailRaw) {
        // Seul un administrateur du projet peut envoyer des invitations
        perm.requireRole(projetId, actorId, Role.administrateur);

        Projet p = projetRepo.findById(projetId)
                .orElseThrow(() -> new NotFoundException("Projet introuvable: " + projetId));

        String email = normalizeEmail(emailRaw);
        if (!StringUtils.hasText(email)) {
            throw new BadRequestException("Email invalide");
        }

        // Empêche d'avoir deux invitations actives pour le même email sur ce projet
        repo.findFirstByProjetAndEmailAndStatutIn(p, email, ACTIVE_STATUSES).ifPresent(inv -> {
            throw new BadRequestException("Une invitation est déjà en cours pour cet email.");
        });

        // Création d'une nouvelle invitation
        Invitation i = new Invitation();
        i.setProjet(p);
        i.setEmail(email);
        i.setStatut("envoyee");
        i.setEnvoyeLe(OffsetDateTime.now());

        Invitation saved = repo.save(i);

        // Publication d'un événement pour déclencher l’envoi de la notification
        String inviterName = null;
        publisher.publishEvent(new InvitationCreatedEvent(p.getId(), p.getNom(), email, inviterName));

        return saved;
    }

    @Override
    @Transactional
    public Invitation updateStatut(UUID actorId, UUID invitationId, String statutRaw) {
        Invitation cur = repo.findById(invitationId)
                .orElseThrow(() -> new NotFoundException("Invitation introuvable: " + invitationId));

        String statut = normalizeStatut(statutRaw);

        // Si l’invitation est acceptée, on ajoute l’utilisateur comme membre du projet
        if ("acceptee".equals(statut)) {
            Utilisateur u = userRepo.findById(actorId)
                    .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + actorId));

            String invited = normalizeEmail(cur.getEmail());
            String userEmail = normalizeEmail(u.getEmail());
            if (!invited.equals(userEmail)) {
                // L’utilisateur connecté n’est pas le destinataire de l’invitation
                throw new BadRequestException("Cette invitation n’est pas destinée à votre e-mail.");
            }

            Projet p = cur.getProjet();
            boolean exists = participationRepo.existsByUtilisateurAndProjet(u, p);
            if (!exists) {
                Participation part = new Participation();
                part.setId(new ParticipationId(u.getId(), p.getId()));
                part.setUtilisateur(u);
                part.setProjet(p);
                part.setRole(Role.membre);
                part.setRejointLe(OffsetDateTime.now());
                participationRepo.save(part);
            }
        }

        // Mise à jour du statut et de la date de réponse si statut final
        cur.setStatut(statut);
        if (TERMINAL_STATUSES.contains(statut)) {
            cur.setReponduLe(OffsetDateTime.now());
        }
        return repo.save(cur);
    }

    @Override
    @Transactional
    public void delete(UUID actorId, UUID invitationId) {
        Invitation cur = repo.findById(invitationId)
                .orElseThrow(() -> new NotFoundException("Invitation introuvable: " + invitationId));

        // Seul un administrateur du projet peut supprimer une invitation
        perm.requireRole(cur.getProjet().getId(), actorId, Role.administrateur);

        repo.delete(cur);
    }

    @Override
    public List<Invitation> listMine(UUID actorId) {
        // Récupère l'utilisateur, puis liste les invitations envoyées à son email
        var user = userRepo.findById(actorId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable: " + actorId));
        return repo.findByEmail(normalizeEmail(user.getEmail()));
    }

    // Normalise l'email pour uniformiser les comparaisons
    private String normalizeEmail(String email) {
        if (email == null) return null;
        return email.trim().toLowerCase(Locale.ROOT);
    }

    // Valide et normalise le statut, lève une 400 si le statut est inconnu
    private String normalizeStatut(String s) {
        if (s == null) return "envoyee";
        s = s.trim().toLowerCase(Locale.ROOT);
        if (!ACTIVE_STATUSES.contains(s) && !TERMINAL_STATUSES.contains(s)) {
            throw new BadRequestException("Statut invalide: " + s);
        }
        return s;
    }

}