package com.gestion.affectation.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Cle primaire composite de la table AFFECTER : (codeemp, codelieu, date).
 * Un meme employe peut etre affecte a un meme lieu a des dates differentes.
 */
@Embeddable
public class AffecterId implements Serializable {

    @Column(name = "codeemp", length = 10)
    private String codeemp;

    @Column(name = "codelieu", length = 10)
    private String codelieu;

    @Column(name = "date_affectation")
    private LocalDate dateAffectation;

    public AffecterId() {
    }

    public AffecterId(String codeemp, String codelieu, LocalDate dateAffectation) {
        this.codeemp = codeemp;
        this.codelieu = codelieu;
        this.dateAffectation = dateAffectation;
    }

    public String getCodeemp() {
        return codeemp;
    }

    public void setCodeemp(String codeemp) {
        this.codeemp = codeemp;
    }

    public String getCodelieu() {
        return codelieu;
    }

    public void setCodelieu(String codelieu) {
        this.codelieu = codelieu;
    }

    public LocalDate getDateAffectation() {
        return dateAffectation;
    }

    public void setDateAffectation(LocalDate dateAffectation) {
        this.dateAffectation = dateAffectation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AffecterId)) return false;
        AffecterId that = (AffecterId) o;
        return Objects.equals(codeemp, that.codeemp)
                && Objects.equals(codelieu, that.codelieu)
                && Objects.equals(dateAffectation, that.dateAffectation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codeemp, codelieu, dateAffectation);
    }
}
