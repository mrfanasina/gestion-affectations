package com.gestion.client.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Gestionnaire centralise du theme.
 * Singleton qui notifie tous les composants inscrits lors d'un changement de theme.
 */
public final class ThemeManager {

    private static final ThemeManager INSTANCE = new ThemeManager();
    public static ThemeManager get() { return INSTANCE; }

    public enum Mode { LIGHT, DARK }

    private Mode currentMode = Mode.LIGHT;
    private final List<Runnable> listeners = new ArrayList<>();

    private ThemeManager() {}

    /** Retourne le mode actif. */
    public Mode getMode() { return currentMode; }

    /** Indique si on est en mode sombre. */
    public boolean isDark() { return currentMode == Mode.DARK; }

    /** Bascule le mode et notifie tous les listeners. */
    public void toggle() {
        currentMode = (currentMode == Mode.LIGHT) ? Mode.DARK : Mode.LIGHT;
        applyTheme();
        notifyListeners();
    }

    /** Definit un mode et notifie tous les listeners. */
    public void setMode(Mode mode) {
        if (this.currentMode != mode) {
            this.currentMode = mode;
            applyTheme();
            notifyListeners();
        }
    }

    /** Inscrit un listener appele lors du changement de theme. */
    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    private void notifyListeners() {
        for (Runnable r : listeners) {
            r.run();
        }
    }

    /** Applique les couleurs du theme courant aux UIManager globals. */
    public void applyTheme() {
        if (currentMode == Mode.DARK) {
            UIManager.put("Panel.background", Theme.DARK_BG_MAIN);
            UIManager.put("TabbedPane.background", Theme.DARK_BG_MAIN);
            UIManager.put("TabbedPane.selected", Theme.DARK_BG_PANEL);
            UIManager.put("OptionPane.background", Theme.DARK_BG_PANEL);
            UIManager.put("OptionPane.messageForeground", Theme.DARK_TEXT_PRIMARY);
            UIManager.put("Button.font", Theme.FONT_BUTTON);
            UIManager.put("Label.font", Theme.FONT_LABEL);
            UIManager.put("TextField.font", Theme.FONT_FIELD);
            UIManager.put("ScrollPane.background", Theme.DARK_BG_MAIN);
            UIManager.put("Table.background", Theme.DARK_BG_PANEL);
            UIManager.put("Table.foreground", Theme.DARK_TEXT_PRIMARY);
            UIManager.put("Table.selectionBackground", Theme.DARK_PRIMARY);
            UIManager.put("Table.selectionForeground", Color.WHITE);
            UIManager.put("Table.gridColor", Theme.DARK_BORDER_LIGHT);
            UIManager.put("TableHeader.background", new Color(0x3A, 0x3A, 0x3A));
            UIManager.put("TableHeader.foreground", Theme.DARK_TEXT_PRIMARY);
            UIManager.put("MenuBar.background", Theme.DARK_BG_PANEL);
            UIManager.put("Menu.background", Theme.DARK_BG_PANEL);
            UIManager.put("Menu.foreground", Theme.DARK_TEXT_PRIMARY);
            UIManager.put("MenuItem.background", Theme.DARK_BG_PANEL);
            UIManager.put("MenuItem.foreground", Theme.DARK_TEXT_PRIMARY);
            UIManager.put("PopupMenu.background", Theme.DARK_BG_PANEL);
            UIManager.put("PopupMenu.foreground", Theme.DARK_TEXT_PRIMARY);
            UIManager.put("Separator.foreground", Theme.DARK_BORDER_LIGHT);
            UIManager.put("TitledBorder.titleColor", Theme.DARK_TEXT_PRIMARY);
        } else {
            UIManager.put("Panel.background", Theme.BG_MAIN);
            UIManager.put("TabbedPane.background", Theme.BG_MAIN);
            UIManager.put("TabbedPane.selected", Theme.BG_PANEL);
            UIManager.put("OptionPane.background", Theme.BG_PANEL);
            UIManager.put("OptionPane.messageForeground", Theme.TEXT_PRIMARY);
            UIManager.put("Button.font", Theme.FONT_BUTTON);
            UIManager.put("Label.font", Theme.FONT_LABEL);
            UIManager.put("TextField.font", Theme.FONT_FIELD);
            UIManager.put("ScrollPane.background", Theme.BG_MAIN);
            UIManager.put("Table.background", Theme.BG_PANEL);
            UIManager.put("Table.foreground", Theme.TEXT_PRIMARY);
            UIManager.put("Table.selectionBackground", Theme.PRIMARY);
            UIManager.put("Table.selectionForeground", Color.WHITE);
            UIManager.put("Table.gridColor", new Color(0xE8, 0xE8, 0xE8));
            UIManager.put("TableHeader.background", new Color(0xE8, 0xEC, 0xF1));
            UIManager.put("TableHeader.foreground", Theme.TEXT_PRIMARY);
            UIManager.put("MenuBar.background", Theme.BG_PANEL);
            UIManager.put("Menu.background", Theme.BG_PANEL);
            UIManager.put("Menu.foreground", Theme.TEXT_PRIMARY);
            UIManager.put("MenuItem.background", Theme.BG_PANEL);
            UIManager.put("MenuItem.foreground", Theme.TEXT_PRIMARY);
            UIManager.put("PopupMenu.background", Theme.BG_PANEL);
            UIManager.put("PopupMenu.foreground", Theme.TEXT_PRIMARY);
            UIManager.put("Separator.foreground", Theme.BORDER_LIGHT);
            UIManager.put("TitledBorder.titleColor", Theme.TEXT_PRIMARY);
        }
    }
}
