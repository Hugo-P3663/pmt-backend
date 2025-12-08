package com.pmt.backend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Utilisateur de la plateforme, identifié par une adresse e-mail et un mot de passe hashé.
 */
@Entity
@Table(
        name = "utilisateur",
        // Contrainte d’unicité sur l’email pour éviter les doublons de compte
        uniqueConstraints = @UniqueConstraint(name = "uq_utilisateur_email", columnNames = "email")
)
@Schema(
        name = "Utilisateur",
        description = "Compte utilisateur de la plateforme, utilisé pour l'authentification et l'association aux projets."
)
public class Utilisateur {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "uuid")
    @Schema(
            description = "Identifiant unique de l'utilisateur.",
            example = "3fa85f64-5717-4562-b3fc-2c963f66afa6"
    )
    private UUID id;

    @Column(name = "nom_utilisateur", length = 50, nullable = false)
    @Schema(
            description = "Nom d'utilisateur affiché dans l'application.",
            example = "hugo"
    )
    private String nomUtilisateur;

    @Column(name = "email", length = 255, nullable = false)
    @Schema(
            description = "Adresse e-mail de connexion de l'utilisateur.",
            example = "hugo.pradier@example.com"
    )
    private String email;

    @Column(name = "mot_de_passe_hash", nullable = false)
    @Schema(
            description = "Mot de passe hashé de l'utilisateur. Jamais retourné tel quel aux clients.",
            accessMode = Schema.AccessMode.WRITE_ONLY
    )
    private String motDePasseHash;

    @CreationTimestamp
    @Column(name = "cree_le", nullable = false)
    @Schema(
            description = "Date/heure de création du compte (ISO 8601).",
            example = "2025-01-10T11:23:45Z"
    )
    private OffsetDateTime creeLe;

    @UpdateTimestamp
    @Column(name = "maj_le", nullable = false)
    @Schema(
            description = "Date/heure de dernière mise à jour du compte (ISO 8601).",
            example = "2025-01-15T09:05:00Z"
    )
    private OffsetDateTime majLe;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String motDePasseHash) { this.motDePasseHash = motDePasseHash; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime creeLe) { this.creeLe = creeLe; }
    public OffsetDateTime getMajLe() { return majLe; }
    public void setMajLe(OffsetDateTime majLe) { this.majLe = majLe; }
}
