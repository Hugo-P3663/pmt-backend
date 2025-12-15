package com.pmt.backend.event;

import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.repo.ParticipationRepository;
import com.pmt.backend.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ActiveProfiles("test")
class TacheAssigneeEventsListenerTest {

    private NotificationService notificationService;
    private ParticipationRepository participationRepository;
    private TacheAssigneeEventsListener listener;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        participationRepository = mock(ParticipationRepository.class);
        listener = new TacheAssigneeEventsListener(notificationService, participationRepository);
    }

    @Test
    void testOnAssigned_callsNotificationServiceForAssigneeAndOthers() {
        UUID projetId = UUID.randomUUID();
        UUID tacheId = UUID.randomUUID();

        Utilisateur u1 = new Utilisateur();
        u1.setEmail("user1@example.com");

        Utilisateur u2 = new Utilisateur();
        u2.setEmail("user2@example.com");

        Participation p1 = new Participation();
        p1.setUtilisateur(u1);

        Participation p2 = new Participation();
        p2.setUtilisateur(u2);

        when(participationRepository.findByProjet_Id(projetId)).thenReturn(List.of(p1, p2));

        TacheAssigneeCreatedEvent evt = new TacheAssigneeCreatedEvent(
                projetId,
                tacheId,
                "Tâche ABC",
                "Projet X",
                "assignee@example.com",
                "Bob",
                "EN_COURS",
                "2025-11-30T12:00:00",
                "actor@example.com"
        );

        listener.onAssigned(evt);

        verify(notificationService, times(1))
                .sendTaskAssigned("actor@example.com", "assignee@example.com", "Bob",
                        "Projet X", tacheId.toString(), "Tâche ABC", "EN_COURS", "2025-11-30T12:00:00");

        verify(notificationService, times(1))
                .sendTaskAssigned("actor@example.com", "user1@example.com", null,
                        "Projet X", tacheId.toString(), "Tâche ABC", "EN_COURS", "2025-11-30T12:00:00");

        verify(notificationService, times(1))
                .sendTaskAssigned("actor@example.com", "user2@example.com", null,
                        "Projet X", tacheId.toString(), "Tâche ABC", "EN_COURS", "2025-11-30T12:00:00");
    }
}
