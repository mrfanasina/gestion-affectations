package com.gestion.clientfx.ui;

import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign.MaterialDesign;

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

    /** Champ obligatoire : ajoute un astérisque rouge après le libellé. */
    static VBox fieldBlockRequired(String label, javafx.scene.control.Control field) {
        Label lbl = new Label(label + " *");
        lbl.getStyleClass().addAll("field-label", "field-label-required");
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

    /**
     * Notification toast non bloquante en haut de l'ecran.
     * Disparait automatiquement apres 3 secondes, ou au clic sur le X.
     */
    static void toast(javafx.scene.Scene scene, String message, String cssClass) {
        Label lbl = new Label(message);
        lbl.getStyleClass().add("toast-label");

        Button btnClose = new Button();
        FontIcon closeIcon = new FontIcon(MaterialDesign.MDI_CLOSE);
        closeIcon.setIconSize(14);
        closeIcon.setIconColor(javafx.scene.paint.Color.web("#FFFFFF"));
        btnClose.setGraphic(closeIcon);
        btnClose.getStyleClass().add("toast-close");

        HBox row = new HBox(12, lbl, btnClose);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().addAll("toast", cssClass);
        row.setMaxWidth(340);
        row.setMinHeight(Region.USE_PREF_SIZE);
        row.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane root = (StackPane) scene.getRoot();
        StackPane.setAlignment(row, Pos.TOP_CENTER);
        StackPane.setMargin(row, new Insets(16, 0, 0, 0));
        root.getChildren().add(row);

        Runnable remove = () -> root.getChildren().remove(row);
        btnClose.setOnAction(e -> remove.run());

        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), row);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(e -> remove.run());
        SequentialTransition seq = new SequentialTransition(pause, fadeOut);
        seq.play();
    }

    /** Notification de succes (vert). */
    static void info(String message) {
        Scene scene = findScene();
        if (scene != null) toast(scene, message, "toast-success");
    }

    /** Notification d'erreur (rouge). */
    static void error(String message) {
        Scene scene = findScene();
        if (scene != null) toast(scene, message, "toast-error");
    }

    /** Boite de dialogue de confirmation (bloquante, car necessite un choix Oui/Non). */
    static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.YES;
    }

    /**
     * Trouve la Scene active. Suppose appele depuis le thread JavaFX.
     */
    private static Scene findScene() {
        for (javafx.stage.Window w : javafx.stage.Window.getWindows()) {
            if (w instanceof Stage s && s.getScene() != null) {
                return s.getScene();
            }
        }
        return null;
    }
}
