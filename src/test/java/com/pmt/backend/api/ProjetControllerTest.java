package com.pmt.backend.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pmt.backend.exception.GlobalExceptionHandler;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.service.ProjetService;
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

@WebMvcTest(controllers = ProjetController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class ProjetControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjetService service;

    private Projet buildProjet(UUID id, String nom, String adminEmail) {
        Utilisateur admin = new Utilisateur();
        admin.setId(UUID.randomUUID());
        admin.setEmail(adminEmail);
        admin.setNomUtilisateur("admin");
        Projet p = new Projet();
        p.setId(id);
        p.setNom(nom);
        p.setDescription("desc");
        p.setAdmin(admin);
        p.setDebuteLe(OffsetDateTime.parse("2025-01-01T00:00:00Z"));
        return p;
    }

    @Test
    @DisplayName("GET /api/projets — 200 OK liste")
    void listAll_ok() throws Exception {
        Projet p1 = buildProjet(UUID.randomUUID(), "P1", "a1@example.com");
        Projet p2 = buildProjet(UUID.randomUUID(), "P2", "a2@example.com");
        when(service.listAll()).thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/api/projets")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nom").value("P1"))
                .andExpect(jsonPath("$[1].nom").value("P2"));
    }

    @Test
    @DisplayName("GET /api/projets/mes — 200 OK liste de mes projets")
    void listMine_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        Projet p = buildProjet(UUID.randomUUID(), "PM", "me@example.com");
        when(service.listMine(actorId)).thenReturn(List.of(p));

        mockMvc.perform(get("/api/projets/mes")
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("PM"));
    }

    @Test
    @DisplayName("GET /api/projets/{id} — 200 OK")
    void get_ok() throws Exception {
        UUID id = UUID.randomUUID();
        Projet p = buildProjet(id, "P1", "a1@example.com");
        when(service.get(id)).thenReturn(p);

        mockMvc.perform(get("/api/projets/{id}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nom").value("P1"))
                .andExpect(jsonPath("$.admin.email").value("a1@example.com"));
    }

    @Test
    @DisplayName("GET /api/projets/{id} — 404 Not Found")
    void get_not_found() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.get(id)).thenThrow(new NotFoundException("Projet introuvable"));

        mockMvc.perform(get("/api/projets/{id}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("POST /api/projets — 201 Created")
    void create_created() throws Exception {
        UUID actorId = UUID.randomUUID();
        Projet input = new Projet();
        input.setNom("Nouveau");
        input.setDescription("desc");

        Projet created = buildProjet(UUID.randomUUID(), "Nouveau", "admin@example.com");
        when(service.create(eq(actorId), any(Projet.class))).thenReturn(created);

        mockMvc.perform(post("/api/projets")
                        .header("X-User-Id", actorId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.nom").value("Nouveau"))
                .andExpect(jsonPath("$.admin.email").value("admin@example.com"));
    }

    @Test
    @DisplayName("PUT /api/projets/{id} — 200 OK")
    void update_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();

        Projet patch = new Projet();
        patch.setNom("Renomme");
        patch.setDescription("desc2");

        Projet updated = buildProjet(id, "Renomme", "admin@example.com");
        when(service.update(eq(actorId), eq(id), any(Projet.class))).thenReturn(updated);

        mockMvc.perform(put("/api/projets/{id}", id)
                        .header("X-User-Id", actorId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nom").value("Renomme"));
    }

    @Test
    @DisplayName("DELETE /api/projets/{id} — 204 No Content")
    void delete_no_content() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/projets/{id}", id)
                        .header("X-User-Id", actorId.toString()))
                .andExpect(status().isNoContent());
    }
}
