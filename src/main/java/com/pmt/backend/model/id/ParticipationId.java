package com.pmt.backend.model.id;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Clé primaire composite pour l'entité {@code Participation},
 * composée de l'identifiant de l'utilisateur et de l'identifiant du projet.
 */
@Embeddable
public class ParticipationId implements Serializable {

    /**
     * Identifiant de l'utilisateur participant au projet.
     */
    private UUID utilisateurId;

    /**
     * Identifiant du projet auquel l'utilisateur participe.
     */
    private UUID projetId;

    public ParticipationId() {}

    public ParticipationId(UUID utilisateurId, UUID projetId) {
        this.utilisateurId = utilisateurId;
        this.projetId = projetId;
    }

    public UUID getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(UUID utilisateurId) { this.utilisateurId = utilisateurId; }

    public UUID getProjetId() { return projetId; }
    public void setProjetId(UUID projetId) { this.projetId = projetId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ParticipationId that)) return false;
        return Objects.equals(utilisateurId, that.utilisateurId) &&
                Objects.equals(projetId, that.projetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(utilisateurId, projetId);
    }
}
