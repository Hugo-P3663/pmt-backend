package com.pmt.backend.api;

import com.pmt.backend.model.TacheAssignee;
import com.pmt.backend.service.TacheAssigneeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assignations")
public class TacheAssigneeController {

    private final TacheAssigneeService service;

    public TacheAssigneeController(TacheAssigneeService service) {
        this.service = service;
    }

    @GetMapping("/tache/{tacheId}")
    public List<TacheAssignee> listByTache(@PathVariable UUID tacheId) {
        return service.listByTache(tacheId);
    }

    @GetMapping("/utilisateur/{utilisateurId}")
    public List<TacheAssignee> listByUtilisateur(@PathVariable UUID utilisateurId) {
        return service.listByUtilisateur(utilisateurId);
    }

    @PostMapping
    public TacheAssignee assign(@RequestParam UUID tacheId, @RequestParam UUID utilisateurId) {
        return service.assign(tacheId, utilisateurId);
    }

    @DeleteMapping
    public void unassign(@RequestParam UUID tacheId, @RequestParam UUID utilisateurId) {
        service.unassign(tacheId, utilisateurId);
    }
}
