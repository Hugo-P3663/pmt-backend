package com.pmt.backend.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pmt.backend.exception.GlobalExceptionHandler;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.TacheAssignee;
import com.pmt.backend.model.id.TacheAssigneeId;
import com.pmt.backend.service.TacheAssigneeService;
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

@WebMvcTest(controllers = TacheAssigneeController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class TacheAssigneeControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private ObjectMapper objectMapper;

    @MockitoBean
    private TacheAssigneeService service;

    private TacheAssignee buildAssignee(UUID tacheId, UUID userId) {
        TacheAssignee ta = new TacheAssignee();
        ta.setId(new TacheAssigneeId(tacheId, userId));
        ta.setAssigneLe(OffsetDateTime.parse("2025-01-01T09:00:00Z"));
        return ta;
    }

    @Test
    @DisplayName("GET /api/taches/{tacheId}/assignees — 200 OK liste")
    void listByTache_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID tacheId = UUID.randomUUID();

        TacheAssignee a1 = buildAssignee(tacheId, UUID.randomUUID());
        TacheAssignee a2 = buildAssignee(tacheId, UUID.randomUUID());

        when(service.listByTache(actorId, tacheId)).thenReturn(List.of(a1, a2));

        mockMvc.perform(get("/api/taches/{tacheId}/assignees", tacheId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id.tacheId").value(tacheId.toString()))
                .andExpect(jsonPath("$[1].id.tacheId").value(tacheId.toString()));
    }

    @Test
    @DisplayName("GET /api/taches/{tacheId}/assignees — 404 Not Found")
    void listByTache_not_found() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID tacheId = UUID.randomUUID();

        when(service.listByTache(actorId, tacheId)).thenThrow(new NotFoundException("Tâche introuvable"));

        mockMvc.perform(get("/api/taches/{tacheId}/assignees", tacheId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("POST /api/taches/{tacheId}/assignees/{utilisateurId} — 200 OK")
    void assign_ok() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID tacheId = UUID.randomUUID();
        UUID utilisateurId = UUID.randomUUID();

        TacheAssignee saved = buildAssignee(tacheId, utilisateurId);
        when(service.assign(actorId, tacheId, utilisateurId)).thenReturn(saved);

        mockMvc.perform(post("/api/taches/{tacheId}/assignees/{utilisateurId}", tacheId, utilisateurId)
                        .header("X-User-Id", actorId.toString())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id.tacheId").value(tacheId.toString()))
                .andExpect(jsonPath("$.id.utilisateurId").value(utilisateurId.toString()));
    }

    @Test
    @DisplayName("DELETE /api/taches/{tacheId}/assignees/{utilisateurId} — 204 No Content")
    void unassign_no_content() throws Exception {
        UUID actorId = UUID.randomUUID();
        UUID tacheId = UUID.randomUUID();
        UUID utilisateurId = UUID.randomUUID();

        mockMvc.perform(delete("/api/taches/{tacheId}/assignees/{utilisateurId}", tacheId, utilisateurId)
                        .header("X-User-Id", actorId.toString()))
                .andExpect(status().isNoContent());
    }
}
