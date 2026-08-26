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
    private Button btnSupprimer;
    private Button btnEffacer;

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

        grid.add(ViewHelper.fieldBlock("Employé", cbEmploye), 0, 0);
        grid.add(ViewHelper.fieldBlock("Lieu", cbLieu), 1, 0);
        grid.add(ViewHelper.fieldBlock("Date", datePicker), 2, 0);

        btnAffecter = ViewHelper.primaryButton("Affecter", Icons.link());
        btnSupprimer = ViewHelper.dangerButton("Supprimer", Icons.delete());
        btnEffacer = ViewHelper.secondaryButton("Effacer", Icons.clear());
        Button btnActualiser = ViewHelper.secondaryButton("Actualiser", Icons.refresh());

        btnSupprimer.setDisable(true);

        btnAffecter.setOnAction(e -> ajouter());
        btnSupprimer.setOnAction(e -> supprimer());
        btnEffacer.setOnAction(e -> viderFormulaire());
        btnActualiser.setOnAction(e -> {
            chargerCombos();
            refresh();
        });

        // Ordre ergonomique : [Effacer] [Actualiser] ---- spacer ---- [Supprimer] [Affecter]
        HBox leftActions = ViewHelper.buttonGroup(btnEffacer, btnActualiser);
        HBox rightActions = ViewHelper.buttonGroup(btnSupprimer, btnAffecter);
        HBox buttons = ViewHelper.buttonBar(leftActions, rightActions);
        GridPane.setColumnSpan(buttons, 3);
        grid.add(buttons, 0, 1);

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
            btnSupprimer.setDisable(!hasSelection);
            btnAffecter.setDisable(hasSelection);
            if (hasSelection) {
                selectEmploye(sel.getCodeemp());
                selectLieu(sel.getCodelieu());
                try {
                    datePicker.setValue(LocalDate.parse(sel.getDate(), ISO));
                } catch (Exception ignored) {
                }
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
        if (emp == null || lieu == null || date == null) {
            ViewHelper.info("Sélectionnez un employé, un lieu et une date.");
            return;
        }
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

    private void supprimer() {
        Employe emp = cbEmploye.getValue();
        Lieu lieu = cbLieu.getValue();
        LocalDate date = datePicker.getValue();
        if (emp == null || lieu == null || date == null) {
            ViewHelper.info("Sélectionnez la ligne à supprimer (employé, lieu, date).");
            return;
        }
        if (!ViewHelper.confirm("Confirmer la suppression de cette affectation ?")) return;
        runAsync(() -> api.delete("/affectations/" + ApiClient.encode(emp.getCodeemp()) + "/"
                + ApiClient.encode(lieu.getCodelieu()) + "/" + date.format(ISO)), () -> {
            viderFormulaire();
            refresh();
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

    private void viderFormulaire() {
        cbEmploye.setValue(null);
        cbLieu.setValue(null);
        datePicker.setValue(null);
        table.getSelectionModel().clearSelection();
        btnSupprimer.setDisable(true);
        btnAffecter.setDisable(false);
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
