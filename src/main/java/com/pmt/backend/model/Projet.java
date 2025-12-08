package com.pmt.backend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Projet géré par un administrateur, avec dates de création et de mise à jour.
 */
@Entity
@Table(
        name = "projet",
        // Un même admin ne peut pas avoir deux projets avec le même nom
        uniqueConstraints = @UniqueConstraint(name = "uq_projet_admin_nom", columnNames = {"admin_id","nom"})
)
@Schema(
        name = "Projet",
        description = "Projet de gestion de tâches, administré par un utilisateur et associé à plusieurs participants."
)
public class Projet {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "uuid")
    @Schema(
            description = "Identifiant unique du projet.",
            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
    )
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(
            name = "admin_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "projet_admin_id_fkey")
    )
    @Schema(
            description = "Utilisateur administrateur du projet (peut gérer les membres et les paramètres du projet)."
    )
    private Utilisateur admin;

    @Column(name = "nom", length = 140, nullable = false)
    @Schema(
            description = "Nom du projet (unique par administrateur).",
            example = "Refonte du site vitrine"
    )
    private String nom;

    @Column(name = "description")
    @Schema(
            description = "Description optionnelle du projet.",
            example = "Projet de migration vers une nouvelle stack front-end."
    )
    private String description;

    @Column(name = "debute_le")
    @Schema(
            description = "Date de début prévue ou réelle du projet, au format ISO 8601.",
            example = "2025-02-01T09:00:00Z"
    )
    private OffsetDateTime debuteLe;

    @CreationTimestamp
    @Column(name = "cree_le", nullable = false)
    @Schema(
            description = "Horodatage de création du projet, au format ISO 8601.",
            example = "2025-01-10T11:23:45Z"
    )
    private OffsetDateTime creeLe;

    @UpdateTimestamp
    @Column(name = "maj_le", nullable = false)
    @Schema(
            description = "Horodatage de dernière mise à jour du projet, au format ISO 8601.",
            example = "2025-01-15T17:05:00Z"
    )
    private OffsetDateTime majLe;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Utilisateur getAdmin() { return admin; }
    public void setAdmin(Utilisateur admin) { this.admin = admin; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public OffsetDateTime getDebuteLe() { return debuteLe; }
    public void setDebuteLe(OffsetDateTime debuteLe) { this.debuteLe = debuteLe; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime creeLe) { this.creeLe = creeLe; }
    public OffsetDateTime getMajLe() { return majLe; }
    public void setMajLe(OffsetDateTime majLe) { this.majLe = majLe; }
}
