package com.pmt.backend.event;

import com.pmt.backend.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.mockito.Mockito.*;


@ActiveProfiles("test")
class InvitationEventsListenerTest {

    private NotificationService notificationService;
    private InvitationEventsListener listener;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        listener = new InvitationEventsListener(notificationService);
    }

    @Test
    void testOnInvitationCreated_callsNotificationService() {
        UUID projetId = UUID.randomUUID();
        InvitationCreatedEvent evt = new InvitationCreatedEvent(
                projetId, "Projet X", "invite@example.com", "Alice"
        );

        listener.onInvitationCreated(evt);

        verify(notificationService, times(1))
                .sendProjectInvitation("invite@example.com", "Projet X", "Alice");
    }
}
