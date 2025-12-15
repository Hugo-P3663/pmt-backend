package com.pmt.backend.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pmt.backend.exception.GlobalExceptionHandler;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.StatutTache;
import com.pmt.backend.model.Tache;
import com.pmt.backend.model.Projet;
import com.pmt.backend.service.TacheService;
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

@WebMvcTest(controllers = TacheController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class TacheControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private ObjectMapper objectMapper;

    @MockitoBean
    private TacheService service;

    private Tache buildTache(UUID id, UUID projetId, String titre, StatutTache statut) {
        Projet p = new Projet();
        p.setId(projetId);
        p.setNom("Projet T");
        Tache t = new Tache();
        t.setId(id);
        t.setProjet(p);
        t.setTitre(titre);
        t.setDescription("desc");
        t.setPriorite("P1");
        t.setEcheanceLe(OffsetDateTime.parse("2025-01-01T00:00:00Z"));
        t.setStatut(statut);
        return t;
    }

    @Test
    @DisplayName("GET /api/taches — 200 OK liste")
    void listAll_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        Tache t1 = buildTache(UUID.randomUUID(), UUID.randomUUID(), "T1", StatutTache.a_faire);
        Tache t2 = buildTache(UUID.randomUUID(), UUID.randomUUID(), "T2", StatutTache.en_cours);
        when(service.listAll(actorId)).thenReturn(List.of(t1, t2));

        mockMvc.perform(get("/api/taches")
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].titre").value("T1"))
                .andExpect(jsonPath("$[1].statut").value("en_cours"));
    }

    @Test
    @DisplayName("GET /api/taches/projets/{projetId} — 200 OK")
    void listByProjet_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();
        Tache t = buildTache(UUID.randomUUID(), projetId, "TP", StatutTache.a_faire);
        when(service.listByProjet(actorId, projetId)).thenReturn(List.of(t));

        mockMvc.perform(get("/api/taches/projets/{projetId}", projetId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projet.id").value(projetId.toString()));
    }

    @Test
    @DisplayName("GET /api/taches/projets/{projetId}/statuts/{statut} — 200 OK")
    void listByProjetAndStatut_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();
        Tache t = buildTache(UUID.randomUUID(), projetId, "TS", StatutTache.en_cours);
        when(service.listByProjetAndStatut(actorId, projetId, StatutTache.en_cours)).thenReturn(List.of(t));

        mockMvc.perform(get("/api/taches/projets/{projetId}/statuts/{statut}", projetId, "en_cours")
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].statut").value("en_cours"));
    }

    @Test
    @DisplayName("GET /api/taches/{id} — 200 OK")
    void get_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        Tache t = buildTache(id, UUID.randomUUID(), "G", StatutTache.a_faire);
        when(service.get(actorId, id)).thenReturn(t);

        mockMvc.perform(get("/api/taches/{id}", id)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.titre").value("G"));
    }

    @Test
    @DisplayName("GET /api/taches/{id} — 404 Not Found")
    void get_not_found() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        when(service.get(actorId, id)).thenThrow(new NotFoundException("Tâche introuvable"));

        mockMvc.perform(get("/api/taches/{id}", id)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("POST /api/taches — 201 Created")
    void create_created() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();
        Tache input = new Tache();
        Projet p = new Projet();
        p.setId(projetId);
        input.setProjet(p);
        input.setTitre("Nouveau");

        Tache created = buildTache(UUID.randomUUID(), projetId, "Nouveau", StatutTache.a_faire);
        when(service.create(eq(actorId), any(Tache.class))).thenReturn(created);

        mockMvc.perform(post("/api/taches")
                        .header("X-User-Id", actorId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.titre").value("Nouveau"))
                .andExpect(jsonPath("$.projet.id").value(projetId.toString()));
    }

    @Test
    @DisplayName("PUT /api/taches/{id} — 200 OK")
    void update_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        Tache patch = new Tache();
        patch.setTitre("Modif");

        Tache updated = buildTache(id, UUID.randomUUID(), "Modif", StatutTache.en_cours);
        when(service.update(eq(actorId), eq(id), any(Tache.class))).thenReturn(updated);

        mockMvc.perform(put("/api/taches/{id}", id)
                        .header("X-User-Id", actorId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.titre").value("Modif"))
                .andExpect(jsonPath("$.statut").value("en_cours"));
    }

    @Test
    @DisplayName("DELETE /api/taches/{id} — 204 No Content")
    void delete_no_content() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/taches/{id}", id)
                        .header("X-User-Id", actorId.toString()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("PATCH /api/taches/{id}/statut?statut= — 200 OK")
    void changeStatut_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        Tache changed = buildTache(id, UUID.randomUUID(), "C", StatutTache.termine);
        when(service.changeStatut(actorId, id, StatutTache.termine)).thenReturn(changed);

        mockMvc.perform(patch("/api/taches/{id}/statut", id)
                        .header("X-User-Id", actorId.toString())
                        .param("statut", "termine")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("termine"));
    }

    @Test
    @DisplayName("PATCH /api/taches/{id}/date-fin?dateFinIso8601= — 200 OK")
    void setDateFin_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        Tache changed = buildTache(id, UUID.randomUUID(), "C", StatutTache.en_cours);
        changed.setEcheanceLe(OffsetDateTime.parse("2025-11-01T00:00:00Z"));
        when(service.setDateFin(actorId, id, "2025-11-01T00:00:00Z")).thenReturn(changed);

        mockMvc.perform(patch("/api/taches/{id}/date-fin", id)
                        .header("X-User-Id", actorId.toString())
                        .param("dateFinIso8601", "2025-11-01T00:00:00Z")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.echeanceLe").value("2025-11-01T00:00:00Z"));
    }
}
