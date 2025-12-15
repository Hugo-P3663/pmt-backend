package com.pmt.backend.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pmt.backend.exception.GlobalExceptionHandler;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Invitation;
import com.pmt.backend.service.InvitationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.annotation.Resource;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = InvitationController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class InvitationControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private ObjectMapper objectMapper;

    @MockitoBean
    private InvitationService service;

    @Test
    @DisplayName("GET /api/invitations/moi — 200 OK liste des invitations")
    void listMine_ok() throws Exception {
        UUID actorId = UUID.randomUUID();

        Invitation inv = new Invitation();
        inv.setId(UUID.randomUUID());
        inv.setEmail("user@example.com");
        inv.setStatut("en_attente");
        inv.setEnvoyeLe(OffsetDateTime.parse("2025-01-01T10:00:00Z"));

        when(service.listMine(actorId)).thenReturn(List.of(inv));

        mockMvc.perform(get("/api/invitations/moi")
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("user@example.com"))
                .andExpect(jsonPath("$[0].statut").value("en_attente"));
    }

    @Test
    @DisplayName("GET /api/invitations/projets/{projetId} — 200 OK liste des invitations d’un projet")
    void listByProjet_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();

        Invitation inv = new Invitation();
        inv.setId(UUID.randomUUID());
        inv.setEmail("member@example.com");
        inv.setStatut("envoyee");
        inv.setEnvoyeLe(OffsetDateTime.parse("2025-01-02T10:00:00Z"));

        when(service.listByProjet(actorId, projetId)).thenReturn(List.of(inv));

        mockMvc.perform(get("/api/invitations/projets/{projetId}", projetId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("member@example.com"))
                .andExpect(jsonPath("$[0].statut").value("envoyee"));
    }

    @Test
    @DisplayName("GET /api/invitations/projets/{projetId} — 404 Not Found si service lève NotFound")
    void listByProjet_not_found() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();

        when(service.listByProjet(actorId, projetId))
                .thenThrow(new NotFoundException("Projet introuvable"));

        mockMvc.perform(get("/api/invitations/projets/{projetId}", projetId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("POST /api/invitations/projets/{projetId} — 200 OK (envoi invitation)")
    void send_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();

        Invitation inv = new Invitation();
        inv.setId(UUID.randomUUID());
        inv.setEmail("invitee@example.com");
        inv.setStatut("envoyee");
        inv.setEnvoyeLe(OffsetDateTime.parse("2025-01-03T10:00:00Z"));

        when(service.send(actorId, projetId, "invitee@example.com")).thenReturn(inv);

        mockMvc.perform(post("/api/invitations/projets/{projetId}", projetId)
                        .header("X-User-Id", actorId.toString())
                        .param("email", "invitee@example.com")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("invitee@example.com"))
                .andExpect(jsonPath("$.statut").value("envoyee"));
    }

    @Test
    @DisplayName("POST /api/invitations/projets/{projetId} — 500 (comportement actuel pour @RequestParam invalides)")
    void send_bad_request_validation_current_behavior_500() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();

        mockMvc.perform(post("/api/invitations/projets/{projetId}", projetId)
                        .header("X-User-Id", actorId.toString())
                        .param("email", ""))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/api/invitations/projets/{projetId}", projetId)
                        .header("X-User-Id", actorId.toString())
                        .param("email", "not-an-email"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("PATCH /api/invitations/{invitationId}/statut — 200 OK (mise à jour statut)")
    void updateStatut_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID invitationId = UUID.randomUUID();

        Invitation updated = new Invitation();
        updated.setId(invitationId);
        updated.setEmail("invitee@example.com");
        updated.setStatut("acceptee");
        updated.setReponduLe(OffsetDateTime.parse("2025-01-04T10:00:00Z"));

        when(service.updateStatut(actorId, invitationId, "acceptee")).thenReturn(updated);

        mockMvc.perform(patch("/api/invitations/{invitationId}/statut", invitationId)
                        .header("X-User-Id", actorId.toString())
                        .param("statut", "acceptee")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(invitationId.toString()))
                .andExpect(jsonPath("$.statut").value("acceptee"));
    }

    @Test
    @DisplayName("DELETE /api/invitations/{invitationId} — 204 No Content")
    void delete_no_content() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID invitationId = UUID.randomUUID();

        mockMvc.perform(delete("/api/invitations/{invitationId}", invitationId)
                        .header("X-User-Id", actorId.toString()))
                .andExpect(status().isNoContent());
    }
}
