package com.pmt.backend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "projet",
        uniqueConstraints = @UniqueConstraint(name = "uq_projet_admin_nom", columnNames = {"admin_id","nom"})
)
public class Projet {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "admin_id", nullable = false, foreignKey = @ForeignKey(name = "projet_admin_id_fkey"))
    private Utilisateur admin;

    @Column(name = "nom", length = 140, nullable = false)
    private String nom;

    @Column(name = "description")
    private String description;

    @Column(name = "debute_le")
    private OffsetDateTime debuteLe;

    @CreationTimestamp
    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe;

    @UpdateTimestamp
    @Column(name = "maj_le", nullable = false)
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
