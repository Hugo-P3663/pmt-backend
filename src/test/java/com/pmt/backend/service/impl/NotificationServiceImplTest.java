package com.pmt.backend.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;

import java.lang.reflect.Field;
import java.text.Normalizer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
class NotificationServiceImplTest {

    private JavaMailSender mailSender;
    private NotificationServiceImpl service;

    @BeforeEach
    void setup() {
        mailSender = mock(JavaMailSender.class);
        service = new NotificationServiceImpl(mailSender);
        setField(service, "appFrom", "");
        setField(service, "smtpUser", "");
        setField(service, "frontBaseUrl", "https://front.example");
        setField(service, "mailDisabled", false);
    }

    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String normalize(String s) {
        if (s == null) return null;
        String n = Normalizer.normalize(s, Normalizer.Form.NFKD)
                .replace('\u2019', '\'')
                .replace('\u2014', '-')
                .replace('\u2013', '-')
                .replace('\u00A0', ' ');
        return n.replaceAll("\\p{M}", "");
    }

    @Test
    @DisplayName("effectiveFrom — priorité appFrom > smtpUser > défaut")
    void effectiveFrom_priority() {
        setField(service, "appFrom", "");
        setField(service, "smtpUser", "");
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);

        service.sendEmailFrom(null, "to@x.com", "subj", "txt");
        verify(mailSender).send(captor.capture());
        assertEquals("no-reply@pmt.local", captor.getValue().getFrom());

        reset(mailSender);
        setField(service, "smtpUser", "smtp@example.com");
        service.sendEmailFrom(null, "to@x.com", "subj", "txt");
        verify(mailSender).send(captor.capture());
        assertEquals("smtp@example.com", captor.getValue().getFrom());

        reset(mailSender);
        setField(service, "appFrom", "appfrom@example.com");
        setField(service, "smtpUser", "smtp@example.com");
        service.sendEmailFrom(null, "to@x.com", "subj", "txt");
        verify(mailSender).send(captor.capture());
        assertEquals("appfrom@example.com", captor.getValue().getFrom());
    }

    @Test
    @DisplayName("sendEmailFrom — ignore si destinataire manquant (null/vide/blanc)")
    void sendEmailFrom_ignores_missing_to() {
        service.sendEmailFrom(null, null, "s", "t");
        service.sendEmailFrom(null, "", "s", "t");
        service.sendEmailFrom(null, "   ", "s", "t");
        verifyNoInteractions(mailSender);
    }

    @Test
    @DisplayName("sendEmailFrom — mode no-mail si mailDisabled=true")
    void sendEmailFrom_no_mail_when_disabled() {
        setField(service, "mailDisabled", true);
        service.sendEmailFrom("actor@x.com", "to@x.com", "subj", "txt");
        verifyNoInteractions(mailSender);
    }

    @Test
    @DisplayName("sendEmailFrom — mode no-mail si mailSender == null")
    void sendEmailFrom_no_mail_when_sender_is_null() {
        NotificationServiceImpl s2 = new NotificationServiceImpl(null);
        setField(s2, "appFrom", "from@x.com");
        setField(s2, "smtpUser", "");
        setField(s2, "frontBaseUrl", "https://front.example");
        setField(s2, "mailDisabled", false);

        s2.sendEmailFrom("actor@x.com", "to@x.com", "subj", "txt");
    }

    @Test
    @DisplayName("sendEmailFrom — envoi OK avec reply-to si actorEmail non vide")
    void sendEmailFrom_sends_with_replyTo() {
        setField(service, "appFrom", "from@x.com");
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);

        service.sendEmailFrom("actor@x.com", "to@x.com", "Subject", "Body");

        verify(mailSender, times(1)).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();
        assertArrayEquals(new String[]{"to@x.com"}, msg.getTo());
        assertEquals("Subject", msg.getSubject());
        assertEquals("Body", msg.getText());
        assertEquals("from@x.com", msg.getFrom());
        assertEquals("actor@x.com", msg.getReplyTo());
    }

    @Test
    @DisplayName("sendEmailFrom — envoi OK sans reply-to si actorEmail vide")
    void sendEmailFrom_sends_without_replyTo_when_actor_missing() {
        setField(service, "appFrom", "from@x.com");
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);

        service.sendEmailFrom("", "to@x.com", "Subject", "Body");

        verify(mailSender, times(1)).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();
        assertNull(msg.getReplyTo());
    }

    @Test
    @DisplayName("sendEmailFrom — log erreur si mailSender.send lève une exception (pas d’exception propagée)")
    void sendEmailFrom_handles_send_exception() {
        doThrow(new RuntimeException("SMTP down")).when(mailSender).send(any(SimpleMailMessage.class));
        service.sendEmailFrom("actor@x.com", "to@x.com", "s", "t");
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("sendTaskAssigned — construit le message et délègue à sendEmailFrom")
    void sendTaskAssigned_delegates() {
        setField(service, "appFrom", "from@x.com");
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);

        service.sendTaskAssigned("actor@x.com", "assignee@x.com", "bob", "Projet Z",
                "123", "Fix bug", "EN_COURS", "2025-12-31");

        verify(mailSender).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();

        String actualSubject = normalize(msg.getSubject());
        assertTrue(actualSubject.contains("Nouvelle tache assignee")
                && actualSubject.contains("#123")
                && actualSubject.contains("Fix bug"));

        String body = normalize(msg.getText());
        assertTrue(body.contains("Projet : Projet Z"));
        assertTrue(body.contains("Statut : EN_COURS"));
        assertTrue(body.contains("Echeance : 2025-12-31") || body.contains("Écheance : 2025-12-31"));
        assertEquals("actor@x.com", msg.getReplyTo());
    }

    @Test
    @DisplayName("sendProjectInvitation — utilise frontBaseUrl et délègue à sendEmailFrom (robuste encodage)")
    void sendProjectInvitation_delegates() {
        setField(service, "frontBaseUrl", "https://front.example/app");
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);

        service.sendProjectInvitation("invitee@x.com", "Projet Demo", null);

        verify(mailSender).send(captor.capture());
        SimpleMailMessage msg = captor.getValue();

        String subj = normalize(msg.getSubject());
        String text = normalize(msg.getText());

        assertTrue(subj.contains("Invitation au projet Projet Demo"));

        assertTrue(text.contains("Projet") && text.contains("Projet Demo"));


        assertTrue(text.contains("front.example/app"));
        assertArrayEquals(new String[]{"invitee@x.com"}, msg.getTo());
    }
}
