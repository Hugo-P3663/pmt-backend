package com.pmt.backend.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pmt.backend.exception.GlobalExceptionHandler;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Participation;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Role;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.model.id.ParticipationId;
import com.pmt.backend.service.ParticipationService;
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

@WebMvcTest(controllers = ParticipationController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class ParticipationControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private ObjectMapper objectMapper;

    @MockitoBean
    private ParticipationService service;

    private Participation buildParticipation(UUID userId, UUID projetId, Role role) {
        Utilisateur u = new Utilisateur();
        u.setId(userId);
        u.setNomUtilisateur("alice");
        u.setEmail("alice@example.com");

        Projet p = new Projet();
        p.setId(projetId);
        p.setNom("Projet A");

        Participation part = new Participation();
        part.setId(new ParticipationId(userId, projetId));
        part.setUtilisateur(u);
        part.setProjet(p);
        part.setRole(role);
        part.setRejointLe(OffsetDateTime.parse("2025-01-01T10:00:00Z"));
        return part;
    }

    @Test
    @DisplayName("GET /api/participations/projets/{projetId} — 200 OK liste")
    void listByProjet_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();

        Participation p1 = buildParticipation(UUID.randomUUID(), projetId, Role.membre);
        Participation p2 = buildParticipation(UUID.randomUUID(), projetId, Role.observateur);

        when(service.listByProjet(actorId, projetId)).thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/api/participations/projets/{projetId}", projetId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].role").value("membre"))
                .andExpect(jsonPath("$[1].role").value("observateur"));
    }

    @Test
    @DisplayName("GET /api/participations/utilisateurs/{utilisateurId} — 200 OK liste")
    void listByUtilisateur_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID utilisateurId = actorId;

        Participation p1 = buildParticipation(utilisateurId, UUID.randomUUID(), Role.membre);

        when(service.listByUtilisateur(actorId, utilisateurId)).thenReturn(List.of(p1));

        mockMvc.perform(get("/api/participations/utilisateurs/{utilisateurId}", utilisateurId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].utilisateur.id").value(utilisateurId.toString()));
    }

    @Test
    @DisplayName("GET /api/participations/projets/{projetId} — 404 via NotFoundException")
    void listByProjet_not_found() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();

        when(service.listByProjet(actorId, projetId))
                .thenThrow(new NotFoundException("Projet introuvable"));

        mockMvc.perform(get("/api/participations/projets/{projetId}", projetId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("POST /api/participations/projets/{projetId}/utilisateurs/{utilisateurId}?role= — 200 OK")
    void add_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();
        UUID utilisateurId = UUID.randomUUID();

        Participation created = buildParticipation(utilisateurId, projetId, Role.membre);

        when(service.add(actorId, projetId, utilisateurId, "membre")).thenReturn(created);

        mockMvc.perform(post("/api/participations/projets/{projetId}/utilisateurs/{utilisateurId}", projetId, utilisateurId)
                        .header("X-User-Id", actorId.toString())
                        .param("role", "membre")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id.utilisateurId").value(utilisateurId.toString()))
                .andExpect(jsonPath("$.id.projetId").value(projetId.toString()))
                .andExpect(jsonPath("$.role").value("membre"));
    }

    @Test
    @DisplayName("PATCH /api/participations/projets/{projetId}/utilisateurs/{utilisateurId}/role — 200 OK")
    void changeRole_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();
        UUID utilisateurId = UUID.randomUUID();

        Participation updated = buildParticipation(utilisateurId, projetId, Role.administrateur);

        when(service.changeRole(actorId, projetId, utilisateurId, "administrateur")).thenReturn(updated);

        mockMvc.perform(patch("/api/participations/projets/{projetId}/utilisateurs/{utilisateurId}/role", projetId, utilisateurId)
                        .header("X-User-Id", actorId.toString())
                        .param("role", "administrateur")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("administrateur"));
    }

    @Test
    @DisplayName("DELETE /api/participations/projets/{projetId}/utilisateurs/{utilisateurId} — 204 No Content")
    void remove_no_content() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();
        UUID utilisateurId = UUID.randomUUID();

        mockMvc.perform(delete("/api/participations/projets/{projetId}/utilisateurs/{utilisateurId}", projetId, utilisateurId)
                        .header("X-User-Id", actorId.toString()))
                .andExpect(status().isNoContent());
    }
}
