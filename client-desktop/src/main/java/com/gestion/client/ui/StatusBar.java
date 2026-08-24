package com.gestion.client.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Barre de statut en bas de la fenetre principale.
 * Affiche l'etat de connexion, des messages contextuels, et l'heure.
 */
public class StatusBar extends JPanel {

    private final JLabel lblStatus;
    private final JLabel lblMessage;
    private final JLabel lblTime;
    private final Timer clockTimer;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public StatusBar() {
        setLayout(new BorderLayout(10, 0));
        setBorder(new EmptyBorder(4, 12, 4, 12));
        setBackground(Theme.cBgStatusBar());
        setPreferredSize(new Dimension(0, 28));

        lblStatus = createLabel("O Deconnecte", Theme.DANGER);
        lblMessage = createLabel("", Color.WHITE);
        lblTime = createLabel("", new Color(0xAA, 0xAA, 0xAA));

        add(lblStatus, BorderLayout.WEST);
        add(lblMessage, BorderLayout.CENTER);
        add(lblTime, BorderLayout.EAST);

        // Horloge mise a jour chaque seconde
        clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();
        updateClock();
    }

    /** Met a jour l'indicateur de connexion. */
    public void setConnected(boolean connected) {
        if (connected) {
            lblStatus.setText("O Connecte a l'API");
            lblStatus.setForeground(Theme.SUCCESS);
        } else {
            lblStatus.setText("O Deconnecte");
            lblStatus.setForeground(Theme.DANGER);
        }
    }

    /** Affiche un message temporaire. */
    public void showMessage(String msg, Color color, int ms) {
        lblMessage.setText(msg);
        lblMessage.setForeground(color);
        if (ms > 0) {
            new Timer(ms, e -> lblMessage.setText("")).start();
        }
    }

    public void showError(String msg) {
        showMessage("[!] " + msg, Theme.DANGER, 0);
    }

    public void showSuccess(String msg) {
        showMessage("[OK] " + msg, Theme.SUCCESS, 4000);
    }

    public void showInfo(String msg) {
        showMessage("[i] " + msg, Theme.INFO, 3000);
    }

    public void showLoading(String msg) {
        showMessage("... " + msg, Theme.WARNING, 0);
    }

    /** Met a jour les couleurs lors du changement de theme. */
    public void updateTheme() {
        setBackground(Theme.cBgStatusBar());
        lblTime.setForeground(new Color(0xAA, 0xAA, 0xAA));
    }

    private JLabel createLabel(String text, Color fg) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_STATUS);
        lbl.setForeground(fg);
        return lbl;
    }

    private void updateClock() {
        lblTime.setText(LocalTime.now().format(TIME_FMT));
    }
}
