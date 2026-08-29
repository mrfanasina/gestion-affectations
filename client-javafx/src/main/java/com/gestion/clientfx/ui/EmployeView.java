package com.gestion.clientfx.ui;

import com.gestion.clientfx.api.ApiClient;
import com.gestion.clientfx.model.Employe;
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

public class EmployeView extends BorderPane {

    private final ApiClient api;
    private final ObservableList<Employe> data = FXCollections.observableArrayList();
    private final TableView<Employe> table = new TableView<>(data);

    private final TextField txtCode = new TextField();
    private final TextField txtNom = new TextField();
    private final TextField txtPrenom = new TextField();
    private final TextField txtPoste = new TextField();
    private final TextField txtRecherche = new TextField();

    private Button btnAjouter;
    private Button btnModifier;
    private Button btnSupprimer;
    private Button btnEffacer;

    public EmployeView(ApiClient api) {
        this.api = api;
        setPadding(new Insets(0));

        VBox header = ViewHelper.header("Employés", "Gérez la liste des employés et recherchez-les par code ou par nom.");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.getChildren().addAll(buildSearchBar(), buildForm(), buildTable());

        VBox content = new VBox(18, header, card);
        setCenter(content);

        refresh();
        prechargerNextCode();
    }

    private HBox buildSearchBar() {
        txtRecherche.setPromptText("Rechercher par code ou nom...");
        txtRecherche.setPrefWidth(320);
        Button btnChercher = ViewHelper.secondaryButton("Rechercher", Icons.search());
        Button btnTout = ViewHelper.secondaryButton("Tout afficher", Icons.listAll());
        btnChercher.setOnAction(e -> rechercher());
        btnTout.setOnAction(e -> {
            txtRecherche.clear();
            refresh();
        });
        HBox box = new HBox(10, txtRecherche, btnChercher, btnTout);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private GridPane buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);

        txtCode.setEditable(false);
        txtCode.setDisable(false);
        txtCode.setStyle("-fx-opacity: 0.85; -fx-background-color: #f0f0f0;");

        txtCode.setPromptText("Ex: E001");
        txtNom.setPromptText("Nom de famille");
        txtPrenom.setPromptText("Prenom");
        txtPoste.setPromptText("Ex: Developpeur");

        Label instruction = new Label("Remplissez le formulaire, puis cliquez sur Ajouter. Code et Nom sont obligatoires.");
        instruction.getStyleClass().add("form-instruction");
        GridPane.setColumnSpan(instruction, 2);
        grid.add(instruction, 0, 0, 2, 1);

        grid.add(ViewHelper.fieldBlock("Code", txtCode), 0, 1);
        grid.add(ViewHelper.fieldBlock("Nom", txtNom), 1, 1);
        grid.add(ViewHelper.fieldBlock("Prénom", txtPrenom), 0, 2);
        grid.add(ViewHelper.fieldBlock("Poste", txtPoste), 1, 2);

        btnAjouter = ViewHelper.primaryButton("Ajouter", Icons.add());
        btnModifier = ViewHelper.secondaryButton("Modifier", Icons.edit());
        btnSupprimer = ViewHelper.dangerButton("Supprimer", Icons.delete());
        btnEffacer = ViewHelper.secondaryButton("Effacer", Icons.clear());

        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        btnEffacer.setDisable(true);

        // Activer/désactiver Effacer + clear erreurs selon l'état du formulaire
        for (TextField tf : List.of(txtCode, txtNom, txtPrenom, txtPoste)) {
            tf.textProperty().addListener((obs, o, n) -> {
                updateEffacerState();
                clearFieldError(tf);
            });
        }

        btnAjouter.setOnAction(e -> ajouter());
        btnModifier.setOnAction(e -> modifier());
        btnSupprimer.setOnAction(e -> supprimer());
        btnEffacer.setOnAction(e -> viderFormulaire());

        HBox leftActions = ViewHelper.buttonGroup(btnEffacer);
        HBox rightActions = ViewHelper.buttonGroup(btnModifier, btnSupprimer, btnAjouter);
        HBox buttons = ViewHelper.buttonBar(leftActions, rightActions);
        GridPane.setColumnSpan(buttons, 2);
        grid.add(buttons, 0, 3);

        for (TextField tf : List.of(txtCode, txtNom, txtPrenom, txtPoste)) {
            tf.setPrefWidth(260);
        }
        return grid;
    }

    @SuppressWarnings("unchecked")
    private TableView<Employe> buildTable() {
        TableColumn<Employe, String> colCode = new TableColumn<>("Code");
        colCode.setCellValueFactory(c -> c.getValue().codeempProperty());
        TableColumn<Employe, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(c -> c.getValue().nomProperty());
        TableColumn<Employe, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(c -> c.getValue().prenomProperty());
        TableColumn<Employe, String> colPoste = new TableColumn<>("Poste");
        colPoste.setCellValueFactory(c -> c.getValue().posteProperty());

        table.getColumns().setAll(colCode, colNom, colPrenom, colPoste);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(340);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean hasSelection = sel != null;
            btnModifier.setDisable(!hasSelection);
            btnSupprimer.setDisable(!hasSelection);
            btnAjouter.setDisable(hasSelection);
            clearErrors();
            if (hasSelection) {
                txtCode.setText(sel.getCodeemp());
                txtNom.setText(sel.getNom());
                txtPrenom.setText(sel.getPrenom());
                txtPoste.setText(sel.getPoste());
            }
        });
        return table;
    }

    private void prechargerNextCode() {
        runAsync(() -> api.getObject("/employes/next-code"), (Map<String, Object> resp) -> {
            String next = str(resp.get("code"));
            if (next != null && !next.isBlank()) {
                txtCode.setText(next);
            }
        });
    }

    private void ajouter() {
        boolean valid = true;
        if (txtCode.getText().trim().isEmpty()) { setFieldError(txtCode); valid = false; } else { clearFieldError(txtCode); }
        if (txtNom.getText().trim().isEmpty()) { setFieldError(txtNom); valid = false; } else { clearFieldError(txtNom); }
        if (!valid) return;

        runAsync(() -> {
            Map<String, Object> body = Map.of(
                    "codeemp", txtCode.getText().trim(),
                    "nom", txtNom.getText().trim(),
                    "prenom", txtPrenom.getText().trim(),
                    "poste", txtPoste.getText().trim());
            api.post("/employes", body);
        }, () -> {
            viderFormulaire();
            refresh();
            ViewHelper.info("Employé ajouté avec succès.");
        });
    }

    private void modifier() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            ViewHelper.info("Sélectionnez un employé dans le tableau.");
            return;
        }
        runAsync(() -> {
            Map<String, Object> body = Map.of(
                    "codeemp", code,
                    "nom", txtNom.getText().trim(),
                    "prenom", txtPrenom.getText().trim(),
                    "poste", txtPoste.getText().trim());
            api.put("/employes/" + ApiClient.encode(code), body);
        }, () -> {
            viderFormulaire();
            refresh();
            ViewHelper.info("Employé modifié avec succès.");
        });
    }

    private void supprimer() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            ViewHelper.info("Sélectionnez un employé dans le tableau.");
            return;
        }
        if (!ViewHelper.confirm("Confirmer la suppression de l'employé " + code + " ?")) return;
        runAsync(() -> api.delete("/employes/" + ApiClient.encode(code)), () -> {
            viderFormulaire();
            refresh();
            ViewHelper.info("Employe supprime avec succes.");
        });
    }

    private void rechercher() {
        String terme = txtRecherche.getText().trim();
        runAsync(() -> api.getList("/employes?q=" + ApiClient.encode(terme)), this::remplirTable);
    }

    public void refresh() {
        runAsync(() -> api.getList("/employes"), this::remplirTable);
    }

    private void remplirTable(List<Map<String, Object>> employes) {
        Platform.runLater(() -> {
            data.clear();
            for (Map<String, Object> e : employes) {
                data.add(new Employe(str(e.get("codeemp")), str(e.get("nom")), str(e.get("prenom")), str(e.get("poste"))));
            }
        });
    }

    private void updateEffacerState() {
        boolean empty = txtCode.getText().isEmpty()
                && txtNom.getText().isEmpty()
                && txtPrenom.getText().isEmpty()
                && txtPoste.getText().isEmpty();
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
        clearFieldError(txtNom);
    }

    private void viderFormulaire() {
        txtNom.clear();
        txtPrenom.clear();
        txtPoste.clear();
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
                Platform.runLater(() -> onSuccess.accept(result));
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
