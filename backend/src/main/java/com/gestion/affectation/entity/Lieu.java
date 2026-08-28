package com.gestion.affectation.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

/**
 * Entite representant un lieu / site de l'entreprise.
 * Champs obligatoires : codelieu, designation.
 * Champ optionnel : province.
 */
@Entity
@Table(name = "lieu")
public class Lieu {

    @Id
    @Column(name = "codelieu", length = 10)
    @NotBlank(message = "Le code lieu est obligatoire")
    @Size(max = 10)
    private String codelieu;

    @Column(name = "designation", length = 100, nullable = false)
    @NotBlank(message = "La designation est obligatoire")
    private String designation;

    @Column(name = "province", length = 50)
    private String province;

    @JsonIgnore
    @OneToMany(mappedBy = "lieu", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Affecter> affectations = new HashSet<>();

    public Lieu() {
    }

    public Lieu(String codelieu, String designation, String province) {
        this.codelieu = codelieu;
        this.designation = designation;
        this.province = province;
    }

    public String getCodelieu() {
        return codelieu;
    }

    public void setCodelieu(String codelieu) {
        this.codelieu = codelieu;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public Set<Affecter> getAffectations() {
        return affectations;
    }

    public void setAffectations(Set<Affecter> affectations) {
        this.affectations = affectations;
    }
}
