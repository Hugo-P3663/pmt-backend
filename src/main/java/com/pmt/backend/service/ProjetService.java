package com.pmt.backend.service;

import com.pmt.backend.model.Projet;

import java.util.List;
import java.util.UUID;

public interface ProjetService {
    List<Projet> listAll();
    List<Projet> listMine(UUID actorId);
    Projet get(UUID id);
    Projet create(UUID actorId, Projet p);
    Projet update(UUID actorId, UUID id, Projet p);
    void delete(UUID actorId, UUID id);
}