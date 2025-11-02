package com.pmt.backend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "tache",
        indexes = @Index(name = "idx_tache_projet_statut", columnList = "projet_id,statut")
)
public class Tache {

    @Id
    @UuidGenerator
    @Column(name = "id", columnDefinition = "uuid")
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "projet_id", nullable = false, foreignKey = @ForeignKey(name = "tache_projet_id_fkey"))
    private Projet projet;

    @Column(name = "titre", length = 140, nullable = false)
    private String titre;

    @Column(name = "description")
    private String description;

    @Column(name = "priorite", length = 10, nullable = false)
    private String priorite;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "statut", columnDefinition = "statut_tache", nullable = false)
    private StatutTache statut;


    @Column(name = "echeance_le")
    private OffsetDateTime echeanceLe;

    @CreationTimestamp
    @Column(name = "cree_le", nullable = false)
    private OffsetDateTime creeLe;

    @UpdateTimestamp
    @Column(name = "maj_le", nullable = false)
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
