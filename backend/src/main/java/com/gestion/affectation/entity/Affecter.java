package com.gestion.affectation.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "affecter")
public class Affecter {

    @EmbeddedId
    private AffecterId id = new AffecterId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("codeemp")
    @JoinColumn(name = "codeemp", insertable = false, updatable = false)
    private Employe employe;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("codelieu")
    @JoinColumn(name = "codelieu", insertable = false, updatable = false)
    private Lieu lieu;

    public Affecter() {
    }

    public Affecter(Employe employe, Lieu lieu, java.time.LocalDate date) {
        this.employe = employe;
        this.lieu = lieu;
        this.id = new AffecterId(employe.getCodeemp(), lieu.getCodelieu(), date);
    }

    public AffecterId getId() {
        return id;
    }

    public void setId(AffecterId id) {
        this.id = id;
    }

    public Employe getEmploye() {
        return employe;
    }

    public void setEmploye(Employe employe) {
        this.employe = employe;
        if (this.id == null) this.id = new AffecterId();
        this.id.setCodeemp(employe != null ? employe.getCodeemp() : null);
    }

    public Lieu getLieu() {
        return lieu;
    }

    public void setLieu(Lieu lieu) {
        this.lieu = lieu;
        if (this.id == null) this.id = new AffecterId();
        this.id.setCodelieu(lieu != null ? lieu.getCodelieu() : null);
    }

    public java.time.LocalDate getDate() {
        return id != null ? id.getDateAffectation() : null;
    }

    public void setDate(java.time.LocalDate date) {
        if (this.id == null) this.id = new AffecterId();
        this.id.setDateAffectation(date);
    }
}
