package com.gestion.client.ui;

import com.gestion.client.api.ApiClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Panneau CRUD Affectations avec filtres, validation, export CSV et design moderne.
 */
public class AffectationPanel extends JPanel implements MainFrame.ActivePanel {

    private final ApiClient api;
    private final StatusBar statusBar;

    private final JComboBox<String> cbEmploye = new JComboBox<>();
    private final JComboBox<String> cbLieu = new JComboBox<>();
    private final JTextField txtDate = new JTextField(10);

    // Filtres
    private final JComboBox<String> cbFilterEmploye = new JComboBox<>();
    private final JComboBox<String> cbFilterLieu = new JComboBox<>();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"Code Emp.", "Employé", "Code Lieu", "Lieu", "Date"}, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false;
                }
            };
    private final JTable table = new JTable(tableModel);

    public AffectationPanel(ApiClient api, StatusBar statusBar) {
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
        TableHelper.enhance(table, this, this::refresh, "affectations");

        JPanel tableBottom = new JPanel(new BorderLayout());
        tableBottom.setBackground(Theme.BG_PANEL);
        tableBottom.add(TableHelper.createRowCounter(table), BorderLayout.WEST);

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        tablePanel.add(tableBottom, BorderLayout.SOUTH);
        add(tablePanel, BorderLayout.CENTER);

        add(buildBottomPanel(), BorderLayout.SOUTH);

        // Raccourci Ctrl+F pour la recherche/filtre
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
                cbEmploye.setSelectedItem(tableModel.getValueAt(row, 0).toString());
                cbLieu.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                txtDate.setText(tableModel.getValueAt(row, 4).toString());
            }
        });

        // Tooltips
        cbEmploye.setToolTipText("Sélectionnez l'employé à affecter");
        cbLieu.setToolTipText("Sélectionnez le lieu d'affectation");
        txtDate.setToolTipText("Date de l'affectation au format AAAA-MM-JJ");

        chargerCombos();
        refresh();
    }

    public JTable getTable() { return table; }

    @Override
    public void focusSearch() {
        cbFilterEmploye.requestFocusInWindow();
    }

    @Override
    public void viderFormulaire() {
        if (cbEmploye.getItemCount() > 0) cbEmploye.setSelectedIndex(0);
        if (cbLieu.getItemCount() > 0) cbLieu.setSelectedIndex(0);
        txtDate.setText("");
        table.clearSelection();
    }

    // ========================= FORMULAIRE =========================

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(Theme.titledPanelBorder("Nouvelle affectation (employé → lieu, à une date)"));
        panel.setBackground(Theme.BG_PANEL);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        c.gridx = 0; c.gridy = 0; c.weightx = 0; panel.add(styledLabel("Employé * :"), c);
        c.gridx = 1; c.weightx = 0.35; panel.add(cbEmploye, c);
        c.gridx = 2; c.weightx = 0; panel.add(styledLabel("Lieu * :"), c);
        c.gridx = 3; c.weightx = 0.35; panel.add(cbLieu, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0; panel.add(styledLabel("Date (AAAA-MM-JJ) * :"), c);
        c.gridx = 1; c.weightx = 0.35; Theme.styleField(txtDate); panel.add(txtDate, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 4; c.weightx = 1;
        panel.add(buildButtonPanel(), c);

        return panel;
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panel.setBackground(Theme.BG_PANEL);

        JButton btnAjouter = createStyledButton("Affecter", Theme.SUCCESS, "Creer une nouvelle affectation");
        JButton btnSupprimer = createStyledButton("Supprimer", Theme.DANGER, "Supprimer l'affectation selectionnee");
        JButton btnEffacer = createStyledButton("Effacer", Theme.TEXT_SECONDARY, "Effacer le formulaire");
        JButton btnActualiser = createStyledButton("Actualiser", Theme.PRIMARY, "Rafraichir les listes (F5)");

        btnAjouter.addActionListener(e -> ajouter());
        btnSupprimer.addActionListener(e -> supprimer());
        btnEffacer.addActionListener(e -> viderFormulaire());
        btnActualiser.addActionListener(e -> {
            chargerCombos();
            refresh();
        });

        panel.add(btnAjouter);
        panel.add(btnSupprimer);
        panel.add(btnEffacer);
        panel.add(btnActualiser);

        return panel;
    }

    // ========================= FILTRES =========================

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setBorder(Theme.titledPanelBorder("Filtrer les affectations"));
        panel.setBackground(Theme.BG_PANEL);

        cbFilterEmploye.setPreferredSize(new Dimension(130, Theme.FIELD_HEIGHT));
        cbFilterLieu.setPreferredSize(new Dimension(130, Theme.FIELD_HEIGHT));
        cbFilterEmploye.setToolTipText("Filtrer par employé");
        cbFilterLieu.setToolTipText("Filtrer par lieu");

        JButton btnFiltrer = createStyledButton("Filtrer", Theme.PRIMARY, "Appliquer le filtre");
        JButton btnResetFiltre = createStyledButton("Réinitialiser", Theme.INFO, "Réinitialiser les filtres");

        btnFiltrer.addActionListener(e -> appliquerFiltre());
        btnResetFiltre.addActionListener(e -> {
            cbFilterEmploye.setSelectedIndex(0);
            cbFilterLieu.setSelectedIndex(0);
            refresh();
        });

        panel.add(styledLabel("Employé :"));
        panel.add(cbFilterEmploye);
        panel.add(styledLabel("Lieu :"));
        panel.add(cbFilterLieu);
        panel.add(btnFiltrer);
        panel.add(btnResetFiltre);

        return panel;
    }

    // ========================= CHARGEMENT COMBOS =========================

    private void chargerCombos() {
        try {
            // Employés pour le formulaire
            cbEmploye.removeAllItems();
            for (Map<String, Object> e : api.getList("/employes")) {
                String display = str(e.get("codeemp")) + " — " + str(e.get("nom")) + " " + str(e.get("prenom"));
                cbEmploye.addItem(display);
            }

            // Lieux pour le formulaire
            cbLieu.removeAllItems();
            for (Map<String, Object> l : api.getList("/lieux")) {
                String display = str(l.get("codelieu")) + " — " + str(l.get("designation"));
                cbLieu.addItem(display);
            }

            // Filtres (avec option "Tous")
            cbFilterEmploye.removeAllItems();
            cbFilterEmploye.addItem("— Tous —");
            for (Map<String, Object> e : api.getList("/employes")) {
                cbFilterEmploye.addItem(str(e.get("codeemp")));
            }

            cbFilterLieu.removeAllItems();
            cbFilterLieu.addItem("— Tous —");
            for (Map<String, Object> l : api.getList("/lieux")) {
                cbFilterLieu.addItem(str(l.get("codelieu")));
            }
        } catch (Exception ex) {
            statusBar.showError("Erreur chargement des listes : " + ex.getMessage());
        }
    }

    // ========================= FILTRE =========================

    private void appliquerFiltre() {
        try {
            String empFilter = (String) cbFilterEmploye.getSelectedItem();
            String lieuFilter = (String) cbFilterLieu.getSelectedItem();

            StringBuilder url = new StringBuilder("/affectations");
            List<String> params = new java.util.ArrayList<>();

            if (empFilter != null && !empFilter.startsWith("—")) {
                params.add("codeemp=" + ApiClient.encode(empFilter));
            }
            if (lieuFilter != null && !lieuFilter.startsWith("—")) {
                params.add("codelieu=" + ApiClient.encode(lieuFilter));
            }
            if (!params.isEmpty()) {
                url.append("?").append(String.join("&", params));
            }

            List<Map<String, Object>> affectations = api.getList(url.toString());
            remplirTable(affectations);
            statusBar.showInfo(affectations.size() + " affectation(s) affichée(s).");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    // ========================= ACTIONS CRUD =========================

    private void ajouter() {
        String codeempDisplay = (String) cbEmploye.getSelectedItem();
        String codelieuDisplay = (String) cbLieu.getSelectedItem();
        String date = txtDate.getText().trim();

        FormValidator.Result r = new FormValidator.Result();
        if (codeempDisplay == null || codeempDisplay.isEmpty()) {
            r.addError("Sélectionnez un employé.");
        }
        if (codelieuDisplay == null || codelieuDisplay.isEmpty()) {
            r.addError("Sélectionnez un lieu.");
        }
        FormValidator.validDate(r, date, "Date");
        FormValidator.dateNotFuture(r, date, "Date");
        if (!FormValidator.validateOrShow(this, r)) return;

        String codeemp = extractCode(codeempDisplay);
        String codelieu = extractCode(codelieuDisplay);

        try {
            Map<String, Object> body = Map.of("codeemp", codeemp, "codelieu", codelieu, "date", date);
            statusBar.showLoading("Création de l'affectation...");
            api.post("/affectations", body);
            viderFormulaire();
            refresh();
            statusBar.showSuccess("Affectation créée avec succès.");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    private void supprimer() {
        String codeempDisplay = (String) cbEmploye.getSelectedItem();
        String codelieuDisplay = (String) cbLieu.getSelectedItem();
        String date = txtDate.getText().trim();

        if (codeempDisplay == null || codelieuDisplay == null || date.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez la ligne à supprimer (employé, lieu, date).");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer la suppression de cette affectation ?",
                "Confirmation de suppression", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        String codeemp = extractCode(codeempDisplay);
        String codelieu = extractCode(codelieuDisplay);

        try {
            statusBar.showLoading("Suppression...");
            api.delete("/affectations/" + ApiClient.encode(codeemp) + "/"
                    + ApiClient.encode(codelieu) + "/" + ApiClient.encode(date));
            viderFormulaire();
            refresh();
            statusBar.showSuccess("Affectation supprimée.");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    // ========================= REMPLISSAGE TABLE =========================

    public void refresh() {
        try {
            List<Map<String, Object>> affectations = api.getList("/affectations");
            remplirTable(affectations);
            statusBar.setConnected(true);
        } catch (Exception ex) {
            statusBar.setConnected(false);
            statusBar.showError("Erreur de connexion : " + ex.getMessage());
        }
    }

    private void remplirTable(List<Map<String, Object>> affectations) {
        tableModel.setRowCount(0);
        for (Map<String, Object> a : affectations) {
            tableModel.addRow(new Object[]{
                    str(a.get("codeemp")), str(a.get("nomEmploye")),
                    str(a.get("codelieu")), str(a.get("designationLieu")),
                    str(a.get("date"))
            });
        }
    }

    // ========================= THEME =========================

    public void updateTheme() {
        setBackground(Theme.cBgMain());
        Theme.styleTable(table);
        Theme.styleField(txtDate);
        SwingUtilities.updateComponentTreeUI(this);
    }

    // ========================= UTILITAIRES =========================

    /** Extrait le code (avant le tiret) depuis un libelle combo. */
    private String extractCode(String display) {
        if (display == null) return "";
        int dashIdx = display.indexOf("—");
        if (dashIdx > 0) return display.substring(0, dashIdx).trim();
        return display.trim();
    }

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
