package com.gestion.client.ui;

import com.gestion.client.api.ApiClient;

import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

/**
 * Fenêtre principale à onglets avec barre de menu, barre de statut et thème moderne.
 */
public class MainFrame extends JFrame {

    private final ApiClient api;
    private final StatusBar statusBar;
    private final JTabbedPane tabs;
    private EmployePanel employePanel;
    private LieuPanel lieuPanel;
    private AffectationPanel affectationPanel;
    private JMenu menuDarkMode;

    public MainFrame() {
        super("Gestion des Affectations des Employés");
        api = new ApiClient();

        // Thème global
        Theme.applyGlobalDefaults();

        // Barre de statut
        statusBar = new StatusBar();

        // Onglets
        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        employePanel = new EmployePanel(api, statusBar);
        lieuPanel = new LieuPanel(api, statusBar);
        affectationPanel = new AffectationPanel(api, statusBar);

        tabs.addTab(" Employes", employePanel);
        tabs.addTab(" Lieux", lieuPanel);
        tabs.addTab(" Affectations", affectationPanel);

        // Rafraîchir les données des autres onglets quand on change d'onglet
        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            Component comp = tabs.getComponentAt(idx);
            if (comp == affectationPanel) affectationPanel.refresh();
            else if (comp == employePanel) employePanel.refresh();
            else if (comp == lieuPanel) lieuPanel.refresh();
        });

        // Barre de menu
        setJMenuBar(buildMenuBar());

        // Raccourcis clavier globaux
        setupKeyBindings();

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 660);
        setMinimumSize(new Dimension(780, 520));
        setLocationRelativeTo(null);

        // Listener pour le changement de theme
        ThemeManager.get().addListener(this::onThemeChanged);

        // Vérifier la connexion au démarrage
        checkConnection();
    }

    // ========================= BARRE DE MENU =========================

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setFont(Theme.FONT_LABEL);
        menuBar.setBackground(Theme.cBgPanel());
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.cBorderLight()));

        // — Menu Fichier —
        JMenu menuFichier = new JMenu("Fichier");
        menuFichier.setMnemonic(KeyEvent.VK_F);

        JMenuItem itemExporter = createMenuItem("Exporter en CSV", KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK);
        JMenuItem itemImprimer = createMenuItem("Imprimer", KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK);
        menuFichier.add(itemExporter);
        menuFichier.add(itemImprimer);
        menuFichier.addSeparator();

        JMenuItem itemQuitter = createMenuItem("Quitter", KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK);
        menuFichier.add(itemQuitter);

        // — Menu Édition —
        JMenu menuEdition = new JMenu("Edition");
        menuEdition.setMnemonic(KeyEvent.VK_D);

        JMenuItem itemAjouter = createMenuItem("Ajouter", KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK);
        JMenuItem itemRechercher = createMenuItem("Rechercher", KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK);
        JMenuItem itemEffacer = createMenuItem("Effacer le formulaire", 0, 0);
        menuEdition.add(itemAjouter);
        menuEdition.add(itemRechercher);
        menuEdition.add(itemEffacer);

        // — Menu Affichage —
        JMenu menuAffichage = new JMenu("Affichage");
        menuAffichage.setMnemonic(KeyEvent.VK_A);

        JMenuItem itemEmployes = createMenuItem("Employes", KeyEvent.VK_1, 0);
        JMenuItem itemLieux = createMenuItem("Lieux", KeyEvent.VK_2, 0);
        JMenuItem itemAffectations = createMenuItem("Affectations", KeyEvent.VK_3, 0);
        menuAffichage.add(itemEmployes);
        menuAffichage.add(itemLieux);
        menuAffichage.add(itemAffectations);
        menuAffichage.addSeparator();

        // Toggle Dark Mode
        menuDarkMode = new JMenu("Mode d'affichage");
        JMenuItem itemLight = createMenuItem("Mode clair", 0, 0);
        JMenuItem itemDark = createMenuItem("Mode sombre", 0, 0);
        JMenuItem itemToggle = createMenuItem("Basculer (Ctrl+D)", KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK);
        itemLight.addActionListener(e -> ThemeManager.get().setMode(ThemeManager.Mode.LIGHT));
        itemDark.addActionListener(e -> ThemeManager.get().setMode(ThemeManager.Mode.DARK));
        itemToggle.addActionListener(e -> ThemeManager.get().toggle());
        menuDarkMode.add(itemLight);
        menuDarkMode.add(itemDark);
        menuDarkMode.addSeparator();
        menuDarkMode.add(itemToggle);
        menuAffichage.add(menuDarkMode);

        menuAffichage.addSeparator();
        JMenuItem itemRafraichir = createMenuItem("Tout rafraichir", KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK);
        menuAffichage.add(itemRafraichir);

        // — Menu Aide —
        JMenu menuAide = new JMenu("Aide");
        menuAide.setMnemonic(KeyEvent.VK_H);

        JMenuItem itemRaccourcis = createMenuItem("Raccourcis clavier", 0, 0);
        JMenuItem itemAbout = createMenuItem("A propos", 0, 0);
        menuAide.add(itemRaccourcis);
        menuAide.addSeparator();
        menuAide.add(itemAbout);

        menuBar.add(menuFichier);
        menuBar.add(menuEdition);
        menuBar.add(menuAffichage);
        menuBar.add(menuAide);

        // — Actions —
        itemExporter.addActionListener(e -> exporterCurrentTab());
        itemImprimer.addActionListener(e -> imprimerCurrentTab());
        itemQuitter.addActionListener(e -> System.exit(0));
        itemAjouter.addActionListener(e -> { if (getCurrentPanel() != null) getCurrentPanel().focusSearch(); });
        itemRechercher.addActionListener(e -> { if (getCurrentPanel() != null) getCurrentPanel().focusSearch(); });
        itemEffacer.addActionListener(e -> { if (getCurrentPanel() != null) getCurrentPanel().viderFormulaire(); });
        itemEmployes.addActionListener(e -> tabs.setSelectedIndex(0));
        itemLieux.addActionListener(e -> tabs.setSelectedIndex(1));
        itemAffectations.addActionListener(e -> tabs.setSelectedIndex(2));
        itemRafraichir.addActionListener(e -> toutRafraichir());
        itemRaccourcis.addActionListener(e -> showRaccourcis());
        itemAbout.addActionListener(e -> showAbout());

        return menuBar;
    }

    // ========================= RACCOURCIS CLAVIER =========================

    private void setupKeyBindings() {
        // Ctrl+E : Export CSV
        getKeyStrokeAction(KeyStroke.getKeyStroke(KeyEvent.VK_E, InputEvent.CTRL_DOWN_MASK), () -> exporterCurrentTab());
        // Ctrl+P : Imprimer
        getKeyStrokeAction(KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK), () -> imprimerCurrentTab());
        // Ctrl+R / F5 : Tout rafraîchir
        getKeyStrokeAction(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK), () -> toutRafraichir());
        getKeyStrokeAction(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), () -> toutRafraichir());
        // Ctrl+D : Basculer dark mode
        getKeyStrokeAction(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK), () -> ThemeManager.get().toggle());
        // Ctrl+1/2/3 : Changer d'onglet
        getKeyStrokeAction(KeyStroke.getKeyStroke(KeyEvent.VK_1, InputEvent.CTRL_DOWN_MASK), () -> tabs.setSelectedIndex(0));
        getKeyStrokeAction(KeyStroke.getKeyStroke(KeyEvent.VK_2, InputEvent.CTRL_DOWN_MASK), () -> tabs.setSelectedIndex(1));
        getKeyStrokeAction(KeyStroke.getKeyStroke(KeyEvent.VK_3, InputEvent.CTRL_DOWN_MASK), () -> tabs.setSelectedIndex(2));
    }

    private void getKeyStrokeAction(KeyStroke ks, Runnable action) {
        tabs.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ks, ks.toString());
        tabs.getActionMap().put(ks.toString(), new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
    }

    // ========================= CHANGEMENT DE THEME =========================

    private void onThemeChanged() {
        // Rafraîchir la fenêtre et tous ses composants
        SwingUtilities.updateComponentTreeUI(this);
        getContentPane().setBackground(Theme.cBgMain());

        // Mettre à jour la barre de menu
        JMenuBar mb = getJMenuBar();
        if (mb != null) {
            mb.setBackground(Theme.cBgPanel());
            mb.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.cBorderLight()));
            for (int i = 0; i < mb.getMenuCount(); i++) {
                JMenu menu = mb.getMenu(i);
                if (menu != null) {
                    menu.setForeground(Theme.cTextPrimary());
                    for (int j = 0; j < menu.getItemCount(); j++) {
                        JMenuItem item = menu.getItem(j);
                        if (item != null) {
                            item.setForeground(Theme.cTextPrimary());
                        }
                    }
                }
            }
        }

        // Mettre à jour les onglets
        tabs.setBackground(Theme.cBgMain());
        tabs.setForeground(Theme.cTextPrimary());

        // Mettre à jour la barre de statut
        statusBar.updateTheme();

        // Notifier chaque panneau
        employePanel.updateTheme();
        lieuPanel.updateTheme();
        affectationPanel.updateTheme();
    }

    // ========================= ACTIONS =========================

    private void exporterCurrentTab() {
        Component comp = tabs.getSelectedComponent();
        if (comp instanceof EmployePanel) {
            CsvExporter.export(this, ((EmployePanel) comp).getTable(), "employes");
        } else if (comp instanceof LieuPanel) {
            CsvExporter.export(this, ((LieuPanel) comp).getTable(), "lieux");
        } else if (comp instanceof AffectationPanel) {
            CsvExporter.export(this, ((AffectationPanel) comp).getTable(), "affectations");
        }
    }

    private void imprimerCurrentTab() {
        Component comp = tabs.getSelectedComponent();
        JTable table = null;
        String title = "";
        if (comp instanceof EmployePanel) { table = ((EmployePanel) comp).getTable(); title = "Employes"; }
        else if (comp instanceof LieuPanel) { table = ((LieuPanel) comp).getTable(); title = "Lieux"; }
        else if (comp instanceof AffectationPanel) { table = ((AffectationPanel) comp).getTable(); title = "Affectations"; }
        if (table != null) TableHelper.printTable(table, title);
    }

    private void toutRafraichir() {
        employePanel.refresh();
        lieuPanel.refresh();
        affectationPanel.refresh();
        statusBar.showSuccess("Tous les panneaux ont ete rafraichis.");
    }

    private ActivePanel getCurrentPanel() {
        Component comp = tabs.getSelectedComponent();
        if (comp instanceof ActivePanel) return (ActivePanel) comp;
        return null;
    }

    // ========================= DIALOGS =========================

    private void showAbout() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        panel.setBackground(Theme.cBgPanel());

        JLabel title = new JLabel("Gestion des Affectations");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Theme.cPrimary());
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel version = new JLabel("Version 2.0 — Client Desktop Java Swing");
        version.setFont(Theme.FONT_LABEL);
        version.setForeground(Theme.cTextSecondary());
        version.setHorizontalAlignment(SwingConstants.CENTER);

        JTextArea desc = new JTextArea(
                "Application de gestion des affectations des employs.\n\n" +
                "Backend : Spring Boot 3 / Java 17 / MySQL\n" +
                "Client : Java Swing (JDK standard, aucune dependance externe)\n\n" +
                "Fonctionnalites :\n" +
                "  - CRUD Employes, Lieux et Affectations\n" +
                "  - Recherche en temps reel\n" +
                "  - Filtres et export CSV\n" +
                "  - Raccourcis clavier\n" +
                "  - Impression\n" +
                "  - Mode sombre / clair\n" +
                "  - Validation cote client"
        );
        desc.setFont(new Font("Consolas", Font.PLAIN, 11));
        desc.setEditable(false);
        desc.setBackground(Theme.cBgPanel());
        desc.setForeground(Theme.cTextPrimary());

        panel.add(title, BorderLayout.NORTH);
        panel.add(version, BorderLayout.CENTER);
        panel.add(desc, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, panel, "A propos", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRaccourcis() {
        String raccourcis =
                "Ctrl+E ............ Exporter en CSV\n" +
                "Ctrl+P ............ Imprimer\n" +
                "Ctrl+R / F5 ........ Tout rafraichir\n" +
                "Ctrl+D ............ Basculer mode sombre/clair\n" +
                "Ctrl+1 ............ Onglet Employes\n" +
                "Ctrl+2 ............ Onglet Lieux\n" +
                "Ctrl+3 ............ Onglet Affectations\n" +
                "Ctrl+F ............ Rechercher\n" +
                "Ctrl+N ............ Nouveau\n" +
                "Ctrl+Q ............ Quitter\n" +
                "Clic droit ........ Menu contextuel\n" +
                "Double-clic ....... Copier la ligne\n";

        JTextArea area = new JTextArea(raccourcis);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(Theme.cBgPanel());
        area.setForeground(Theme.cTextPrimary());
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JOptionPane.showMessageDialog(this, area, "Raccourcis clavier", JOptionPane.INFORMATION_MESSAGE);
    }

    // ========================= CONNEXION =========================

    private void checkConnection() {
        statusBar.showLoading("Verification de la connexion...");
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                try { api.getList("/employes"); return true; }
                catch (Exception e) { return false; }
            }
            @Override
            protected void done() {
                try {
                    boolean connected = get();
                    statusBar.setConnected(connected);
                    if (connected) statusBar.showSuccess("Connecte a l'API.");
                    else statusBar.showError("Impossible de contacter l'API (http://localhost:8080/api)");
                } catch (Exception e) {
                    statusBar.setConnected(false);
                    statusBar.showError("Erreur de connexion.");
                }
            }
        };
        worker.execute();
    }

    public StatusBar getStatusBar() { return statusBar; }

    // ========================= HELPER =========================

    private JMenuItem createMenuItem(String text, int keyEvent, int modifiers) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(Theme.FONT_LABEL);
        item.setForeground(Theme.cTextPrimary());
        if (keyEvent != 0) {
            if (modifiers != 0) item.setAccelerator(KeyStroke.getKeyStroke(keyEvent, modifiers));
            else item.setAccelerator(KeyStroke.getKeyStroke(keyEvent, 0));
        }
        return item;
    }

    interface ActivePanel {
        void focusSearch();
        void viderFormulaire();
        void updateTheme();
    }
}
