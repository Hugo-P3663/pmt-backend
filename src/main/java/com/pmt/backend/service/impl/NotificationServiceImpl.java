package com.pmt.backend.service.impl;

import com.pmt.backend.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class NotificationServiceImpl implements NotificationService {

    // Logger pour tracer l'envoi des emails
    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    // Sender SMTP optionnel
    @Nullable
    private final JavaMailSender mailSender;

    // Adresse "from" applicative
    @Value("${app.mail.from:}")
    private String appFrom;

    // Utilisateur SMTP par défaut
    @Value("${spring.mail.username:}")
    private String smtpUser;

    // URL de base du front utilisée dans les liens envoyés par email
    @Value("${app.front.base-url:https://app.example.com}")
    private String frontBaseUrl;

    // Flag de désactivation globale de l'envoi d'emails (mode debug / local)
    @Value("${app.mail.disabled:false}")
    private boolean mailDisabled;

    public NotificationServiceImpl(@Nullable JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Détermine l'adresse d'expéditeur
    private String effectiveFrom() {
        if (StringUtils.hasText(appFrom)) return appFrom;
        if (StringUtils.hasText(smtpUser)) return smtpUser;
        return "no-reply@pmt.local";
    }

    @Override
    @Async
    public void sendEmailFrom(@Nullable String actorEmail, String to, String subject, String text) {
        if (!StringUtils.hasText(to)) {
            log.warn("[mail] destinataire manquant, sujet='{}'", subject);
            return;
        }
        final String from = effectiveFrom();

        // Si les mails sont désactivés ou aucun sender n'est configuré, on log juste le contenu
        if (mailDisabled || mailSender == null) {
            log.info("[no-mail] to='{}' subject='{}' text='{}' (from='{}')", to, subject, text, from);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(text);
            msg.setFrom(from);
            // Permet au destinataire de répondre directement à la personne à l'origine de l'action
            if (StringUtils.hasText(actorEmail)) msg.setReplyTo(actorEmail);
            mailSender.send(msg);
            log.info("[mail] sent to='{}' subject='{}' from='{}'", to, subject, from);
        } catch (Exception e) {
            log.error("[mail] Echec envoi to='{}' subject='{}' from='{}' err='{}'", to, subject, from, e.getMessage());
        }
    }

    @Override
    @Async
    public void sendTaskAssigned(@Nullable String actorEmail,
                                 String assigneeEmail,
                                 @Nullable String assigneeUsername,
                                 String projetNom,
                                 String tacheId,
                                 String tacheTitre,
                                 @Nullable String statut,
                                 @Nullable String echeanceIso8601) {
        // Objet d'email
        String subject = "Nouvelle tâche assignée : #" + tacheId + " — " + tacheTitre;

        // Corps de l’email
        StringBuilder body = new StringBuilder();
        body.append("Bonjour");
        body.append(",\n\n");
        body.append("La tâche suivante a été assignée à ");
        if (StringUtils.hasText(assigneeUsername)) {
            body.append(assigneeUsername);
        } else {
            body.append("vous");
        }
        body.append(" :\n\n");
        body.append("Tâche : #").append(tacheId).append(" — ").append(tacheTitre).append("\n");
        if (StringUtils.hasText(projetNom)) body.append("Projet : ").append(projetNom).append("\n");
        if (StringUtils.hasText(statut)) body.append("Statut : ").append(statut).append("\n");
        if (StringUtils.hasText(echeanceIso8601)) body.append("Échéance : ").append(echeanceIso8601).append("\n");
        body.append("\nMessage automatique.");

        sendEmailFrom(actorEmail, assigneeEmail, subject, body.toString());
    }

    @Override
    @Async
    public void sendProjectInvitation(String toEmail, String projetNom, @Nullable String inviterName) {
        // Objet d'email pour une invitation à un projet
        String subject = "Invitation au projet " + (StringUtils.hasText(projetNom) ? projetNom : "");
        // Corps d’email
        String body = """
                Bonjour,

                Vous avez été invité(e) à rejoindre le projet "%s" sur PMT.
                Pour rejoindre le projet, ouvrez l’application et acceptez l’invitation dans “Mes invitations”.
                - Si vous avez déjà un compte, connectez‑vous avec votre e‑mail.
                - Sinon, créez un compte avec cette adresse e‑mail, puis acceptez l’invitation.

                Ouvrir l’application : %s

                Message automatique.
                """.formatted(StringUtils.hasText(projetNom) ? projetNom : "(sans nom)", frontBaseUrl);

        sendEmailFrom(null, toEmail, subject, body);
    }
}
