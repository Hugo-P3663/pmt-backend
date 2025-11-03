package com.pmt.backend.event;

import com.pmt.backend.service.NotificationService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class InvitationEventsListener {

    private final NotificationService notificationService;

    public InvitationEventsListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onInvitationCreated(InvitationCreatedEvent evt) {
        notificationService.sendProjectInvitation(evt.inviteeEmail(), evt.projetNom(), evt.inviterName());
    }
}
