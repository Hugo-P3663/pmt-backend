package com.pmt.backend.model;

import com.pmt.backend.model.id.ParticipationId;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "participation")
public class Participation {

    @EmbeddedId
    private ParticipationId id;

    @ManyToOne(optional = false)
    @MapsId("utilisateurId")
    @JoinColumn(name = "utilisateur_id", nullable = false, foreignKey = @ForeignKey(name = "participation_utilisateur_id_fkey"))
    private Utilisateur utilisateur;

    @ManyToOne(optional = false)
    @MapsId("projetId")
    @JoinColumn(name = "projet_id", nullable = false, foreignKey = @ForeignKey(name = "participation_projet_id_fkey"))
    private Projet projet;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.NAMED_ENUM)
    @Column(name="role", columnDefinition="type_role", nullable=false)
    private Role role;

    @Column(name = "rejoint_le", nullable = false)
    private OffsetDateTime rejointLe;

    public ParticipationId getId() { return id; }
    public void setId(ParticipationId id) { this.id = id; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public Projet getProjet() { return projet; }
    public void setProjet(Projet projet) { this.projet = projet; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public OffsetDateTime getRejointLe() { return rejointLe; }
    public void setRejointLe(OffsetDateTime rejointLe) { this.rejointLe = rejointLe; }
}
