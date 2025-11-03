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

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    @Nullable
    private final JavaMailSender mailSender;

    @Value("${app.mail.from:}")
    private String appFrom;

    @Value("${spring.mail.username:}")
    private String smtpUser;

    public NotificationServiceImpl(@Nullable JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    private String fallbackFrom() {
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
        if (mailSender == null) {
            log.info("[no-mail] to='{}' subject='{}' text='{}' (from='{}')", to, subject, text, actorEmail);
            return;
        }
        String initialFrom = StringUtils.hasText(appFrom) ? appFrom : (StringUtils.hasText(actorEmail) ? actorEmail : fallbackFrom());
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(text);
            msg.setFrom(initialFrom);
            if (StringUtils.hasText(actorEmail)) msg.setReplyTo(actorEmail);
            mailSender.send(msg);
        } catch (Exception e1) {
            log.warn("Echec envoi mail from='{}' ({}). Fallback.", initialFrom, e1.getMessage());
            try {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setTo(to);
                msg.setSubject(subject);
                msg.setText(text);
                msg.setFrom(fallbackFrom());
                if (StringUtils.hasText(actorEmail)) msg.setReplyTo(actorEmail);
                mailSender.send(msg);
            } catch (Exception e2) {
                log.error("Echec envoi mail (fallback). to='{}' subject='{}' err='{}'", to, subject, e2.getMessage());
            }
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
        String subject = "Nouvelle tâche assignée : #" + tacheId + " — " + tacheTitre;
        StringBuilder body = new StringBuilder();
        body.append("Bonjour");
        if (StringUtils.hasText(assigneeUsername)) body.append(" ").append(assigneeUsername);
        body.append(",\n\n");
        body.append("Vous avez été assigné(e) à la tâche #").append(tacheId).append(" (").append(tacheTitre).append(").\n");
        if (StringUtils.hasText(projetNom)) body.append("Projet : ").append(projetNom).append("\n");
        if (StringUtils.hasText(statut)) body.append("Statut : ").append(statut).append("\n");
        if (StringUtils.hasText(echeanceIso8601)) body.append("Échéance : ").append(echeanceIso8601).append("\n");
        body.append("\nMessage automatique.");
        sendEmailFrom(actorEmail, assigneeEmail, subject, body.toString());
    }

    @Override
    @Async
    public void sendProjectInvitation(String toEmail, String projetNom, @Nullable String inviterName) {
        String subject = "Invitation au projet " + (StringUtils.hasText(projetNom) ? projetNom : "");
        String body = "Bonjour,\n\n" +
                (StringUtils.hasText(inviterName) ? inviterName : "Un administrateur") +
                " vous a invité à rejoindre le projet " + (StringUtils.hasText(projetNom) ? projetNom : "(sans nom)") + ".\n\n" +
                "Message automatique.";
        sendEmailFrom(null, toEmail, subject, body);
    }
}
