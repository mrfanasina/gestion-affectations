package com.gestion.clientfx.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Lieu {

    private final StringProperty codelieu = new SimpleStringProperty();
    private final StringProperty designation = new SimpleStringProperty();
    private final StringProperty province = new SimpleStringProperty();

    public Lieu() {
    }

    public Lieu(String codelieu, String designation, String province) {
        setCodelieu(codelieu);
        setDesignation(designation);
        setProvince(province);
    }

    public String getCodelieu() { return codelieu.get(); }
    public void setCodelieu(String v) { codelieu.set(v); }
    public StringProperty codelieuProperty() { return codelieu; }

    public String getDesignation() { return designation.get(); }
    public void setDesignation(String v) { designation.set(v); }
    public StringProperty designationProperty() { return designation; }

    public String getProvince() { return province.get(); }
    public void setProvince(String v) { province.set(v); }
    public StringProperty provinceProperty() { return province; }

    @Override
    public String toString() {
        return getCodelieu() + " - " + getDesignation();
    }
}
