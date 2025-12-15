package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.repo.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class UtilisateurServiceImplTest {

    @Mock private UtilisateurRepository repo;

    @InjectMocks
    private UtilisateurServiceImpl service;

    private UUID userId;
    private Utilisateur user;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = new Utilisateur();
        user.setId(userId);
        user.setNomUtilisateur("alice");
        user.setEmail("alice@example.com");
        user.setMotDePasseHash("x");
    }

    @Test
    @DisplayName("listAll — renvoie repo.findAll()")
    void listAll_returns_all() {
        when(repo.findAll()).thenReturn(List.of(new Utilisateur(), new Utilisateur()));

        List<Utilisateur> res = service.listAll();

        assertEquals(2, res.size());
        verify(repo).findAll();
        verifyNoMoreInteractions(repo);
    }

    @Nested
    @DisplayName("get")
    class GetTests {
        @Test
        void get_ok() {
            doReturn(Optional.of(user)).when(repo).findById(userId);

            Utilisateur res = service.get(userId);

            assertEquals(userId, res.getId());
            verify(repo).findById(userId);
        }

        @Test
        void get_not_found() {
            doReturn(Optional.empty()).when(repo).findById(userId);

            assertThrows(NotFoundException.class, () -> service.get(userId));
        }
    }

    @Nested
    @DisplayName("getByEmail")
    class GetByEmailTests {
        @Test
        void getByEmail_ok_normalizes_and_finds() {
            String raw = "  Alice@Example.com ";
            String normalized = "alice@example.com";
            doReturn(Optional.of(user)).when(repo).findByEmailIgnoreCase(normalized);

            Utilisateur res = service.getByEmail(raw);

            assertEquals(userId, res.getId());
            verify(repo).findByEmailIgnoreCase(normalized);
        }

        @Test
        void getByEmail_not_found() {
            String normalized = "bob@example.com";
            doReturn(Optional.empty()).when(repo).findByEmailIgnoreCase(normalized);

            assertThrows(NotFoundException.class, () -> service.getByEmail("  Bob@Example.com "));
        }
    }

    @Nested
    @DisplayName("create")
    class CreateTests {
        @Test
        void create_ok_normalizes_and_saves() {
            Utilisateur req = new Utilisateur();
            req.setNomUtilisateur("bob");
            req.setEmail("  Bob@Example.com  ");
            req.setMotDePasseHash("pwd");

            when(repo.existsByEmailIgnoreCase("bob@example.com")).thenReturn(false);
            when(repo.save(any(Utilisateur.class))).thenAnswer(a -> a.getArgument(0));

            ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);

            Utilisateur saved = service.create(req);

            assertEquals("bob@example.com", saved.getEmail());
            verify(repo).existsByEmailIgnoreCase("bob@example.com");
            verify(repo).save(captor.capture());

            Utilisateur toPersist = captor.getValue();
            assertEquals("bob@example.com", toPersist.getEmail());
            assertEquals("bob", toPersist.getNomUtilisateur());
            assertEquals("pwd", toPersist.getMotDePasseHash());
        }

        @Test
        void create_conflict_when_email_blank_or_null() {
            Utilisateur req = new Utilisateur();
            req.setEmail("   ");
            assertThrows(ConflictException.class, () -> service.create(req));

            req.setEmail(null);
            assertThrows(ConflictException.class, () -> service.create(req));

            verify(repo, never()).save(any());
        }

        @Test
        void create_conflict_when_email_exists() {
            Utilisateur req = new Utilisateur();
            req.setEmail("  Bob@Example.com  ");
            when(repo.existsByEmailIgnoreCase("bob@example.com")).thenReturn(true);

            assertThrows(ConflictException.class, () -> service.create(req));
            verify(repo, never()).save(any());
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTests {
        @Test
        void update_ok_changes_fields_and_saves() {
            doReturn(Optional.of(user)).when(repo).findById(userId);

            Utilisateur patch = new Utilisateur();
            patch.setNomUtilisateur("ALICE-2");
            patch.setEmail(" Alice2@Example.com ");
            patch.setMotDePasseHash("y");

            when(repo.existsByEmailIgnoreCase("alice2@example.com")).thenReturn(false);
            when(repo.save(any(Utilisateur.class))).thenAnswer(a -> a.getArgument(0));

            Utilisateur res = service.update(userId, patch);

            assertEquals("ALICE-2", res.getNomUtilisateur());
            assertEquals("alice2@example.com", res.getEmail());
            assertEquals("y", res.getMotDePasseHash());

            verify(repo).findById(userId);
            verify(repo).existsByEmailIgnoreCase("alice2@example.com");
            verify(repo).save(any(Utilisateur.class));
        }

        @Test
        void update_conflict_when_email_blank_or_null() {
            doReturn(Optional.of(user)).when(repo).findById(userId);

            Utilisateur patch = new Utilisateur();
            patch.setEmail("   ");
            assertThrows(ConflictException.class, () -> service.update(userId, patch));

            patch.setEmail(null);
            assertThrows(ConflictException.class, () -> service.update(userId, patch));

            verify(repo, never()).save(any());
        }

        @Test
        void update_conflict_when_email_exists_and_changed() {
            doReturn(Optional.of(user)).when(repo).findById(userId);

            Utilisateur patch = new Utilisateur();
            patch.setEmail(" new@example.com ");
            when(repo.existsByEmailIgnoreCase("new@example.com")).thenReturn(true);

            assertThrows(ConflictException.class, () -> service.update(userId, patch));
            verify(repo, never()).save(any());
        }

        @Test
        void update_ok_when_email_unchanged_case_insensitive() {
            doReturn(Optional.of(user)).when(repo).findById(userId);

            Utilisateur patch = new Utilisateur();
            patch.setNomUtilisateur("Alice3");
            patch.setEmail("ALICE@example.com");
            patch.setMotDePasseHash("z");

            when(repo.save(any(Utilisateur.class))).thenAnswer(a -> a.getArgument(0));

            Utilisateur res = service.update(userId, patch);

            assertEquals("Alice3", res.getNomUtilisateur());
            assertEquals("alice@example.com", res.getEmail());
            assertEquals("z", res.getMotDePasseHash());

            verify(repo, never()).existsByEmailIgnoreCase(anyString());
            verify(repo).save(any(Utilisateur.class));
        }

        @Test
        void update_not_found() {
            doReturn(Optional.empty()).when(repo).findById(userId);
            assertThrows(NotFoundException.class, () -> service.update(userId, new Utilisateur()));
            verify(repo, never()).save(any());
        }
    }

    @Nested
    @DisplayName("delete")
    class DeleteTests {
        @Test
        void delete_ok_deletes_after_get() {
            doReturn(Optional.of(user)).when(repo).findById(userId);

            service.delete(userId);

            InOrder inOrder = inOrder(repo);
            inOrder.verify(repo).findById(userId);
            inOrder.verify(repo).delete(user);
            inOrder.verifyNoMoreInteractions();
        }

        @Test
        void delete_not_found() {
            doReturn(Optional.empty()).when(repo).findById(userId);
            assertThrows(NotFoundException.class, () -> service.delete(userId));
            verify(repo, never()).delete(any());
        }
    }
}
