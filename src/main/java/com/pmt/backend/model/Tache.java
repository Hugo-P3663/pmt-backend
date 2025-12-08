package com.pmt.backend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Tâche d’un projet, avec priorité, statut et dates clés.
 */
@Entity
@Table(
        name = "tache",
        // Index pour accélérer les recherches de tâches par projet et statut
        indexes = @Index(name = "idx_tache_projet_statut", columnList = "projet_id,statut")
)
@Schema(
        name = "Tache",
        description = "Tâche appartenant à un projet, avec titre, description, priorité, statut et échéance."
)
public class Tache {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "uuid")
    @Schema(
            description = "Identifiant unique de la tâche.",
            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
    )
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(
            name = "projet_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "tache_projet_id_fkey")
    )
    @Schema(
            description = "Projet auquel appartient la tâche."
    )
    private Projet projet;

    @Column(name = "titre", length = 140, nullable = false)
    @Schema(
            description = "Titre court de la tâche.",
            example = "Mettre à jour la page d'accueil"
    )
    private String titre;

    @Column(name = "description")
    @Schema(
            description = "Description détaillée optionnelle de la tâche.",
            example = "Refactoriser le header et ajouter une section de témoignages."
    )
    private String description;

    @Column(name = "priorite", length = 10, nullable = false)
    @Schema(
            description = "Priorité de la tâche (ex. 'basse', 'normale', 'haute').",
            example = "haute"
    )
    private String priorite;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 32)
    @Schema(
            description = "Statut actuel de la tâche.",
            example = "en_cours"
    )
    private StatutTache statut;

    @Column(name = "echeance_le")
    @Schema(
            description = "Date d’échéance de la tâche au format ISO 8601 (optionnelle).",
            example = "2025-02-10T17:00:00Z"
    )
    private OffsetDateTime echeanceLe;

    @CreationTimestamp
    @Column(name = "cree_le", nullable = false)
    @Schema(
            description = "Date/heure de création de la tâche (générée automatiquement).",
            example = "2025-01-10T11:23:45Z"
    )
    private OffsetDateTime creeLe;

    @UpdateTimestamp
    @Column(name = "maj_le", nullable = false)
    @Schema(
            description = "Date/heure de dernière mise à jour de la tâche (générée automatiquement).",
            example = "2025-01-12T09:05:00Z"
    )
    private OffsetDateTime majLe;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Projet getProjet() { return projet; }
    public void setProjet(Projet projet) { this.projet = projet; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriorite() { return priorite; }
    public void setPriorite(String priorite) { this.priorite = priorite; }
    public StatutTache getStatut() { return statut; }
    public void setStatut(StatutTache statut) { this.statut = statut; }
    public OffsetDateTime getEcheanceLe() { return echeanceLe; }
    public void setEcheanceLe(OffsetDateTime echeanceLe) { this.echeanceLe = echeanceLe; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime creeLe) { this.creeLe = creeLe; }
    public OffsetDateTime getMajLe() { return majLe; }
    public void setMajLe(OffsetDateTime majLe) { this.majLe = majLe; }
}
