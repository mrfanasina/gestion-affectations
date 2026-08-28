package com.gestion.affectation.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

/**
 * Entite representant un employe.
 * Champs obligatoires : codeemp, nom.
 * Champs optionnels : prenom, poste.
 */
@Entity
@Table(name = "employe")
public class Employe {

    @Id
    @Column(name = "codeemp", length = 10)
    @NotBlank(message = "Le code employe est obligatoire")
    @Size(max = 10)
    private String codeemp;

    @Column(name = "nom", length = 50, nullable = false)
    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @Column(name = "prenom", length = 50)
    private String prenom;

    @Column(name = "poste", length = 50)
    private String poste;

    @JsonIgnore
    @OneToMany(mappedBy = "employe", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Affecter> affectations = new HashSet<>();

    public Employe() {
    }

    public Employe(String codeemp, String nom, String prenom, String poste) {
        this.codeemp = codeemp;
        this.nom = nom;
        this.prenom = prenom;
        this.poste = poste;
    }

    public String getCodeemp() {
        return codeemp;
    }

    public void setCodeemp(String codeemp) {
        this.codeemp = codeemp;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getPoste() {
        return poste;
    }

    public void setPoste(String poste) {
        this.poste = poste;
    }

    public Set<Affecter> getAffectations() {
        return affectations;
    }

    public void setAffectations(Set<Affecter> affectations) {
        this.affectations = affectations;
    }
}
