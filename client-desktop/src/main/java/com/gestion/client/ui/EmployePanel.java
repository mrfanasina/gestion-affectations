package com.gestion.client.ui;

import com.gestion.client.api.ApiClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Panneau CRUD Employés avec recherche, validation, export CSV et design moderne.
 */
public class EmployePanel extends JPanel implements MainFrame.ActivePanel {

    private final ApiClient api;
    private final StatusBar statusBar;

    private final JTextField txtCode = new JTextField(10);
    private final JTextField txtNom = new JTextField(15);
    private final JTextField txtPrenom = new JTextField(15);
    private final JTextField txtPoste = new JTextField(15);
    private final JTextField txtRecherche = new JTextField(15);

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"Code", "Nom", "Prénom", "Poste"}, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false;
                }
            };
    private final JTable table = new JTable(tableModel);

    public EmployePanel(ApiClient api, StatusBar statusBar) {
        this.api = api;
        this.statusBar = statusBar;
        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createEmptyBorder(Theme.PADDING, Theme.PADDING, Theme.PADDING, Theme.PADDING));
        setBackground(Theme.BG_MAIN);

        add(buildFormPanel(), BorderLayout.NORTH);

        // Table enrichie avec tri, menu contextuel, compteur
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Theme.BG_PANEL);
        Theme.styleTable(table);
        TableHelper.enhance(table, this, this::refresh, "employes");

        JPanel tableBottom = new JPanel(new BorderLayout());
        tableBottom.setBackground(Theme.BG_PANEL);
        tableBottom.add(TableHelper.createRowCounter(table), BorderLayout.WEST);

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        tablePanel.add(tableBottom, BorderLayout.SOUTH);
        add(tablePanel, BorderLayout.CENTER);

        add(buildBottomPanel(), BorderLayout.SOUTH);

        // Raccourci clavier : focus sur la recherche
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_F, java.awt.event.InputEvent.CTRL_DOWN_MASK),
                "focusSearch");
        getActionMap().put("focusSearch", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                focusSearch();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                txtCode.setText(tableModel.getValueAt(row, 0).toString());
                txtNom.setText(tableModel.getValueAt(row, 1).toString());
                txtPrenom.setText(tableModel.getValueAt(row, 2).toString());
                txtPoste.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        // Tooltips
        txtCode.setToolTipText("Code de l'employé (max 10 caractères, obligatoire)");
        txtNom.setToolTipText("Nom de famille (max 50 caractères, obligatoire)");
        txtPrenom.setToolTipText("Prénom de l'employé");
        txtPoste.setToolTipText("Poste / fonction de l'employé");
        txtRecherche.setToolTipText("Rechercher par code ou nom (recherche en temps réel)");

        refresh();
    }

    public JTable getTable() { return table; }

    @Override
    public void focusSearch() {
        txtRecherche.requestFocusInWindow();
        txtRecherche.selectAll();
    }

    @Override
    public void viderFormulaire() {
        txtCode.setText("");
        txtNom.setText("");
        txtPrenom.setText("");
        txtPoste.setText("");
        table.clearSelection();
    }

    // ========================= FORMULAIRE =========================

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(Theme.titledPanelBorder("Informations de l'employé"));
        panel.setBackground(Theme.BG_PANEL);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        // Ligne 1
        c.gridx = 0; c.gridy = 0; c.weightx = 0; panel.add(styledLabel("Code * :"), c);
        c.gridx = 1; c.weightx = 0.3; Theme.styleField(txtCode); panel.add(txtCode, c);
        c.gridx = 2; c.weightx = 0; panel.add(styledLabel("Nom * :"), c);
        c.gridx = 3; c.weightx = 0.4; Theme.styleField(txtNom); panel.add(txtNom, c);

        // Ligne 2
        c.gridx = 0; c.gridy = 1; c.weightx = 0; panel.add(styledLabel("Prénom :"), c);
        c.gridx = 1; c.weightx = 0.3; Theme.styleField(txtPrenom); panel.add(txtPrenom, c);
        c.gridx = 2; c.weightx = 0; panel.add(styledLabel("Poste :"), c);
        c.gridx = 3; c.weightx = 0.4; Theme.styleField(txtPoste); panel.add(txtPoste, c);

        // Boutons
        c.gridx = 0; c.gridy = 2; c.gridwidth = 4; c.weightx = 1;
        panel.add(buildButtonPanel(), c);

        return panel;
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panel.setBackground(Theme.BG_PANEL);

        JButton btnAjouter = createStyledButton("Ajouter", Theme.SUCCESS, "Ajouter un nouvel employe (Ctrl+N)");
        JButton btnModifier = createStyledButton("Modifier", Theme.PRIMARY, "Modifier l'employe selectionne");
        JButton btnSupprimer = createStyledButton("Supprimer", Theme.DANGER, "Supprimer l'employe selectionne");
        JButton btnEffacer = createStyledButton("Effacer", Theme.TEXT_SECONDARY, "Effacer le formulaire");

        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnEffacer.addActionListener(e -> viderFormulaire());

        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        panel.add(btnEffacer);

        return panel;
    }

    // ========================= RECHERCHE =========================

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        panel.setBorder(Theme.titledPanelBorder("Recherche par code ou nom"));
        panel.setBackground(Theme.BG_PANEL);

        Theme.styleField(txtRecherche);
        txtRecherche.setPreferredSize(new Dimension(180, Theme.FIELD_HEIGHT));

        JButton btnChercher = createStyledButton("Rechercher", Theme.PRIMARY, "Rechercher (Ctrl+F)");
        JButton btnTout = createStyledButton("Tout afficher", Theme.INFO, "Afficher tous les employés");

        btnChercher.addActionListener(e -> rechercher());
        btnTout.addActionListener(e -> refresh());

        // Recherche en temps réel avec debounce
        txtRecherche.addKeyListener(new java.awt.event.KeyAdapter() {
            private Timer debounceTimer;
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                if (debounceTimer != null) debounceTimer.stop();
                debounceTimer = new Timer(300, ev -> rechercher());
                debounceTimer.setRepeats(false);
                debounceTimer.start();
            }
        });

        panel.add(styledLabel("Terme :"));
        panel.add(txtRecherche);
        panel.add(btnChercher);
        panel.add(btnTout);

        return panel;
    }

    // ========================= ACTIONS CRUD =========================

    private void ajouter() {
        FormValidator.Result r = new FormValidator.Result();
        FormValidator.requireNotEmpty(r, txtCode.getText(), "Code");
        FormValidator.maxLength(r, txtCode.getText(), 10, "Code");
        FormValidator.requireNotEmpty(r, txtNom.getText(), "Nom");
        FormValidator.maxLength(r, txtNom.getText(), 50, "Nom");
        if (!FormValidator.validateOrShow(this, r)) return;

        try {
            Map<String, Object> body = Map.of(
                    "codeemp", txtCode.getText().trim(),
                    "nom", txtNom.getText().trim(),
                    "prenom", txtPrenom.getText().trim(),
                    "poste", txtPoste.getText().trim());
            statusBar.showLoading("Ajout de l'employé...");
            api.post("/employes", body);
            viderFormulaire();
            refresh();
            statusBar.showSuccess("Employé ajouté avec succès.");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    private void modifier() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez ou saisissez un code employé.");
            return;
        }

        FormValidator.Result r = new FormValidator.Result();
        FormValidator.requireNotEmpty(r, txtNom.getText(), "Nom");
        FormValidator.maxLength(r, txtNom.getText(), 50, "Nom");
        if (!FormValidator.validateOrShow(this, r)) return;

        try {
            Map<String, Object> body = Map.of(
                    "codeemp", code,
                    "nom", txtNom.getText().trim(),
                    "prenom", txtPrenom.getText().trim(),
                    "poste", txtPoste.getText().trim());
            statusBar.showLoading("Modification en cours...");
            api.put("/employes/" + ApiClient.encode(code), body);
            viderFormulaire();
            refresh();
            statusBar.showSuccess("Employé modifié avec succès.");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    private void supprimer() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez ou saisissez un code employé.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer la suppression de l'employé " + code + " ?",
                "Confirmation de suppression", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            statusBar.showLoading("Suppression...");
            api.delete("/employes/" + ApiClient.encode(code));
            viderFormulaire();
            refresh();
            statusBar.showSuccess("Employé supprimé.");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    private void rechercher() {
        try {
            String terme = txtRecherche.getText().trim();
            List<Map<String, Object>> employes;
            if (terme.isEmpty()) {
                employes = api.getList("/employes");
            } else {
                employes = api.getList("/employes?q=" + ApiClient.encode(terme));
            }
            remplirTable(employes);
            statusBar.showInfo(employes.size() + " résultat(s) trouvé(s).");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    // ========================= REMPLISSAGE TABLE =========================

    public void refresh() {
        try {
            List<Map<String, Object>> employes = api.getList("/employes");
            remplirTable(employes);
            statusBar.setConnected(true);
        } catch (Exception ex) {
            statusBar.setConnected(false);
            statusBar.showError("Erreur de connexion : " + ex.getMessage());
        }
    }

    private void remplirTable(List<Map<String, Object>> employes) {
        tableModel.setRowCount(0);
        for (Map<String, Object> e : employes) {
            tableModel.addRow(new Object[]{
                    str(e.get("codeemp")), str(e.get("nom")),
                    str(e.get("prenom")), str(e.get("poste"))
            });
        }
    }

    // ========================= THEME =========================

    public void updateTheme() {
        setBackground(Theme.cBgMain());
        Theme.styleTable(table);
        Theme.styleField(txtCode);
        Theme.styleField(txtNom);
        Theme.styleField(txtPrenom);
        Theme.styleField(txtPoste);
        Theme.styleField(txtRecherche);
        // Re-appliquer les borders titrees en reconstruisant le formulaire
        SwingUtilities.updateComponentTreeUI(this);
    }

    // ========================= UTILITAIRES =========================

    private JLabel styledLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_LABEL);
        lbl.setForeground(Theme.cTextPrimary());
        return lbl;
    }

    private JButton createStyledButton(String text, Color bg, String tooltip) {
        JButton btn = new JButton(text);
        Theme.styleButton(btn, bg);
        if (tooltip != null) btn.setToolTipText(tooltip);
        return btn;
    }

    private String str(Object o) {
        return o == null ? "" : o.toString();
    }

    private void erreur(Exception ex) {
        JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
