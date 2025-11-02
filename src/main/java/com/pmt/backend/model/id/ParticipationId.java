package com.pmt.backend.model.id;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class ParticipationId implements Serializable {
    private UUID utilisateurId;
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
