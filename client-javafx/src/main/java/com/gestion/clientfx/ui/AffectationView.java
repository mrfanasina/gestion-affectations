package com.gestion.clientfx.ui;

import com.gestion.clientfx.api.ApiClient;
import com.gestion.clientfx.model.Affectation;
import com.gestion.clientfx.model.Employe;
import com.gestion.clientfx.model.Lieu;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class AffectationView extends BorderPane {

    private final ApiClient api;
    private final ObservableList<Affectation> data = FXCollections.observableArrayList();
    private final TableView<Affectation> table = new TableView<>(data);

    private final ComboBox<Employe> cbEmploye = new ComboBox<>();
    private final ComboBox<Lieu> cbLieu = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private Button btnAffecter;
    private Button btnModifier;
    private Button btnSupprimer;
    private Button btnEffacer;

    // Clé originale de la ligne sélectionnée (pour le modify)
    private String origCodeemp;
    private String origCodelieu;
    private LocalDate origDate;

    public AffectationView(ApiClient api) {
        this.api = api;
        setPadding(new Insets(0));

        VBox header = ViewHelper.header("Affectations", "Affectez un employé à un lieu, à une date donnée.");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.getChildren().addAll(buildForm(), buildTable());

        VBox content = new VBox(18, header, card);
        setCenter(content);

        chargerCombos();
        refresh();
    }

    private GridPane buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);

        cbEmploye.setPrefWidth(240);
        cbLieu.setPrefWidth(240);
        datePicker.setPrefWidth(180);
        datePicker.setPromptText("aaaa-mm-jj");

        Label instruction = new Label("Selectionnez un employe, un lieu et une date, puis cliquez sur Affecter. Tous les champs sont obligatoires.");
        instruction.getStyleClass().add("form-instruction");
        GridPane.setColumnSpan(instruction, 3);
        grid.add(instruction, 0, 0, 3, 1);

        grid.add(ViewHelper.fieldBlock("Employe", cbEmploye), 0, 1);
        grid.add(ViewHelper.fieldBlock("Lieu", cbLieu), 1, 1);
        grid.add(ViewHelper.fieldBlock("Date", datePicker), 2, 1);

        btnAffecter = ViewHelper.primaryButton("Affecter", Icons.link());
        btnModifier = ViewHelper.secondaryButton("Modifier", Icons.edit());
        btnSupprimer = ViewHelper.dangerButton("Supprimer", Icons.delete());
        btnEffacer = ViewHelper.secondaryButton("Effacer", Icons.clear());
        Button btnActualiser = ViewHelper.secondaryButton("Actualiser", Icons.refresh());

        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        btnEffacer.setDisable(true);

        // Activer/désactiver Effacer selon l'état du formulaire
        cbEmploye.valueProperty().addListener((obs, o, n) -> updateEffacerState());
        cbLieu.valueProperty().addListener((obs, o, n) -> updateEffacerState());
        datePicker.valueProperty().addListener((obs, o, n) -> updateEffacerState());

        btnAffecter.setOnAction(e -> ajouter());
        btnModifier.setOnAction(e -> modifier());
        btnSupprimer.setOnAction(e -> supprimer());
        btnEffacer.setOnAction(e -> viderFormulaire());
        btnActualiser.setOnAction(e -> {
            chargerCombos();
            refresh();
        });

        // Ordre ergonomique : [Effacer] [Actualiser] ---- spacer ---- [Supprimer] [Affecter]
        HBox leftActions = ViewHelper.buttonGroup(btnEffacer, btnActualiser);
        HBox rightActions = ViewHelper.buttonGroup(btnModifier, btnSupprimer, btnAffecter);
        HBox buttons = ViewHelper.buttonBar(leftActions, rightActions);
        GridPane.setColumnSpan(buttons, 3);
        grid.add(buttons, 0, 2);

        return grid;
    }

    private TableView<Affectation> buildTable() {
        TableColumn<Affectation, String> colCodeEmp = new TableColumn<>("Code Emp.");
        colCodeEmp.setCellValueFactory(c -> c.getValue().codeempProperty());
        TableColumn<Affectation, String> colEmploye = new TableColumn<>("Employé");
        colEmploye.setCellValueFactory(c -> c.getValue().nomEmployeProperty());
        TableColumn<Affectation, String> colCodeLieu = new TableColumn<>("Code Lieu");
        colCodeLieu.setCellValueFactory(c -> c.getValue().codelieuProperty());
        TableColumn<Affectation, String> colLieu = new TableColumn<>("Lieu");
        colLieu.setCellValueFactory(c -> c.getValue().designationLieuProperty());
        TableColumn<Affectation, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(c -> c.getValue().dateProperty());

        table.getColumns().setAll(colCodeEmp, colEmploye, colCodeLieu, colLieu, colDate);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(320);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean hasSelection = sel != null;
            btnModifier.setDisable(!hasSelection);
            btnSupprimer.setDisable(!hasSelection);
            btnAffecter.setDisable(hasSelection);
            clearErrors();
            if (hasSelection) {
                // Enregistrer la clé originale pour le modify/supprimer
                origCodeemp = sel.getCodeemp();
                origCodelieu = sel.getCodelieu();
                try {
                    origDate = LocalDate.parse(sel.getDate(), ISO);
                } catch (Exception e) {
                    origDate = null;
                }
                selectEmploye(sel.getCodeemp());
                selectLieu(sel.getCodelieu());
                try {
                    datePicker.setValue(LocalDate.parse(sel.getDate(), ISO));
                } catch (Exception ignored) {
                }
            } else {
                origCodeemp = null;
                origCodelieu = null;
                origDate = null;
            }
        });
        return table;
    }

    private void selectEmploye(String code) {
        for (Employe e : cbEmploye.getItems()) {
            if (e.getCodeemp().equals(code)) {
                cbEmploye.setValue(e);
                return;
            }
        }
    }

    private void selectLieu(String code) {
        for (Lieu l : cbLieu.getItems()) {
            if (l.getCodelieu().equals(code)) {
                cbLieu.setValue(l);
                return;
            }
        }
    }

    /** Appelé depuis MainApp lorsqu'on navigue vers l'onglet Affectations. */
    public void refreshCombos() {
        chargerCombos();
    }

    private void chargerCombos() {
        CompletableFuture.runAsync(() -> {
            try {
                List<Map<String, Object>> employes = api.getList("/employes");
                List<Map<String, Object>> lieux = api.getList("/lieux");
                Platform.runLater(() -> {
                    cbEmploye.getItems().setAll(employes.stream()
                            .map(e -> new Employe(str(e.get("codeemp")), str(e.get("nom")), str(e.get("prenom")), str(e.get("poste"))))
                            .toList());
                    cbLieu.getItems().setAll(lieux.stream()
                            .map(l -> new Lieu(str(l.get("codelieu")), str(l.get("designation")), str(l.get("province"))))
                            .toList());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> ViewHelper.error("Erreur : " + ex.getMessage()));
            }
        });
    }

    private void ajouter() {
        Employe emp = cbEmploye.getValue();
        Lieu lieu = cbLieu.getValue();
        LocalDate date = datePicker.getValue();

        // Validation visuelle
        boolean valid = true;
        if (emp == null) { setFieldError(cbEmploye); valid = false; } else { clearFieldError(cbEmploye); }
        if (lieu == null) { setFieldError(cbLieu); valid = false; } else { clearFieldError(cbLieu); }
        if (date == null) { setFieldError(datePicker); valid = false; } else { clearFieldError(datePicker); }
        if (!valid) return;

        runAsync(() -> {
            Map<String, Object> body = Map.of(
                    "codeemp", emp.getCodeemp(),
                    "codelieu", lieu.getCodelieu(),
                    "date", date.format(ISO));
            api.post("/affectations", body);
        }, () -> {
            viderFormulaire();
            refresh();
            ViewHelper.info("Affectation créée avec succès.");
        });
    }

    private void modifier() {
        if (origCodeemp == null || origCodelieu == null || origDate == null) return;

        Employe emp = cbEmploye.getValue();
        Lieu lieu = cbLieu.getValue();
        LocalDate date = datePicker.getValue();

        // Validation visuelle
        boolean valid = true;
        if (emp == null) { setFieldError(cbEmploye); valid = false; } else { clearFieldError(cbEmploye); }
        if (lieu == null) { setFieldError(cbLieu); valid = false; } else { clearFieldError(cbLieu); }
        if (date == null) { setFieldError(datePicker); valid = false; } else { clearFieldError(datePicker); }
        if (!valid) return;

        String path = "/affectations/" + ApiClient.encode(origCodeemp) + "/"
                + ApiClient.encode(origCodelieu) + "/" + origDate.format(ISO);
        runAsync(() -> {
            Map<String, Object> body = Map.of(
                    "codeemp", emp.getCodeemp(),
                    "codelieu", lieu.getCodelieu(),
                    "date", date.format(ISO));
            api.put(path, body);
        }, () -> {
            viderFormulaire();
            refresh();
            ViewHelper.info("Affectation modifiée avec succès.");
        });
    }

    private void supprimer() {
        if (origCodeemp == null || origCodelieu == null || origDate == null) return;
        if (!ViewHelper.confirm("Confirmer la suppression de cette affectation ?")) return;
        runAsync(() -> api.delete("/affectations/" + ApiClient.encode(origCodeemp) + "/"
                + ApiClient.encode(origCodelieu) + "/" + origDate.format(ISO)), () -> {
            viderFormulaire();
            refresh();
            ViewHelper.info("Affectation supprimee avec succes.");
        });
    }

    public void refresh() {
        CompletableFuture.runAsync(() -> {
            try {
                List<Map<String, Object>> affectations = api.getList("/affectations");
                Platform.runLater(() -> {
                    data.clear();
                    for (Map<String, Object> a : affectations) {
                        Affectation aff = new Affectation();
                        aff.setCodeemp(str(a.get("codeemp")));
                        aff.setNomEmploye(str(a.get("nomEmploye")));
                        aff.setCodelieu(str(a.get("codelieu")));
                        aff.setDesignationLieu(str(a.get("designationLieu")));
                        aff.setDate(str(a.get("date")));
                        data.add(aff);
                    }
                });
            } catch (Exception ex) {
                Platform.runLater(() -> ViewHelper.error("Erreur : " + ex.getMessage()));
            }
        });
    }

    private void updateEffacerState() {
        boolean empty = cbEmploye.getValue() == null
                && cbLieu.getValue() == null
                && datePicker.getValue() == null;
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
        clearFieldError(cbEmploye);
        clearFieldError(cbLieu);
        clearFieldError(datePicker);
    }

    private void viderFormulaire() {
        cbEmploye.setValue(null);
        cbLieu.setValue(null);
        datePicker.setValue(null);
        table.getSelectionModel().clearSelection();
        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        btnAffecter.setDisable(false);
        btnEffacer.setDisable(true);
        clearErrors();
        origCodeemp = null;
        origCodelieu = null;
        origDate = null;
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

    @FunctionalInterface
    private interface ApiCall {
        void run() throws Exception;
    }
}
