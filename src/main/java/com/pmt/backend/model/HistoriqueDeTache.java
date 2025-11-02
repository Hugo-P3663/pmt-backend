package com.pmt.backend.model;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "historique_de_tache",
        indexes = @Index(name = "idx_hist_tache_cree", columnList = "tache_id,cree_le")
)
public class HistoriqueDeTache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tache_id", nullable = false, foreignKey = @ForeignKey(name = "historique_de_tache_tache_id_fkey"))
    private Tache tache;

    @ManyToOne(optional = true)
    @JoinColumn(name = "auteur_id", foreignKey = @ForeignKey(name = "historique_de_tache_auteur_id_fkey"))
    private Utilisateur auteur;

    @Column(name = "type_changement", length = 30, nullable = false)
    private String typeChangement;

    @Column(name = "ancienne_valeur")
    private String ancienneValeur;

    @Column(name = "nouvelle_valeur")
    private String nouvelleValeur;

    @Column(name = "cree_le", nullable = false)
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
