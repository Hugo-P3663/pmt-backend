package com.pmt.backend.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pmt.backend.exception.GlobalExceptionHandler;
import com.pmt.backend.exception.NotFoundException;
import com.pmt.backend.model.Utilisateur;
import com.pmt.backend.service.UtilisateurService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UtilisateurController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class UtilisateurControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private ObjectMapper objectMapper;

    @MockitoBean
    private UtilisateurService service;

    private Utilisateur buildUser(UUID id, String username, String email) {
        Utilisateur u = new Utilisateur();
        u.setId(id);
        u.setNomUtilisateur(username);
        u.setEmail(email);
        u.setMotDePasseHash("x");
        return u;
    }

    @Test
    @DisplayName("GET /api/utilisateurs — 200 OK liste")
    void listAll_ok() throws Exception {
        Utilisateur u1 = buildUser(UUID.randomUUID(), "alice", "alice@example.com");
        Utilisateur u2 = buildUser(UUID.randomUUID(), "bob", "bob@example.com");
        when(service.listAll()).thenReturn(List.of(u1, u2));

        mockMvc.perform(get("/api/utilisateurs")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nomUtilisateur").value("alice"))
                .andExpect(jsonPath("$[1].email").value("bob@example.com"));
    }

    @Test
    @DisplayName("GET /api/utilisateurs/{id} — 200 OK")
    void get_ok() throws Exception {
        UUID id = UUID.randomUUID();
        Utilisateur u = buildUser(id, "alice", "alice@example.com");
        when(service.get(id)).thenReturn(u);

        mockMvc.perform(get("/api/utilisateurs/{id}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nomUtilisateur").value("alice"));
    }

    @Test
    @DisplayName("GET /api/utilisateurs/{id} — 404 Not Found")
    void get_not_found() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.get(id)).thenThrow(new NotFoundException("Utilisateur introuvable"));

        mockMvc.perform(get("/api/utilisateurs/{id}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    @DisplayName("POST /api/utilisateurs — 200 OK (create)")
    void create_ok_200() throws Exception {
        Utilisateur input = new Utilisateur();
        input.setNomUtilisateur("alice");
        input.setEmail("alice@example.com");
        input.setMotDePasseHash("x");

        Utilisateur created = buildUser(UUID.randomUUID(), "alice", "alice@example.com");
        when(service.create(any(Utilisateur.class))).thenReturn(created);

        mockMvc.perform(post("/api/utilisateurs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.nomUtilisateur").value("alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    @DisplayName("PUT /api/utilisateurs/{id} — 200 OK (update)")
    void update_ok() throws Exception {
        UUID id = UUID.randomUUID();
        Utilisateur patch = new Utilisateur();
        patch.setNomUtilisateur("ALICE2");
        patch.setEmail("alice2@example.com");
        patch.setMotDePasseHash("y");

        Utilisateur updated = buildUser(id, "ALICE2", "alice2@example.com");
        when(service.update(eq(id), any(Utilisateur.class))).thenReturn(updated);

        mockMvc.perform(put("/api/utilisateurs/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nomUtilisateur").value("ALICE2"))
                .andExpect(jsonPath("$.email").value("alice2@example.com"));
    }

    @Test
    @DisplayName("DELETE /api/utilisateurs/{id} — 204 No Content")
    void delete_no_content() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/utilisateurs/{id}", id))
                .andExpect(status().isNoContent());
    }
}
