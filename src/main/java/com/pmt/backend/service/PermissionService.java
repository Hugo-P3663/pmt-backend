package com.pmt.backend.service;

import com.pmt.backend.model.Role;

import java.util.UUID;

public interface PermissionService {
    void requireParticipant(UUID projetId, UUID actorId);
    void requireRole(UUID projetId, UUID actorId, Role... allowed);
    boolean isParticipant(UUID projetId, UUID userId);
    Role getRole(UUID projetId, UUID userId);
}