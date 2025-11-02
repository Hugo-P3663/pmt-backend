package com.pmt.backend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "invitation")
public class Invitation {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "projet_id", nullable = false, foreignKey = @ForeignKey(name = "invitation_projet_id_fkey"))
    private Projet projet;

    @Column(name = "email", length = 255, nullable = false)
    private String email;

    @Column(name = "statut", length = 20, nullable = false)
    private String statut;

    @Column(name = "envoye_le", nullable = false)
    private OffsetDateTime envoyeLe;

    @Column(name = "repondu_le")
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
