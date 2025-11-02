package com.pmt.backend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "utilisateur",
        uniqueConstraints = @UniqueConstraint(name = "uq_utilisateur_email", columnNames = "email")
)
public class Utilisateur {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @Column(name = "nom_utilisateur", length = 50, nullable = false)
    private String nomUtilisateur;

    @Column(name = "email", length = 255, nullable = false)
    private String email;

    @Column(name = "mot_de_passe_hash", nullable = false)
    private String motDePasseHash;

    @CreationTimestamp
    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe;

    @UpdateTimestamp
    @Column(name = "maj_le", nullable = false)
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
