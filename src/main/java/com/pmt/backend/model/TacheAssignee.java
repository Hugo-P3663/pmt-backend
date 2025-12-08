package com.pmt.backend.model;

import com.pmt.backend.model.id.TacheAssigneeId;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

/**
 * Association entre une tâche et un utilisateur à qui elle est assignée.
 */
@Entity
@Table(name = "tache_assignee")
@Schema(
        name = "TacheAssignee",
        description = "Lien indiquant qu'un utilisateur est assigné à une tâche donnée."
)
public class TacheAssignee {

    @EmbeddedId
    @Schema(
            description = "Clé composite (tâche + utilisateur) identifiant l'assignation."
    )
    private TacheAssigneeId id;

    @ManyToOne(optional = false)
    @MapsId("tacheId")
    @JoinColumn(
            name = "tache_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "tache_assignee_tache_id_fkey")
    )
    @Schema(
            description = "Tâche concernée par l'assignation."
    )
    private Tache tache;

    @ManyToOne(optional = false)
    @MapsId("utilisateurId")
    @JoinColumn(
            name = "utilisateur_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "tache_assignee_utilisateur_id_fkey")
    )
    @Schema(
            description = "Utilisateur assigné à la tâche."
    )
    private Utilisateur utilisateur;

    @Column(name = "assigne_le", nullable = false)
    @Schema(
            description = "Date/heure à laquelle la tâche a été assignée à cet utilisateur (ISO 8601).",
            example = "2025-01-10T11:23:45Z"
    )
    private OffsetDateTime assigneLe;

    public TacheAssigneeId getId() { return id; }
    public void setId(TacheAssigneeId id) { this.id = id; }
    public Tache getTache() { return tache; }
    public void setTache(Tache tache) { this.tache = tache; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public OffsetDateTime getAssigneLe() { return assigneLe; }
    public void setAssigneLe(OffsetDateTime assigneLe) { this.assigneLe = assigneLe; }
}
