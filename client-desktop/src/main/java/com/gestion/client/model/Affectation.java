package com.gestion.client.model;

public class Affectation {
    private String codeemp;
    private String codelieu;
    private String date; // format yyyy-MM-dd
    private String nomEmploye;
    private String designationLieu;

    public Affectation() {}

    public Affectation(String codeemp, String codelieu, String date) {
        this.codeemp = codeemp;
        this.codelieu = codelieu;
        this.date = date;
    }

    public String getCodeemp() { return codeemp; }
    public void setCodeemp(String codeemp) { this.codeemp = codeemp; }
    public String getCodelieu() { return codelieu; }
    public void setCodelieu(String codelieu) { this.codelieu = codelieu; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getNomEmploye() { return nomEmploye; }
    public void setNomEmploye(String nomEmploye) { this.nomEmploye = nomEmploye; }
    public String getDesignationLieu() { return designationLieu; }
    public void setDesignationLieu(String designationLieu) { this.designationLieu = designationLieu; }
}
