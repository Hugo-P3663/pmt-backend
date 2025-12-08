package com.pmt.backend.model.id;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Clé primaire composite pour l'entité {@code TacheAssignee},
 * composée de l'identifiant de la tâche et de l'identifiant de l'utilisateur assigné.
 */
@Embeddable
public class TacheAssigneeId implements Serializable {

    /**
     * Identifiant de la tâche.
     */
    private UUID tacheId;

    /**
     * Identifiant de l'utilisateur assigné à la tâche.
     */
    private UUID utilisateurId;

    public TacheAssigneeId() {}

    public TacheAssigneeId(UUID tacheId, UUID utilisateurId) {
        this.tacheId = tacheId;
        this.utilisateurId = utilisateurId;
    }

    public UUID getTacheId() { return tacheId; }
    public void setTacheId(UUID tacheId) { this.tacheId = tacheId; }

    public UUID getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(UUID utilisateurId) { this.utilisateurId = utilisateurId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TacheAssigneeId that)) return false;
        return Objects.equals(tacheId, that.tacheId) &&
                Objects.equals(utilisateurId, that.utilisateurId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tacheId, utilisateurId);
    }
}
