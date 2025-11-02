package com.pmt.backend.service;

import com.pmt.backend.model.Projet;

import java.util.List;
import java.util.UUID;

public interface ProjetService {
    List<Projet> listAll();
    Projet get(UUID id);
    Projet create(Projet p);
    Projet update(UUID id, Projet p);
    void delete(UUID id);
}
