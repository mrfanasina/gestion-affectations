package com.gestion.client.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Constantes de style avec support light/dark mode.
 * Les methodes dynamiques (prefixed by 'c') retournent la bonne couleur selon ThemeManager.
 */
public final class Theme {

    private Theme() {}

    // ======================== COULEURS COMMUNES ========================

    // — Action —
    public static final Color PRIMARY        = new Color(0x1A, 0x73, 0xE8);
    public static final Color PRIMARY_HOVER  = new Color(0x15, 0x57, 0xB0);
    public static final Color SUCCESS        = new Color(0x0D, 0x9E, 0x6A);
    public static final Color DANGER         = new Color(0xDC, 0x35, 0x45);
    public static final Color WARNING        = new Color(0xFF, 0xA5, 0x00);
    public static final Color INFO           = new Color(0x17, 0xA2, 0xB8);

    // — Police (identique pour les deux modes) —
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_LABEL      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_FIELD      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_TABLE      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_TABLE_HDR  = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_STATUS     = new Font("Segoe UI", Font.PLAIN, 11);

    // — Dimensions —
    public static final int FIELD_HEIGHT     = 30;
    public static final int BUTTON_HEIGHT    = 32;
    public static final int PADDING          = 10;

    // ======================== COULEURS LIGHT ========================

    public static final Color LIGHT_PRIMARY       = new Color(0x1A, 0x73, 0xE8);
    public static final Color LIGHT_BG_MAIN       = new Color(0xF5, 0xF6, 0xFA);
    public static final Color LIGHT_BG_PANEL      = Color.WHITE;
    public static final Color LIGHT_BG_STATUS_BAR = new Color(0x2C, 0x2C, 0x2C);
    public static final Color LIGHT_TEXT_PRIMARY   = new Color(0x33, 0x33, 0x33);
    public static final Color LIGHT_TEXT_SECONDARY = new Color(0x66, 0x66, 0x66);
    public static final Color LIGHT_BORDER_LIGHT   = new Color(0xDD, 0xDD, 0xDD);
    public static final Color LIGHT_TABLE_GRID     = new Color(0xE8, 0xE8, 0xE8);
    public static final Color LIGHT_TABLE_HEADER   = new Color(0xE8, 0xEC, 0xF1);

    // ======================== COULEURS DARK ========================

    public static final Color DARK_PRIMARY       = new Color(0x5B, 0x9B, 0xD5);
    public static final Color DARK_BG_MAIN       = new Color(0x1E, 0x1E, 0x1E);
    public static final Color DARK_BG_PANEL      = new Color(0x2D, 0x2D, 0x2D);
    public static final Color DARK_BG_STATUS_BAR = new Color(0x14, 0x14, 0x14);
    public static final Color DARK_TEXT_PRIMARY   = new Color(0xE0, 0xE0, 0xE0);
    public static final Color DARK_TEXT_SECONDARY = new Color(0xA0, 0xA0, 0xA0);
    public static final Color DARK_BORDER_LIGHT   = new Color(0x44, 0x44, 0x44);
    public static final Color DARK_TABLE_GRID     = new Color(0x3A, 0x3A, 0x3A);
    public static final Color DARK_TABLE_HEADER   = new Color(0x3A, 0x3A, 0x3A);

    // ======================== ALIASES (compatibilite) ========================

    public static final Color BG_MAIN        = LIGHT_BG_MAIN;
    public static final Color BG_PANEL       = LIGHT_BG_PANEL;
    public static final Color BG_STATUS_BAR  = LIGHT_BG_STATUS_BAR;
    public static final Color TEXT_PRIMARY    = LIGHT_TEXT_PRIMARY;
    public static final Color TEXT_SECONDARY  = LIGHT_TEXT_SECONDARY;
    public static final Color TEXT_ON_DARK    = Color.WHITE;
    public static final Color BORDER_LIGHT    = LIGHT_BORDER_LIGHT;
    public static final Color BORDER_FOCUS    = PRIMARY;

    // ======================== COULEURS DYNAMIQUES ========================

    private static boolean isDark() {
        return ThemeManager.get().isDark();
    }

    public static Color cPrimary()       { return isDark() ? DARK_PRIMARY : LIGHT_PRIMARY; }
    public static Color cBgMain()        { return isDark() ? DARK_BG_MAIN : LIGHT_BG_MAIN; }
    public static Color cBgPanel()       { return isDark() ? DARK_BG_PANEL : LIGHT_BG_PANEL; }
    public static Color cBgStatusBar()   { return isDark() ? DARK_BG_STATUS_BAR : LIGHT_BG_STATUS_BAR; }
    public static Color cTextPrimary()   { return isDark() ? DARK_TEXT_PRIMARY : LIGHT_TEXT_PRIMARY; }
    public static Color cTextSecondary() { return isDark() ? DARK_TEXT_SECONDARY : LIGHT_TEXT_SECONDARY; }
    public static Color cBorderLight()   { return isDark() ? DARK_BORDER_LIGHT : LIGHT_BORDER_LIGHT; }
    public static Color cTableGrid()     { return isDark() ? DARK_TABLE_GRID : LIGHT_TABLE_GRID; }
    public static Color cTableHeader()   { return isDark() ? DARK_TABLE_HEADER : LIGHT_TABLE_HEADER; }

    // ======================== BORDERS ========================

    public static Border panelBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cBorderLight(), 1),
                new EmptyBorder(12, 12, 12, 12));
    }

    public static Border titledPanelBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(cBorderLight(), 1),
                "  " + title + "  ");
    }

    // ======================== STYLE BOUTON ========================

    public static void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(FONT_BUTTON);
        btn.setPreferredSize(new Dimension(120, BUTTON_HEIGHT));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                new EmptyBorder(4, 12, 4, 12)));
        btn.setOpaque(true);
    }

    // ======================== STYLE CHAMP ========================

    public static void styleField(JTextField field) {
        field.setFont(FONT_FIELD);
        field.setBackground(cBgPanel());
        field.setForeground(cTextPrimary());
        field.setCaretColor(cTextPrimary());
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, FIELD_HEIGHT));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cBorderLight(), 1),
                new EmptyBorder(4, 8, 4, 8)));
    }

    // ======================== STYLE TABLEAU ========================

    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setBackground(cBgPanel());
        table.setForeground(cTextPrimary());
        table.setRowHeight(28);
        table.setGridColor(cTableGrid());
        table.setSelectionBackground(cPrimary());
        table.setSelectionForeground(Color.WHITE);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TABLE_HDR);
        header.setBackground(cTableHeader());
        header.setForeground(cTextPrimary());
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 35));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, cPrimary()));
    }

    // ======================== STYLE PANEL ========================

    public static void stylePanel(JPanel panel) {
        panel.setBackground(cBgMain());
    }

    public static void styleInnerPanel(JPanel panel) {
        panel.setBackground(cBgPanel());
    }

    public static void styleLabel(JLabel lbl) {
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(cTextPrimary());
    }

    // ======================== THEME GLOBAL ========================

    public static void applyGlobalDefaults() {
        ThemeManager.get().applyTheme();
    }
}
