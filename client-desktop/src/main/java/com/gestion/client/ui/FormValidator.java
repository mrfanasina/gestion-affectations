package com.gestion.client.ui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Validation côté client avec retour visuel des erreurs.
 */
public final class FormValidator {

    private FormValidator() {}

    /** Résultat d'une validation. */
    public static class Result {
        private final List<String> errors = new ArrayList<>();

        public void addError(String msg) { errors.add(msg); }
        public boolean isValid() { return errors.isEmpty(); }
        public List<String> getErrors() { return errors; }

        public String getErrorMessage() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < errors.size(); i++) {
                if (i > 0) sb.append("\n");
                sb.append("• ").append(errors.get(i));
            }
            return sb.toString();
        }
    }

    /** Vérifie qu'un champ n'est pas vide. */
    public static void requireNotEmpty(Result r, String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            r.addError(fieldName + " est obligatoire.");
        }
    }

    /** Vérifie que la longueur ne dépasse pas une limite. */
    public static void maxLength(Result r, String value, int max, String fieldName) {
        if (value != null && value.length() > max) {
            r.addError(fieldName + " ne doit pas dépasser " + max + " caractères.");
        }
    }

    /** Vérifie le format de date (AAAA-MM-JJ). */
    public static void validDate(Result r, String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            r.addError(fieldName + " est obligatoire.");
            return;
        }
        try {
            LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            r.addError(fieldName + " doit être au format AAAA-MM-JJ (ex: 2026-01-15).");
        }
    }

    /** Vérifie que la date n'est pas dans le futur. */
    public static void dateNotFuture(Result r, String value, String fieldName) {
        try {
            LocalDate d = LocalDate.parse(value.trim());
            if (d.isAfter(LocalDate.now())) {
                r.addError(fieldName + " ne peut pas être dans le futur.");
            }
        } catch (DateTimeParseException ignored) {
            // Erreur de format déjà gérée par validDate
        }
    }

    /** Affiche une boîte de dialogue d'erreur avec la liste des erreurs. */
    public static void showErrors(Component parent, Result result) {
        JOptionPane.showMessageDialog(parent,
                result.getErrorMessage(),
                "Erreurs de validation",
                JOptionPane.WARNING_MESSAGE);
    }

    /** Valide et affiche les erreurs. Retourne true si valide. */
    public static boolean validateOrShow(Component parent, Result result) {
        if (result.isValid()) return true;
        showErrors(parent, result);
        return false;
    }
}
