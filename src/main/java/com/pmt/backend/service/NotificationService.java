package com.pmt.backend.service;

import org.springframework.lang.Nullable;

public interface NotificationService {

    void sendEmailFrom(@Nullable String actorEmail, String to, String subject, String text);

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

    void sendProjectInvitation(String toEmail, String projetNom, @Nullable String inviterName);
}
