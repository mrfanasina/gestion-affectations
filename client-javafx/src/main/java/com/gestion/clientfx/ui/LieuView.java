package com.gestion.clientfx.ui;

import com.gestion.clientfx.api.ApiClient;
import com.gestion.clientfx.model.Lieu;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class LieuView extends BorderPane {

    private final ApiClient api;
    private final ObservableList<Lieu> data = FXCollections.observableArrayList();
    private final TableView<Lieu> table = new TableView<>(data);

    private final TextField txtCode = new TextField();
    private final TextField txtDesignation = new TextField();
    private final ComboBox<String> cbProvince = new ComboBox<>();

    {
        cbProvince.getItems().addAll(
            "Antananarivo", "Antsiranana", "Fianarantsoa",
            "Mahajanga", "Toamasina", "Toliara"
        );
        cbProvince.setPromptText("Choisir une province");
        cbProvince.setPrefWidth(260);
    }

    private Button btnAjouter;
    private Button btnModifier;
    private Button btnSupprimer;
    private Button btnEffacer;

    public LieuView(ApiClient api) {
        this.api = api;
        setPadding(new Insets(0));

        VBox header = ViewHelper.header("Lieux", "Gérez les sites et agences de l'entreprise.");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.getChildren().addAll(buildForm(), buildTable());

        VBox content = new VBox(18, header, card);
        setCenter(content);

        refresh();
        prechargerNextCode();
    }

    private GridPane buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);

        txtCode.setEditable(false);
        txtCode.setDisable(false);
        txtCode.setStyle("-fx-opacity: 0.85; -fx-background-color: #f0f0f0;");

        txtCode.setPromptText("Ex: L001");
        txtDesignation.setPromptText("Nom du site");

        Label instruction = new Label("Remplissez le formulaire, puis cliquez sur Ajouter. Code et Designation sont obligatoires.");
        instruction.getStyleClass().add("form-instruction");
        GridPane.setColumnSpan(instruction, 2);
        grid.add(instruction, 0, 0, 2, 1);

        grid.add(ViewHelper.fieldBlock("Code", txtCode), 0, 1);
        grid.add(ViewHelper.fieldBlock("Désignation", txtDesignation), 1, 1);
        grid.add(ViewHelper.fieldBlock("Province", cbProvince), 0, 2);

        btnAjouter = ViewHelper.primaryButton("Ajouter", Icons.add());
        btnModifier = ViewHelper.secondaryButton("Modifier", Icons.edit());
        btnSupprimer = ViewHelper.dangerButton("Supprimer", Icons.delete());
        btnEffacer = ViewHelper.secondaryButton("Effacer", Icons.clear());

        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        btnEffacer.setDisable(true);

        // Activer/désactiver Effacer + clear erreurs selon l'état du formulaire
        for (TextField tf : List.of(txtCode, txtDesignation)) {
            tf.textProperty().addListener((obs, o, n) -> {
                updateEffacerState();
                clearFieldError(tf);
            });
        }
        cbProvince.setOnAction(e -> updateEffacerState());

        btnAjouter.setOnAction(e -> ajouter());
        btnModifier.setOnAction(e -> modifier());
        btnSupprimer.setOnAction(e -> supprimer());
        btnEffacer.setOnAction(e -> viderFormulaire());

        HBox leftActions = ViewHelper.buttonGroup(btnEffacer);
        HBox rightActions = ViewHelper.buttonGroup(btnModifier, btnSupprimer, btnAjouter);
        HBox buttons = ViewHelper.buttonBar(leftActions, rightActions);
        GridPane.setColumnSpan(buttons, 2);
        grid.add(buttons, 0, 3);

        for (TextField tf : List.of(txtCode, txtDesignation)) {
            tf.setPrefWidth(260);
        }
        return grid;
    }

    private TableView<Lieu> buildTable() {
        TableColumn<Lieu, String> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(c -> c.getValue().codelieuProperty());
        TableColumn<Lieu, String> colDesignation = new TableColumn<>("Désignation");
        colDesignation.setCellValueFactory(c -> c.getValue().designationProperty());
        TableColumn<Lieu, String> colProvince = new TableColumn<>("Province");
        colProvince.setCellValueFactory(c -> c.getValue().provinceProperty());

        table.getColumns().setAll(colCode, colDesignation, colProvince);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(340);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean hasSelection = sel != null;
            btnModifier.setDisable(!hasSelection);
            btnSupprimer.setDisable(!hasSelection);
            btnAjouter.setDisable(hasSelection);
            clearErrors();
            if (hasSelection) {
                txtCode.setText(sel.getCodelieu());
                txtDesignation.setText(sel.getDesignation());
                cbProvince.getSelectionModel().select(sel.getProvince());
            }
        });
        return table;
    }

    private void prechargerNextCode() {
        runAsync(() -> api.getObject("/lieux/next-code"), (Map<String, Object> resp) -> {
            String next = str(resp.get("code"));
            if (next != null && !next.isBlank()) {
                txtCode.setText(next);
            }
        });
    }

    private void ajouter() {
        boolean valid = true;
        if (txtCode.getText().trim().isEmpty()) { setFieldError(txtCode); valid = false; } else { clearFieldError(txtCode); }
        if (txtDesignation.getText().trim().isEmpty()) { setFieldError(txtDesignation); valid = false; } else { clearFieldError(txtDesignation); }
        if (!valid) return;

        runAsync(() -> {
            Map<String, Object> body = Map.of(
                    "codelieu", txtCode.getText().trim(),
                    "designation", txtDesignation.getText().trim(),
                    "province", cbProvince.getValue() != null ? cbProvince.getValue() : "");
            api.post("/lieux", body);
        }, () -> {
            viderFormulaire();
            refresh();
            ViewHelper.info("Lieu ajouté avec succès.");
        });
    }

    private void modifier() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            ViewHelper.info("Sélectionnez un lieu dans le tableau.");
            return;
        }
        runAsync(() -> {
            Map<String, Object> body = Map.of(
                    "codelieu", code,
                    "designation", txtDesignation.getText().trim(),
                    "province", cbProvince.getValue() != null ? cbProvince.getValue() : "");
            api.put("/lieux/" + ApiClient.encode(code), body);
        }, () -> {
            viderFormulaire();
            refresh();
            ViewHelper.info("Lieu modifié avec succès.");
        });
    }

    private void supprimer() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            ViewHelper.info("Sélectionnez un lieu dans le tableau.");
            return;
        }
        if (!ViewHelper.confirm("Confirmer la suppression du lieu " + code + " ?")) return;
        runAsync(() -> api.delete("/lieux/" + ApiClient.encode(code)), () -> {
            viderFormulaire();
            refresh();
            ViewHelper.info("Lieu supprime avec succes.");
        });
    }

    public void refresh() {
        runAsync(() -> api.getList("/lieux"), (List<Map<String, Object>> lieux) -> Platform.runLater(() -> {
            data.clear();
            for (Map<String, Object> l : lieux) {
                data.add(new Lieu(str(l.get("codelieu")), str(l.get("designation")), str(l.get("province"))));
            }
        }));
    }

    private void updateEffacerState() {
        boolean empty = txtCode.getText().isEmpty()
                && txtDesignation.getText().isEmpty()
                && (cbProvince.getValue() == null || cbProvince.getValue().isEmpty());
        btnEffacer.setDisable(empty);
    }

    // ── Gestion des erreurs visuelles ──

    private void setFieldError(javafx.scene.control.Control field) {
        if (!field.getStyleClass().contains("input-error"))
            field.getStyleClass().add("input-error");
    }

    private void clearFieldError(javafx.scene.control.Control field) {
        field.getStyleClass().remove("input-error");
    }

    private void clearErrors() {
        clearFieldError(txtCode);
        clearFieldError(txtDesignation);
    }

    private void viderFormulaire() {
        txtDesignation.clear();
        cbProvince.getSelectionModel().clearSelection();
        table.getSelectionModel().clearSelection();
        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        btnAjouter.setDisable(false);
        btnEffacer.setDisable(true);
        clearErrors();
        prechargerNextCode();
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }

    private void runAsync(ApiCall call, Runnable onSuccess) {
        CompletableFuture.runAsync(() -> {
            try {
                call.run();
                Platform.runLater(onSuccess);
            } catch (Exception ex) {
                Platform.runLater(() -> ViewHelper.error("Erreur : " + ex.getMessage()));
            }
        });
    }

    private <T> void runAsync(ApiSupplier<T> call, java.util.function.Consumer<T> onSuccess) {
        CompletableFuture.runAsync(() -> {
            try {
                T result = call.get();
                onSuccess.accept(result);
            } catch (Exception ex) {
                Platform.runLater(() -> ViewHelper.error("Erreur : " + ex.getMessage()));
            }
        });
    }

    @FunctionalInterface
    private interface ApiCall {
        void run() throws Exception;
    }

    @FunctionalInterface
    private interface ApiSupplier<T> {
        T get() throws Exception;
    }
}
