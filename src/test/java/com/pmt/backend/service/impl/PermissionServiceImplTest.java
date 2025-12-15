package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ForbiddenException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Role;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.ParticipationId;
import com.pmt.backend.repo.ParticipationRepository;
import com.pmt.backend.repo.ProjetRepository;
import com.pmt.backend.repo.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class PermissionServiceImplTest {

    @Mock private ParticipationRepository participationRepository;
    @Mock private ProjetRepository projetRepository;
    @Mock private UtilisateurRepository utilisateurRepository;

    @InjectMocks
    private PermissionServiceImpl service;

    private UUID projetId;
    private UUID userId;
    private Projet projet;
    private Utilisateur user;

    @BeforeEach
    void init() {
        projetId = UUID.randomUUID();
        userId = UUID.randomUUID();

        projet = new Projet();
        projet.setId(projetId);
        projet.setNom("P");

        user = new Utilisateur();
        user.setId(userId);
        user.setNomUtilisateur("alice");
        user.setEmail("alice@example.com");
    }

    @Nested
    @DisplayName("requireParticipant")
    class RequireParticipantTests {

        @Test
        void ok_when_project_and_user_exist_and_participation_exists() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepository.findById(userId)).thenReturn(Optional.of(user));
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.of(new Participation()));

            assertDoesNotThrow(() -> service.requireParticipant(projetId, userId));

            InOrder inOrder = inOrder(projetRepository, utilisateurRepository, participationRepository);
            inOrder.verify(projetRepository).findById(projetId);
            inOrder.verify(utilisateurRepository).findById(userId);
            inOrder.verify(participationRepository).findById(pid);
            inOrder.verifyNoMoreInteractions();
        }

        @Test
        void not_found_when_project_absent() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.requireParticipant(projetId, userId));

            verify(projetRepository).findById(projetId);
            verifyNoInteractions(utilisateurRepository, participationRepository);
        }

        @Test
        void not_found_when_user_absent() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepository.findById(userId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.requireParticipant(projetId, userId));

            verify(utilisateurRepository).findById(userId);
            verifyNoInteractions(participationRepository);
        }

        @Test
        void forbidden_when_not_participant() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepository.findById(userId)).thenReturn(Optional.of(user));
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.empty());

            assertThrows(ForbiddenException.class, () -> service.requireParticipant(projetId, userId));
        }
    }

    @Nested
    @DisplayName("requireRole")
    class RequireRoleTests {

        @Test
        void ok_when_role_allowed_single() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepository.findById(userId)).thenReturn(Optional.of(user));
            Participation p = new Participation();
            p.setRole(Role.membre);
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.of(p));

            assertDoesNotThrow(() -> service.requireRole(projetId, userId, Role.membre));

            verify(participationRepository).findById(pid);
        }

        @Test
        void ok_when_role_allowed_among_many() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepository.findById(userId)).thenReturn(Optional.of(user));
            Participation p = new Participation();
            p.setRole(Role.observateur);
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.of(p));

            assertDoesNotThrow(() -> service.requireRole(projetId, userId, Role.membre, Role.observateur));

            verify(participationRepository).findById(pid);
        }

        @Test
        void forbidden_when_not_participant() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepository.findById(userId)).thenReturn(Optional.of(user));
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.empty());

            assertThrows(ForbiddenException.class, () -> service.requireRole(projetId, userId, Role.membre));
        }

        @Test
        void forbidden_when_role_not_allowed() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepository.findById(userId)).thenReturn(Optional.of(user));
            Participation p = new Participation();
            p.setRole(Role.membre);
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.of(p));

            assertThrows(ForbiddenException.class, () -> service.requireRole(projetId, userId, Role.administrateur));
        }

        @Test
        void not_found_when_project_absent() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.requireRole(projetId, userId, Role.membre));

            verifyNoInteractions(utilisateurRepository, participationRepository);
        }

        @Test
        void not_found_when_user_absent() {
            when(projetRepository.findById(projetId)).thenReturn(Optional.of(projet));
            when(utilisateurRepository.findById(userId)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> service.requireRole(projetId, userId, Role.membre));

            verifyNoInteractions(participationRepository);
        }
    }

    @Nested
    @DisplayName("isParticipant")
    class IsParticipantTests {

        @Test
        void returns_true_when_present() {
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.of(new Participation()));

            assertTrue(service.isParticipant(projetId, userId));
        }

        @Test
        void returns_false_when_absent() {
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.empty());

            assertFalse(service.isParticipant(projetId, userId));
        }
    }

    @Nested
    @DisplayName("getRole")
    class GetRoleTests {

        @Test
        void returns_role_when_present() {
            Participation p = new Participation();
            p.setRole(Role.membre);
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.of(p));

            assertEquals(Role.membre, service.getRole(projetId, userId));
        }

        @Test
        void throws_forbidden_when_absent() {
            ParticipationId pid = new ParticipationId(userId, projetId);
            when(participationRepository.findById(pid)).thenReturn(Optional.empty());

            assertThrows(ForbiddenException.class, () -> service.getRole(projetId, userId));
        }
    }
}
