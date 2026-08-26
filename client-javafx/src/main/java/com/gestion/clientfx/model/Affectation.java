package com.gestion.clientfx.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Affectation {

    private final StringProperty codeemp = new SimpleStringProperty();
    private final StringProperty nomEmploye = new SimpleStringProperty();
    private final StringProperty codelieu = new SimpleStringProperty();
    private final StringProperty designationLieu = new SimpleStringProperty();
    private final StringProperty date = new SimpleStringProperty();

    public Affectation() {
    }

    public String getCodeemp() { return codeemp.get(); }
    public void setCodeemp(String v) { codeemp.set(v); }
    public StringProperty codeempProperty() { return codeemp; }

    public String getNomEmploye() { return nomEmploye.get(); }
    public void setNomEmploye(String v) { nomEmploye.set(v); }
    public StringProperty nomEmployeProperty() { return nomEmploye; }

    public String getCodelieu() { return codelieu.get(); }
    public void setCodelieu(String v) { codelieu.set(v); }
    public StringProperty codelieuProperty() { return codelieu; }

    public String getDesignationLieu() { return designationLieu.get(); }
    public void setDesignationLieu(String v) { designationLieu.set(v); }
    public StringProperty designationLieuProperty() { return designationLieu; }

    public String getDate() { return date.get(); }
    public void setDate(String v) { date.set(v); }
    public StringProperty dateProperty() { return date; }
}
