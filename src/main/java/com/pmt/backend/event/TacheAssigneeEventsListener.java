package com.pmt.backend.event;

import com.pmt.backend.repo.ParticipationRepository;
import com.pmt.backend.service.NotificationService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.util.StringUtils;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TacheAssigneeEventsListener {

    private final NotificationService notificationService;
    private final ParticipationRepository participationRepository;

    public TacheAssigneeEventsListener(NotificationService notificationService,
                                       ParticipationRepository participationRepository) {
        this.notificationService = notificationService;
        this.participationRepository = participationRepository;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAssigned(TacheAssigneeCreatedEvent evt) {
        notificationService.sendTaskAssigned(
                evt.actorEmail(),
                evt.assigneeEmail(),
                evt.assigneeUsername(),
                evt.projetNom(),
                evt.tacheId().toString(),
                evt.tacheTitre(),
                evt.statut(),
                evt.echeanceIso8601()
        );

        Set<String> otherEmails = participationRepository.findByProjet_Id(evt.projetId())
                .stream()
                .map(p -> p.getUtilisateur() != null ? p.getUtilisateur().getEmail() : null)
                .filter(StringUtils::hasText)
                .filter(e -> !e.equalsIgnoreCase(evt.assigneeEmail()))
                .collect(Collectors.toSet());

        for (String email : otherEmails) {
            notificationService.sendTaskAssigned(
                    evt.actorEmail(),
                    email,
                    null,
                    evt.projetNom(),
                    evt.tacheId().toString(),
                    evt.tacheTitre(),
                    evt.statut(),
                    evt.echeanceIso8601()
            );
        }
    }
}