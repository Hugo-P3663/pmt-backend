package com.pmt.backend.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pmt.backend.exception.GlobalExceptionHandler;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.HistoriqueDeTache;
import com.pmt.backend.model.Projet;
import com.pmt.backend.model.Tache;
import com.pmt.backend.service.HistoriqueDeTacheService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = HistoriqueDeTacheController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class HistoriqueDeTacheControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private ObjectMapper objectMapper;

    @MockitoBean
    private HistoriqueDeTacheService service;

    @Test
    @DisplayName("GET /api/historiques/taches/{tacheId} — 200 OK, JSON array")
    void listByTache_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID projetId = UUID.randomUUID();
        UUID tacheId = UUID.randomUUID();

        Projet p = new Projet();
        p.setId(projetId);
        Tache t = new Tache();
        t.setId(tacheId);
        t.setProjet(p);

        HistoriqueDeTache h1 = new HistoriqueDeTache();
        h1.setId(1L);
        h1.setTache(t);
        h1.setTypeChangement("modification");
        h1.setAncienneValeur("titre=A");
        h1.setNouvelleValeur("titre=B");
        h1.setCreeLe(OffsetDateTime.parse("2025-01-01T10:00:00Z"));

        HistoriqueDeTache h2 = new HistoriqueDeTache();
        h2.setId(2L);
        h2.setTache(t);
        h2.setTypeChangement("assignation");
        h2.setAncienneValeur(null);
        h2.setNouvelleValeur(actorId.toString());
        h2.setCreeLe(OffsetDateTime.parse("2025-01-02T12:00:00Z"));

        when(service.listByTache(any(), any())).thenReturn(List.of(h2, h1));

        mockMvc.perform(get("/api/historiques/taches/{tacheId}", tacheId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].typeChangement").value("assignation"))
                .andExpect(jsonPath("$[0].nouvelleValeur").value(actorId.toString()))
                .andExpect(jsonPath("$[1].typeChangement").value("modification"))
                .andExpect(jsonPath("$[1].ancienneValeur").value("titre=A"));
    }

    @Test
    @DisplayName("GET /api/historiques/taches/{tacheId} — 404 Not Found")
    void listByTache_not_found() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID tacheId = UUID.randomUUID();

        when(service.listByTache(any(), any()))
                .thenThrow(new NotFoundException("Tâche introuvable"));

        mockMvc.perform(get("/api/historiques/taches/{tacheId}", tacheId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("GET /api/historiques/taches/{tacheId} — 500 si header manquant (comportement actuel)")
    void listByTache_header_missing_returns_500_current_behavior() throws Exception {
        UUID tacheId = UUID.randomUUID();

        mockMvc.perform(get("/api/historiques/taches/{tacheId}", tacheId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("GET /api/historiques/taches/{tacheId} — 500 si header invalide (UUID non parsable)")
    void listByTache_header_invalid_uuid_returns_500() throws Exception {
        UUID tacheId = UUID.randomUUID();

        mockMvc.perform(get("/api/historiques/taches/{tacheId}", tacheId)
                        .header("X-User-Id", "not-a-uuid")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }
}
