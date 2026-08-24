package com.gestion.client.ui;

import com.gestion.client.api.ApiClient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Panneau CRUD Lieux avec recherche, validation, export CSV et design moderne.
 */
public class LieuPanel extends JPanel implements MainFrame.ActivePanel {

    private final ApiClient api;
    private final StatusBar statusBar;

    private final JTextField txtCode = new JTextField(10);
    private final JTextField txtDesignation = new JTextField(20);
    private final JTextField txtProvince = new JTextField(15);
    private final JTextField txtRecherche = new JTextField(15);

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"Code", "Désignation", "Province"}, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false;
                }
            };
    private final JTable table = new JTable(tableModel);

    public LieuPanel(ApiClient api, StatusBar statusBar) {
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
        TableHelper.enhance(table, this, this::refresh, "lieux");

        JPanel tableBottom = new JPanel(new BorderLayout());
        tableBottom.setBackground(Theme.BG_PANEL);
        tableBottom.add(TableHelper.createRowCounter(table), BorderLayout.WEST);

        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        tablePanel.add(tableBottom, BorderLayout.SOUTH);
        add(tablePanel, BorderLayout.CENTER);

        add(buildBottomPanel(), BorderLayout.SOUTH);

        // Raccourci Ctrl+F pour la recherche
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
                txtDesignation.setText(tableModel.getValueAt(row, 1).toString());
                txtProvince.setText(tableModel.getValueAt(row, 2).toString());
            }
        });

        // Tooltips
        txtCode.setToolTipText("Code du lieu (max 10 caractères, obligatoire)");
        txtDesignation.setToolTipText("Désignation du lieu (max 100 caractères, obligatoire)");
        txtProvince.setToolTipText("Province du lieu");
        txtRecherche.setToolTipText("Rechercher par code, désignation ou province");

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
        txtDesignation.setText("");
        txtProvince.setText("");
        table.clearSelection();
    }

    // ========================= FORMULAIRE =========================

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(Theme.titledPanelBorder("Informations du lieu"));
        panel.setBackground(Theme.BG_PANEL);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        c.gridx = 0; c.gridy = 0; c.weightx = 0; panel.add(styledLabel("Code * :"), c);
        c.gridx = 1; c.weightx = 0.3; Theme.styleField(txtCode); panel.add(txtCode, c);
        c.gridx = 2; c.weightx = 0; panel.add(styledLabel("Désignation * :"), c);
        c.gridx = 3; c.weightx = 0.4; Theme.styleField(txtDesignation); panel.add(txtDesignation, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0; panel.add(styledLabel("Province :"), c);
        c.gridx = 1; c.weightx = 0.3; Theme.styleField(txtProvince); panel.add(txtProvince, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 4; c.weightx = 1;
        panel.add(buildButtonPanel(), c);

        return panel;
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panel.setBackground(Theme.BG_PANEL);

        JButton btnAjouter = createStyledButton("Ajouter", Theme.SUCCESS, "Ajouter un nouveau lieu");
        JButton btnModifier = createStyledButton("Modifier", Theme.PRIMARY, "Modifier le lieu selectionne");
        JButton btnSupprimer = createStyledButton("Supprimer", Theme.DANGER, "Supprimer le lieu selectionne");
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
        panel.setBorder(Theme.titledPanelBorder("Recherche"));
        panel.setBackground(Theme.BG_PANEL);

        Theme.styleField(txtRecherche);
        txtRecherche.setPreferredSize(new Dimension(180, Theme.FIELD_HEIGHT));

        JButton btnChercher = createStyledButton("Rechercher", Theme.PRIMARY, "Rechercher (Ctrl+F)");
        JButton btnTout = createStyledButton("Tout afficher", Theme.INFO, "Afficher tous les lieux");

        btnChercher.addActionListener(e -> rechercher());
        btnTout.addActionListener(e -> refresh());

        // Recherche en temps réel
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
        FormValidator.requireNotEmpty(r, txtDesignation.getText(), "Désignation");
        FormValidator.maxLength(r, txtDesignation.getText(), 100, "Désignation");
        if (!FormValidator.validateOrShow(this, r)) return;

        try {
            Map<String, Object> body = Map.of(
                    "codelieu", txtCode.getText().trim(),
                    "designation", txtDesignation.getText().trim(),
                    "province", txtProvince.getText().trim());
            statusBar.showLoading("Ajout du lieu...");
            api.post("/lieux", body);
            viderFormulaire();
            refresh();
            statusBar.showSuccess("Lieu ajouté avec succès.");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    private void modifier() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez ou saisissez un code lieu.");
            return;
        }

        FormValidator.Result r = new FormValidator.Result();
        FormValidator.requireNotEmpty(r, txtDesignation.getText(), "Désignation");
        FormValidator.maxLength(r, txtDesignation.getText(), 100, "Désignation");
        if (!FormValidator.validateOrShow(this, r)) return;

        try {
            Map<String, Object> body = Map.of(
                    "codelieu", code,
                    "designation", txtDesignation.getText().trim(),
                    "province", txtProvince.getText().trim());
            statusBar.showLoading("Modification en cours...");
            api.put("/lieux/" + ApiClient.encode(code), body);
            viderFormulaire();
            refresh();
            statusBar.showSuccess("Lieu modifié avec succès.");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    private void supprimer() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez ou saisissez un code lieu.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer la suppression du lieu " + code + " ?",
                "Confirmation de suppression", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            statusBar.showLoading("Suppression...");
            api.delete("/lieux/" + ApiClient.encode(code));
            viderFormulaire();
            refresh();
            statusBar.showSuccess("Lieu supprimé.");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    private void rechercher() {
        try {
            String terme = txtRecherche.getText().trim();
            List<Map<String, Object>> lieux = api.getList("/lieux");
            tableModel.setRowCount(0);

            int count = 0;
            for (Map<String, Object> l : lieux) {
                String code = str(l.get("codelieu")).toLowerCase();
                String designation = str(l.get("designation")).toLowerCase();
                String province = str(l.get("province")).toLowerCase();
                String termLower = terme.toLowerCase();

                if (terme.isEmpty() || code.contains(termLower)
                        || designation.contains(termLower) || province.contains(termLower)) {
                    tableModel.addRow(new Object[]{
                            str(l.get("codelieu")), str(l.get("designation")), str(l.get("province"))
                    });
                    count++;
                }
            }
            statusBar.showInfo(count + " résultat(s) trouvé(s).");
        } catch (Exception ex) {
            statusBar.showError(ex.getMessage());
            erreur(ex);
        }
    }

    // ========================= REMPLISSAGE TABLE =========================

    public void refresh() {
        try {
            List<Map<String, Object>> lieux = api.getList("/lieux");
            tableModel.setRowCount(0);
            for (Map<String, Object> l : lieux) {
                tableModel.addRow(new Object[]{
                        str(l.get("codelieu")), str(l.get("designation")), str(l.get("province"))
                });
            }
            statusBar.setConnected(true);
        } catch (Exception ex) {
            statusBar.setConnected(false);
            statusBar.showError("Erreur de connexion : " + ex.getMessage());
        }
    }

    // ========================= THEME =========================

    public void updateTheme() {
        setBackground(Theme.cBgMain());
        Theme.styleTable(table);
        Theme.styleField(txtCode);
        Theme.styleField(txtDesignation);
        Theme.styleField(txtProvince);
        Theme.styleField(txtRecherche);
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
