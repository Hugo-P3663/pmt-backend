package com.pmt.backend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Invitation envoyée à un utilisateur pour rejoindre un projet.
 */
@Entity
@Table(name = "invitation")
@Schema(
        name = "Invitation",
        description = "Invitation envoyée à une adresse e-mail pour rejoindre un projet donné."
)
public class Invitation {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "uuid")
    @Schema(
            description = "Identifiant unique de l'invitation.",
            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
    )
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(
            name = "projet_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "invitation_projet_id_fkey")
    )
    @Schema(
            description = "Projet concerné par l'invitation."
    )
    private Projet projet;

    @Column(name = "email", length = 255, nullable = false)
    @Schema(
            description = "Adresse e-mail du destinataire de l'invitation.",
            example = "invite@example.com"
    )
    private String email;

    @Column(name = "statut", length = 20, nullable = false)
    @Schema(
            description = "Statut de l'invitation (ex. 'envoyee', 'en_attente', 'acceptee', 'refusee', 'expiree', 'echouee').",
            example = "envoyee"
    )
    private String statut;

    @Column(name = "envoye_le", nullable = false)
    @Schema(
            description = "Horodatage de l'envoi de l'invitation, au format ISO 8601.",
            example = "2025-01-08T14:30:00Z"
    )
    private OffsetDateTime envoyeLe;

    @Column(name = "repondu_le")
    @Schema(
            description = "Horodatage de la réponse à l'invitation, au format ISO 8601 (null si aucune réponse).",
            example = "2025-01-09T09:15:00Z"
    )
    private OffsetDateTime reponduLe;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Projet getProjet() { return projet; }
    public void setProjet(Projet projet) { this.projet = projet; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public OffsetDateTime getEnvoyeLe() { return envoyeLe; }
    public void setEnvoyeLe(OffsetDateTime envoyeLe) { this.envoyeLe = envoyeLe; }
    public OffsetDateTime getReponduLe() { return reponduLe; }
    public void setReponduLe(OffsetDateTime reponduLe) { this.reponduLe = reponduLe; }
}
