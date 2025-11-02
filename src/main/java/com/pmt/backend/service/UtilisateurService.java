package com.pmt.backend.service;

import com.pmt.backend.model.Utilisateur;

import java.util.List;
import java.util.UUID;

public interface UtilisateurService {
    List<Utilisateur> listAll();
    Utilisateur get(UUID id);
    Utilisateur getByEmail(String email);
    Utilisateur create(Utilisateur u);
    Utilisateur update(UUID id, Utilisateur u);
    void delete(UUID id);
}
