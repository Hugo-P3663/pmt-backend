package com.pmt.backend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

/**
 * Historise les changements effectués sur une tâche (journal des modifications).
 */
@Entity
@Table(
        name = "historique_de_tache",
        // Index pour optimiser les recherches par tâche + date de création
        indexes = @Index(name = "idx_hist_tache_cree", columnList = "tache_id,cree_le")
)
@Schema(
        name = "HistoriqueDeTache",
        description = "Entrée d'historique représentant une modification appliquée à une tâche."
)
public class HistoriqueDeTache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    @Schema(
            description = "Identifiant unique de l'entrée d'historique.",
            example = "42"
    )
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(
            name = "tache_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "historique_de_tache_tache_id_fkey")
    )
    @Schema(
            description = "Tâche concernée par la modification."
    )
    private Tache tache;

    @ManyToOne(optional = true)
    @JoinColumn(
            name = "auteur_id",
            foreignKey = @ForeignKey(name = "historique_de_tache_auteur_id_fkey")
    )
    @Schema(
            description = "Utilisateur ayant réalisé la modification (peut être nul pour des changements système)."
    )
    private Utilisateur auteur;

    @Column(name = "type_changement", length = 30, nullable = false)
    @Schema(
            description = "Type de changement effectué (ex. 'assignation', 'modification', 'desaffectation').",
            example = "modification"
    )
    private String typeChangement;

    @Column(name = "ancienne_valeur")
    @Schema(
            description = "Valeur avant modification (format libre : champ=valeur ou identifiant).",
            example = "titre=Ancien titre"
    )
    private String ancienneValeur;

    @Column(name = "nouvelle_valeur")
    @Schema(
            description = "Valeur après modification (format libre : champ=valeur ou identifiant).",
            example = "titre=Nouveau titre"
    )
    private String nouvelleValeur;

    @Column(name = "cree_le", nullable = false)
    @Schema(
            description = "Horodatage de la modification au format ISO 8601.",
            example = "2025-01-08T14:30:00Z"
    )
    private OffsetDateTime creeLe;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Tache getTache() { return tache; }
    public void setTache(Tache tache) { this.tache = tache; }
    public Utilisateur getAuteur() { return auteur; }
    public void setAuteur(Utilisateur auteur) { this.auteur = auteur; }
    public String getTypeChangement() { return typeChangement; }
    public void setTypeChangement(String typeChangement) { this.typeChangement = typeChangement; }
    public String getAncienneValeur() { return ancienneValeur; }
    public void setAncienneValeur(String ancienneValeur) { this.ancienneValeur = ancienneValeur; }
    public String getNouvelleValeur() { return nouvelleValeur; }
    public void setNouvelleValeur(String nouvelleValeur) { this.nouvelleValeur = nouvelleValeur; }
    public OffsetDateTime getCreeLe() { return creeLe; }
    public void setCreeLe(OffsetDateTime creeLe) { this.creeLe = creeLe; }
}
