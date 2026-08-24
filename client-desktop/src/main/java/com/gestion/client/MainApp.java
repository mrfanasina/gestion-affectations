package com.gestion.client;

import com.gestion.client.ui.MainFrame;

import javax.swing.*;

public class MainApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // On garde le look and feel par defaut si indisponible
            }
            new MainFrame().setVisible(true);
        });
    }
}
