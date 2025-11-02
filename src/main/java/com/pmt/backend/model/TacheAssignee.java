package com.pmt.backend.model;

import com.pmt.backend.model.id.TacheAssigneeId;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "tache_assignee")
public class TacheAssignee {

    @EmbeddedId
    private TacheAssigneeId id;

    @ManyToOne(optional = false)
    @MapsId("tacheId")
    @JoinColumn(name = "tache_id", nullable = false, foreignKey = @ForeignKey(name = "tache_assignee_tache_id_fkey"))
    private Tache tache;

    @ManyToOne(optional = false)
    @MapsId("utilisateurId")
    @JoinColumn(name = "utilisateur_id", nullable = false, foreignKey = @ForeignKey(name = "tache_assignee_utilisateur_id_fkey"))
    private Utilisateur utilisateur;

    @Column(name = "assigne_le", nullable = false)
    private OffsetDateTime assigneLe;

    public TacheAssigneeId getId() { return id; }
    public void setId(TacheAssigneeId id) { this.id = id; }
    public Tache getTache() { return tache; }
    public void setTache(Tache tache) { this.tache = tache; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public OffsetDateTime getAssigneLe() { return assigneLe; }
    public void setAssigneLe(OffsetDateTime assigneLe) { this.assigneLe = assigneLe; }
}
