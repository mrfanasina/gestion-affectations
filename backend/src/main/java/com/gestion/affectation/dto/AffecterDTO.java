package com.gestion.affectation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class AffecterDTO {

    @NotBlank(message = "Le code employe est obligatoire")
    private String codeemp;

    @NotBlank(message = "Le code lieu est obligatoire")
    private String codelieu;

    @NotNull(message = "La date est obligatoire")
    private LocalDate date;

    // Champs de confort pour l'affichage cote client (lecture seule)
    private String nomEmploye;
    private String designationLieu;

    public AffecterDTO() {
    }

    public AffecterDTO(String codeemp, String codelieu, LocalDate date) {
        this.codeemp = codeemp;
        this.codelieu = codelieu;
        this.date = date;
    }

    public AffecterDTO(String codeemp, String codelieu, LocalDate date, String nomEmploye, String designationLieu) {
        this.codeemp = codeemp;
        this.codelieu = codelieu;
        this.date = date;
        this.nomEmploye = nomEmploye;
        this.designationLieu = designationLieu;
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

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getNomEmploye() {
        return nomEmploye;
    }

    public void setNomEmploye(String nomEmploye) {
        this.nomEmploye = nomEmploye;
    }

    public String getDesignationLieu() {
        return designationLieu;
    }

    public void setDesignationLieu(String designationLieu) {
        this.designationLieu = designationLieu;
    }
}
