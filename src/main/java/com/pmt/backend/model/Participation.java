package com.pmt.backend.model;

import com.pmt.backend.model.id.ParticipationId;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

/**
 * Représente la participation d’un utilisateur à un projet avec un rôle donné.
 */
@Entity
@Table(name = "participation")
@Schema(
        name = "Participation",
        description = "Lien entre un utilisateur et un projet, incluant son rôle et la date de rejoint."
)
public class Participation {

    @EmbeddedId
    @Schema(
            description = "Clé composite (utilisateur + projet) identifiant la participation."
    )
    private ParticipationId id;

    @ManyToOne(optional = false)
    @MapsId("utilisateurId")
    @JoinColumn(
            name = "utilisateur_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "participation_utilisateur_id_fkey")
    )
    @Schema(
            description = "Utilisateur participant au projet."
    )
    private Utilisateur utilisateur;

    @ManyToOne(optional = false)
    @MapsId("projetId")
    @JoinColumn(
            name = "projet_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "participation_projet_id_fkey")
    )
    @Schema(
            description = "Projet auquel l'utilisateur participe."
    )
    private Projet projet;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 32)
    @Schema(
            description = "Rôle de l'utilisateur sur ce projet.",
            example = "membre"
    )
    private Role role;

    @Column(name = "rejoint_le", nullable = false)
    @Schema(
            description = "Horodatage à laquelle l'utilisateur a rejoint le projet (ISO 8601).",
            example = "2025-01-08T14:30:00Z"
    )
    private OffsetDateTime rejointLe;

    public ParticipationId getId() { return id; }
    public void setId(ParticipationId id) { this.id = id; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public Projet getProjet() { return projet; }
    public void setProjet(Projet projet) { this.projet = projet; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public OffsetDateTime getRejointLe() { return rejointLe; }
    public void setRejointLe(OffsetDateTime rejointLe) { this.rejointLe = rejointLe; }
}
