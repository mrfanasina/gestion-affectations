package com.gestion.client.ui;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.Component;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

/**
 * Exporte les données d'un JTable au format CSV.
 */
public final class CsvExporter {

    private CsvExporter() {}

    /**
     * Ouvre un dialog de choix de fichier puis exporte le contenu du tableau.
     * @param parent   composant parent pour le dialog
     * @param table    le JTable à exporter
     * @param fileName nom de fichier suggéré (sans extension)
     */
    public static void export(Component parent, JTable table, String fileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(fileName + ".csv"));
        chooser.setDialogTitle("Exporter en CSV");

        int result = chooser.showSaveDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (FileWriter writer = new FileWriter(file)) {
            TableModel model = table.getModel();

            // En-têtes
            for (int col = 0; col < model.getColumnCount(); col++) {
                if (col > 0) writer.write(";");
                writer.write(escape(model.getColumnName(col)));
            }
            writer.write("\n");

            // Données
            for (int row = 0; row < model.getRowCount(); row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    if (col > 0) writer.write(";");
                    Object val = model.getValueAt(row, col);
                    writer.write(escape(val == null ? "" : val.toString()));
                }
                writer.write("\n");
            }

            JOptionPane.showMessageDialog(parent,
                    "Export terminé : " + file.getAbsolutePath(),
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Erreur lors de l'export : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escape(String s) {
        if (s.contains(";") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
