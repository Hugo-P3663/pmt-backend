package com.pmt.backend.api;

import com.pmt.backend.model.TacheAssignee;
import com.pmt.backend.service.TacheAssigneeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/taches/{tacheId}/assignees")
public class TacheAssigneeController {

    private final TacheAssigneeService service;

    public TacheAssigneeController(TacheAssigneeService service) {
        this.service = service;
    }

    @GetMapping
    public List<TacheAssignee> listByTache(@RequestHeader("X-User-Id") UUID actorId,
                                           @PathVariable UUID tacheId) {
        return service.listByTache(actorId, tacheId);
    }

    @PostMapping("/{utilisateurId}")
    public ResponseEntity<TacheAssignee> assign(@RequestHeader("X-User-Id") UUID actorId,
                                                @PathVariable UUID tacheId,
                                                @PathVariable UUID utilisateurId) {
        return ResponseEntity.ok(service.assign(actorId, tacheId, utilisateurId));
    }

    @DeleteMapping("/{utilisateurId}")
    public ResponseEntity<Void> unassign(@RequestHeader("X-User-Id") UUID actorId,
                                         @PathVariable UUID tacheId,
                                         @PathVariable UUID utilisateurId) {
        service.unassign(actorId, tacheId, utilisateurId);
        return ResponseEntity.noContent().build();
    }
}