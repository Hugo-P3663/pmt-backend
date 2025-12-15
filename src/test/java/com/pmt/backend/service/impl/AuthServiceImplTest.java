package com.pmt.backend.service.impl;

import com.pmt.backend.exception.ConflictException;
import com.pmt.backend.exception.ForbiddenException;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.dto.AuthResponse;
import com.pmt.backend.model.dto.LoginRequest;
import com.pmt.backend.model.dto.RegisterRequest;
import com.pmt.backend.repo.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    private Utilisateur utilisateur;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        utilisateur = new Utilisateur();
        utilisateur.setId(userId);
        utilisateur.setNomUtilisateur("john");
        utilisateur.setEmail("john@example.com");
        utilisateur.setCreeLe(OffsetDateTime.now());
        utilisateur.setMajLe(OffsetDateTime.now());
    }

    @Nested
    @DisplayName("login()")
    class LoginTests {

        @ParameterizedTest(name = "bcrypt prefix {0} ok")
        @ValueSource(strings = {"$2a$", "$2b$", "$2y$"})
        void login_ok_with_bcrypt_variants(String prefix) {
            String raw = "secret";
            String bcryptHash = prefix + "10$ABCDEFGHIJKLMNOPQRSTUVWX.YZabcdefghijklmnopqrstuv";
            utilisateur.setMotDePasseHash(bcryptHash);
            LoginRequest req = new LoginRequest(utilisateur.getEmail(), raw);

            when(utilisateurRepository.findByEmailIgnoreCase("john@example.com"))
                    .thenReturn(Optional.of(utilisateur));
            when(passwordEncoder.matches(raw, bcryptHash)).thenReturn(true);

            AuthResponse resp = authService.login(req);

            assertAll("response",
                    () -> assertNotNull(resp),
                    () -> assertEquals(userId, resp.id()),
                    () -> assertEquals("john", resp.nomUtilisateur()),
                    () -> assertEquals("john@example.com", resp.email())
            );

            verify(utilisateurRepository, times(1)).findByEmailIgnoreCase("john@example.com");
            verify(passwordEncoder, times(1)).matches(raw, bcryptHash);
            verifyNoMoreInteractions(utilisateurRepository, passwordEncoder);
        }

        @Test
        void login_forbidden_when_bcrypt_mismatch() {
            String raw = "wrong";
            String bcryptHash = "$2b$12$ABCDEFGHIJKLMNOPQRSTUVWX.YZabcdefghijklmnopqrstuv";
            utilisateur.setMotDePasseHash(bcryptHash);
            LoginRequest req = new LoginRequest(utilisateur.getEmail(), raw);

            when(utilisateurRepository.findByEmailIgnoreCase("john@example.com"))
                    .thenReturn(Optional.of(utilisateur));
            when(passwordEncoder.matches(raw, bcryptHash)).thenReturn(false);

            ForbiddenException ex = assertThrows(ForbiddenException.class, () -> authService.login(req));
            assertTrue(ex.getMessage().toLowerCase().contains("identifiants"));

            verify(utilisateurRepository, times(1)).findByEmailIgnoreCase("john@example.com");
            verify(passwordEncoder, times(1)).matches(raw, bcryptHash);
            verifyNoMoreInteractions(utilisateurRepository, passwordEncoder);
        }

        @Test
        void login_ok_with_plain_text_stored_password() {
            String raw = "secret";
            utilisateur.setMotDePasseHash(raw);
            LoginRequest req = new LoginRequest(utilisateur.getEmail(), raw);

            when(utilisateurRepository.findByEmailIgnoreCase("john@example.com"))
                    .thenReturn(Optional.of(utilisateur));

            AuthResponse resp = authService.login(req);

            assertAll("response",
                    () -> assertNotNull(resp),
                    () -> assertEquals(userId, resp.id()),
                    () -> assertEquals("john", resp.nomUtilisateur()),
                    () -> assertEquals("john@example.com", resp.email())
            );

            verify(utilisateurRepository, times(1)).findByEmailIgnoreCase("john@example.com");
            verifyNoMoreInteractions(utilisateurRepository, passwordEncoder);
        }

        @Test
        void login_forbidden_with_plain_text_mismatch() {
            utilisateur.setMotDePasseHash("secret");
            LoginRequest req = new LoginRequest(utilisateur.getEmail(), "wrong");

            when(utilisateurRepository.findByEmailIgnoreCase("john@example.com"))
                    .thenReturn(Optional.of(utilisateur));

            assertThrows(ForbiddenException.class, () -> authService.login(req));

            verify(utilisateurRepository, times(1)).findByEmailIgnoreCase("john@example.com");
            verifyNoMoreInteractions(utilisateurRepository, passwordEncoder);
        }

        @Test
        void login_not_found_when_user_absent() {
            LoginRequest req = new LoginRequest("absent@example.com", "any");

            when(utilisateurRepository.findByEmailIgnoreCase("absent@example.com"))
                    .thenReturn(Optional.empty());

            NotFoundException ex = assertThrows(NotFoundException.class, () -> authService.login(req));
            assertTrue(ex.getMessage().contains("absent@example.com"));

            verify(utilisateurRepository, times(1)).findByEmailIgnoreCase("absent@example.com");
            verifyNoMoreInteractions(utilisateurRepository, passwordEncoder);
        }

        @ParameterizedTest(name = "stored password null/empty => forbidden")
        @NullAndEmptySource
        void login_forbidden_when_stored_password_null_or_empty(String stored) {
            utilisateur.setMotDePasseHash(stored);
            LoginRequest req = new LoginRequest(utilisateur.getEmail(), "whatever");

            when(utilisateurRepository.findByEmailIgnoreCase("john@example.com"))
                    .thenReturn(Optional.of(utilisateur));

            assertThrows(ForbiddenException.class, () -> authService.login(req));

            verify(utilisateurRepository, times(1)).findByEmailIgnoreCase("john@example.com");
            verifyNoMoreInteractions(utilisateurRepository, passwordEncoder);
        }
    }

    @Nested
    @DisplayName("register()")
    class RegisterTests {

        @Test
        void register_conflict_when_email_exists() {
            RegisterRequest req = new RegisterRequest("johnny", "john@example.com", "secret");

            when(utilisateurRepository.existsByEmailIgnoreCase("john@example.com")).thenReturn(true);

            assertThrows(ConflictException.class, () -> authService.register(req));

            verify(utilisateurRepository, times(1)).existsByEmailIgnoreCase("john@example.com");
            verify(utilisateurRepository, never()).existsByNomUtilisateurIgnoreCase(anyString());
            verify(utilisateurRepository, never()).save(any());
            verifyNoInteractions(passwordEncoder);
            verifyNoMoreInteractions(utilisateurRepository);
        }

        @Test
        void register_conflict_when_username_exists() {
            RegisterRequest req = new RegisterRequest("john", "new@example.com", "secret");

            when(utilisateurRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);
            when(utilisateurRepository.existsByNomUtilisateurIgnoreCase("john")).thenReturn(true);

            assertThrows(ConflictException.class, () -> authService.register(req));

            verify(utilisateurRepository, times(1)).existsByEmailIgnoreCase("new@example.com");
            verify(utilisateurRepository, times(1)).existsByNomUtilisateurIgnoreCase("john");
            verify(utilisateurRepository, never()).save(any());
            verifyNoInteractions(passwordEncoder);
            verifyNoMoreInteractions(utilisateurRepository);
        }

        @Test
        void register_ok_encodes_password_and_saves() {
            RegisterRequest req = new RegisterRequest("johnny", "new@example.com", "secret");

            when(utilisateurRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);
            when(utilisateurRepository.existsByNomUtilisateurIgnoreCase("johnny")).thenReturn(false);
            when(passwordEncoder.encode("secret")).thenReturn("ENC(secret)");

            Utilisateur saved = new Utilisateur();
            UUID savedId = UUID.randomUUID();
            saved.setId(savedId);
            saved.setNomUtilisateur("johnny");
            saved.setEmail("new@example.com");
            saved.setMotDePasseHash("ENC(secret)");
            saved.setCreeLe(OffsetDateTime.now());
            saved.setMajLe(OffsetDateTime.now());

            ArgumentCaptor<Utilisateur> captor = ArgumentCaptor.forClass(Utilisateur.class);
            when(utilisateurRepository.save(any(Utilisateur.class))).thenAnswer(inv -> {
                Utilisateur toSave = inv.getArgument(0);
                saved.setNomUtilisateur(toSave.getNomUtilisateur());
                saved.setEmail(toSave.getEmail());
                saved.setMotDePasseHash(toSave.getMotDePasseHash());
                saved.setCreeLe(toSave.getCreeLe());
                saved.setMajLe(toSave.getMajLe());
                return saved;
            });

            AuthResponse resp = authService.register(req);

            assertAll("response",
                    () -> assertNotNull(resp),
                    () -> assertEquals(savedId, resp.id()),
                    () -> assertEquals("johnny", resp.nomUtilisateur()),
                    () -> assertEquals("new@example.com", resp.email())
            );

            verify(utilisateurRepository, times(1)).existsByEmailIgnoreCase("new@example.com");
            verify(utilisateurRepository, times(1)).existsByNomUtilisateurIgnoreCase("johnny");
            verify(passwordEncoder, times(1)).encode("secret");
            verify(utilisateurRepository, times(1)).save(captor.capture());

            Utilisateur toPersist = captor.getValue();
            assertAll("entity-to-persist",
                    () -> assertEquals("johnny", toPersist.getNomUtilisateur()),
                    () -> assertEquals("new@example.com", toPersist.getEmail()),
                    () -> assertEquals("ENC(secret)", toPersist.getMotDePasseHash()),
                    () -> assertNotNull(toPersist.getCreeLe()),
                    () -> assertNotNull(toPersist.getMajLe())
            );

            verifyNoMoreInteractions(utilisateurRepository, passwordEncoder);
        }
    }
}
