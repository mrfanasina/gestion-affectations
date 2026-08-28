package com.gestion.clientfx;

import com.gestion.clientfx.api.ApiClient;
import com.gestion.clientfx.ui.AffectationView;
import com.gestion.clientfx.ui.EmployeView;
import com.gestion.clientfx.ui.LieuView;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign.MaterialDesign;

import java.util.LinkedHashMap;
import java.util.Map;

public class MainApp extends Application {

    private static final String DARK_CLASS = "dark-mode";
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private boolean darkMode = false;
    private Node rootNode;

    /* Couleurs icônes (via setIconColor, PAS via CSS inline) */
    private static final Color COLOR_ICON_NORMAL       = Color.web("#94A3B8");
    private static final Color COLOR_ICON_HOVER        = Color.web("#FFFFFF");
    private static final Color COLOR_ICON_ACTIVE       = Color.web("#A5B4FC");
    private static final Color COLOR_ICON_ACTIVE_HOVER = Color.web("#C7D2FE");

    @Override
    public void start(Stage stage) {
        ApiClient api = new ApiClient();

        EmployeView employeView = new EmployeView(api);
        LieuView lieuView = new LieuView(api);
        AffectationView affectationView = new AffectationView(api);

        BorderPane content = new BorderPane();
        this.rootNode = content;
        content.setCenter(scrollable(employeView));
        content.setLeft(buildSidebar(employeView, lieuView, affectationView));

        // StackPane racine pour permettre aux toasts de s'afficher par-dessus
        StackPane root = new StackPane(content);

        activate("Employés");

        Scene scene = new Scene(root, 1180, 720);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        stage.setTitle("Gestion des Affectations des Employés");
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(600);
        stage.show();
    }

    private ScrollPane scrollable(javafx.scene.Node node) {
        if (node instanceof BorderPane bp) {
            bp.getStyleClass().add("content-area");
            bp.setPadding(new Insets(28));
        }
        ScrollPane sp = new ScrollPane(node);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent;");
        return sp;
    }

    /* ================================================================
       SIDEBAR
       ================================================================ */
    private VBox buildSidebar(EmployeView employeView, LieuView lieuView, AffectationView affectationView) {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");

        /* ── Brand ── */
        FontIcon brandIcon = new FontIcon(MaterialDesign.MDI_CROWN);
        brandIcon.setIconSize(22);
        brandIcon.setIconColor(Color.web("#A5B4FC"));

        Text title = new Text("GestionAffect");
        title.getStyleClass().add("sidebar-title");
        title.setFill(Color.WHITE);
        HBox brandBox = new HBox(10, brandIcon, title);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.setPadding(new Insets(0, 0, 4, 20));

        Text subtitle = new Text("...");
        subtitle.getStyleClass().add("sidebar-subtitle");
        subtitle.setFill(Color.web("#7C7A9E"));
        VBox titleBlock = new VBox(2, brandBox, subtitle);
        titleBlock.setPadding(new Insets(0, 0, 16, 0));

        /* ── Séparateur ── */
        Separator sep = new Separator();
        sep.getStyleClass().add("sidebar-separator");

        /* ── Navigation ── */
        Button btnEmployes     = navButton("Employés",     MaterialDesign.MDI_ACCOUNT_MULTIPLE);
        Button btnLieux        = navButton("Lieux",        MaterialDesign.MDI_MAP_MARKER);
        Button btnAffectations = navButton("Affectations", MaterialDesign.MDI_LINK_VARIANT);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        navButtons.put("Employés", btnEmployes);
        navButtons.put("Lieux", btnLieux);
        navButtons.put("Affectations", btnAffectations);

        btnEmployes.setOnAction(e -> {
            switchScreen(btnEmployes, employeView);
            activate("Employés");
            employeView.refresh();
        });
        btnLieux.setOnAction(e -> {
            switchScreen(btnLieux, lieuView);
            activate("Lieux");
            lieuView.refresh();
        });
        btnAffectations.setOnAction(e -> {
            switchScreen(btnAffectations, affectationView);
            activate("Affectations");
            affectationView.refreshCombos();
            affectationView.refresh();
        });

        /* ── Dark mode toggle ── */
        Button themeToggle = themeToggleButton();

        /* ── Footer ── */
        Label footer = new Label("© 2026 GestionAffect");
        footer.getStyleClass().add("sidebar-footer");

        sidebar.getChildren().addAll(
                titleBlock, sep,
                btnEmployes, btnLieux, btnAffectations,
                spacer,
                themeToggle, footer
        );
        sidebar.setAlignment(Pos.TOP_LEFT);
        return sidebar;
    }

    private void switchScreen(Button source, javafx.scene.Node view) {
        if (source.getScene() == null) return;
        StackPane root = (StackPane) source.getScene().getRoot();
        BorderPane content = (BorderPane) root.getChildren().get(0);
        content.setCenter(scrollable(view));
    }

    /* ================================================================
       NAV BUTTON — icône via setIconColor + hover handlers
       ================================================================ */
    private Button navButton(String label, MaterialDesign iconCode) {
        FontIcon icon = new FontIcon(iconCode);
        icon.setIconSize(20);
        icon.setIconColor(COLOR_ICON_NORMAL);

        Button b = new Button("  " + label, icon);
        b.getStyleClass().add("nav-button");
        b.setMaxWidth(Double.MAX_VALUE);

        b.setOnMouseEntered(e -> {
            if (b.getStyleClass().contains("nav-button-active")) {
                icon.setIconColor(COLOR_ICON_ACTIVE_HOVER);
            } else {
                icon.setIconColor(COLOR_ICON_HOVER);
            }
        });
        b.setOnMouseExited(e -> {
            if (b.getStyleClass().contains("nav-button-active")) {
                icon.setIconColor(COLOR_ICON_ACTIVE);
            } else {
                icon.setIconColor(COLOR_ICON_NORMAL);
            }
        });

        b.setUserData(icon);
        return b;
    }

    private void activate(String key) {
        navButtons.forEach((k, btn) -> {
            btn.getStyleClass().remove("nav-button-active");
            FontIcon icon = (FontIcon) btn.getUserData();
            if (k.equals(key)) {
                btn.getStyleClass().add("nav-button-active");
                icon.setIconColor(COLOR_ICON_ACTIVE);
            } else {
                icon.setIconColor(COLOR_ICON_NORMAL);
            }
        });
    }

    /* ================================================================
       DARK MODE TOGGLE
       ================================================================ */
    private Button themeToggleButton() {
        FontIcon themeIcon = new FontIcon(MaterialDesign.MDI_WEATHER_NIGHT);
        themeIcon.setIconSize(16);
        themeIcon.setIconColor(Color.web("#FBBF24"));

        Button btn = new Button("  Mode sombre", themeIcon);
        btn.getStyleClass().add("dark-mode-toggle");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> toggleDarkMode(themeIcon, btn));
        return btn;
    }

    private void toggleDarkMode(FontIcon icon, Button btn) {
        darkMode = !darkMode;
        if (darkMode) {
            rootNode.getStyleClass().add(DARK_CLASS);
            icon.setIconCode(MaterialDesign.MDI_WEATHER_SUNNY);
        } else {
            rootNode.getStyleClass().remove(DARK_CLASS);
            icon.setIconCode(MaterialDesign.MDI_WEATHER_NIGHT);
        }
        icon.setIconSize(16);
        icon.setIconColor(Color.web("#FBBF24"));
        btn.setText(darkMode ? "  Mode clair" : "  Mode sombre");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
