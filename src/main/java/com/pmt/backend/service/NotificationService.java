package com.pmt.backend.service;

import org.springframework.lang.Nullable;

// Service de notification
public interface NotificationService {

    // Envoie un email générique, éventuellement avec une adresse de réponse
    void sendEmailFrom(@Nullable String actorEmail, String to, String subject, String text);

    // Notifie par email l’assignation d’une tâche à un utilisateur
    void sendTaskAssigned(
            @Nullable String actorEmail,
            String assigneeEmail,
            @Nullable String assigneeUsername,
            String projetNom,
            String tacheId,
            String tacheTitre,
            @Nullable String statut,
            @Nullable String echeanceIso8601
    );

    // Envoie une invitation à rejoindre un projet à l’adresse cible
    void sendProjectInvitation(String toEmail, String projetNom, @Nullable String inviterName);
}
