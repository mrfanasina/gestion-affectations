package com.gestion.clientfx.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.Optional;

/** Petites fabriques UI partagées entre les différents écrans. */
final class ViewHelper {

    private ViewHelper() {
    }

    static VBox header(String title, String subtitle) {
        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("screen-title");
        Label lblSubtitle = new Label(subtitle);
        lblSubtitle.getStyleClass().add("screen-subtitle");
        VBox box = new VBox(4, lblTitle, lblSubtitle);
        return box;
    }

    static VBox fieldBlock(String label, javafx.scene.control.Control field) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("field-label");
        return new VBox(4, lbl, field);
    }

    // ── Fabriques de boutons avec icône (graphic) ──

    static Button primaryButton(String text, FontIcon icon) {
        Button b = new Button(text, icon);
        b.getStyleClass().add("btn-primary");
        return b;
    }

    static Button secondaryButton(String text, FontIcon icon) {
        Button b = new Button(text, icon);
        b.getStyleClass().add("btn-secondary");
        return b;
    }

    static Button dangerButton(String text, FontIcon icon) {
        Button b = new Button(text, icon);
        b.getStyleClass().add("btn-danger");
        return b;
    }

    // ── Groupes de boutons avec séparation visuelle ──
    // Crée un HBox avec deux groupes séparés par un espace élastique :
    //   [leftGroup] <spacer> [rightGroup]
    static HBox buttonBar(Node leftGroup, Node rightGroup) {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(10, leftGroup, spacer, rightGroup);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    /** Crée un groupe de boutons séparés par un petit gap. */
    static HBox buttonGroup(Button... buttons) {
        HBox group = new HBox(8, buttons);
        group.setAlignment(Pos.CENTER_LEFT);
        return group;
    }

    static void info(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }
}
