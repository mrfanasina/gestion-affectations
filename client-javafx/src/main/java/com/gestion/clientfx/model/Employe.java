package com.gestion.clientfx.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Employe {

    private final StringProperty codeemp = new SimpleStringProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty prenom = new SimpleStringProperty();
    private final StringProperty poste = new SimpleStringProperty();

    public Employe() {
    }

    public Employe(String codeemp, String nom, String prenom, String poste) {
        setCodeemp(codeemp);
        setNom(nom);
        setPrenom(prenom);
        setPoste(poste);
    }

    public String getCodeemp() { return codeemp.get(); }
    public void setCodeemp(String v) { codeemp.set(v); }
    public StringProperty codeempProperty() { return codeemp; }

    public String getNom() { return nom.get(); }
    public void setNom(String v) { nom.set(v); }
    public StringProperty nomProperty() { return nom; }

    public String getPrenom() { return prenom.get(); }
    public void setPrenom(String v) { prenom.set(v); }
    public StringProperty prenomProperty() { return prenom; }

    public String getPoste() { return poste.get(); }
    public void setPoste(String v) { poste.set(v); }
    public StringProperty posteProperty() { return poste; }

    @Override
    public String toString() {
        return getCodeemp() + " - " + getNom() + " " + getPrenom();
    }
}
