package com.gestion.client.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.text.MessageFormat;
import java.util.function.Consumer;

/**
 * Utilitaire pour enrichir les JTable : menu contextuel, compteur, tri, double-clic.
 */
public final class TableHelper {

    private TableHelper() {}

    /**
     * Enrichit un JTable avec :
     * - menu contextuel clic droit (Copier ligne, Export CSV, Imprimer, Rafraîchir)
     * - tri par colonnes
     * - compteur de lignes dans un label
     * @param table       le JTable à enrichir
     * @param panel       le panel parent pour le refresh
     * @param refreshAction  action de rafraîchissement
     * @param tableTitle  titre du tableau (pour l'export et l'impression)
     */
    public static void enhance(JTable table, JPanel panel, Runnable refreshAction, String tableTitle) {
        // Tri par colonnes
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>((DefaultTableModel) table.getModel());
        table.setRowSorter(sorter);

        // Menu contextuel clic droit
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));

        JMenuItem itemCopy = styledMenuItem("Copier la ligne");
        JMenuItem itemCopyAll = styledMenuItem("Copier tout");
        JMenuItem itemExport = styledMenuItem("Export CSV");
        JMenuItem itemPrint = styledMenuItem("Imprimer");
        JMenuItem itemRefresh = styledMenuItem("Rafraichir");

        itemCopy.addActionListener(e -> copyRow(table));
        itemCopyAll.addActionListener(e -> copyAll(table));
        itemExport.addActionListener(e -> CsvExporter.export(panel, table, tableTitle));
        itemPrint.addActionListener(e -> printTable(table, tableTitle));
        itemRefresh.addActionListener(e -> refreshAction.run());

        popup.add(itemCopy);
        popup.add(itemCopyAll);
        popup.addSeparator();
        popup.add(itemExport);
        popup.add(itemPrint);
        popup.addSeparator();
        popup.add(itemRefresh);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                showPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                showPopup(e);
            }

            private void showPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0 && !table.isRowSelected(row)) {
                        table.setRowSelectionInterval(row, row);
                    }
                    popup.show(table, e.getX(), e.getY());
                }
            }
        });

        // Double-clic = copier la ligne
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    copyRow(table);
                }
            }
        });
    }

    /**
     * Crée un label compteur de lignes à placer sous un tableau.
     */
    public static JLabel createRowCounter(JTable table) {
        JLabel counter = new JLabel("0 ligne(s)");
        counter.setFont(Theme.FONT_STATUS);
        counter.setForeground(Theme.TEXT_SECONDARY);
        counter.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 0));

        // Met à jour le compteur quand le modèle change
        table.getModel().addTableModelListener(e -> {
            int count = table.getRowCount();
            counter.setText(count + " ligne" + (count > 1 ? "s" : ""));
        });

        // Aussi mettre à jour quand le tri change
        table.getRowSorter().addRowSorterListener(e -> {
            SwingUtilities.invokeLater(() -> {
                int count = table.getRowCount();
                counter.setText(count + " ligne" + (count > 1 ? "s" : ""));
            });
        });

        return counter;
    }

    // ========================= ACTIONS =========================

    /** Copie la ligne sélectionnée dans le presse-papier. */
    private static void copyRow(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) return;

        StringBuilder sb = new StringBuilder();
        for (int col = 0; col < table.getColumnCount(); col++) {
            if (col > 0) sb.append("\t");
            Object val = table.getValueAt(row, col);
            sb.append(val == null ? "" : val.toString());
        }

        StringSelection selection = new StringSelection(sb.toString());
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, null);
    }

    /** Copie tout le tableau dans le presse-papier. */
    private static void copyAll(JTable table) {
        StringBuilder sb = new StringBuilder();
        // En-têtes
        for (int col = 0; col < table.getColumnCount(); col++) {
            if (col > 0) sb.append("\t");
            sb.append(table.getColumnName(col));
        }
        sb.append("\n");
        // Données
        for (int row = 0; row < table.getRowCount(); row++) {
            for (int col = 0; col < table.getColumnCount(); col++) {
                if (col > 0) sb.append("\t");
                Object val = table.getValueAt(row, col);
                sb.append(val == null ? "" : val.toString());
            }
            sb.append("\n");
        }

        StringSelection selection = new StringSelection(sb.toString());
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, null);
    }

    /** Imprime le tableau. */
    public static void printTable(JTable table, String title) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Impression - " + title);

        Printable printable = (graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

            // Titre
            g2d.setFont(Theme.FONT_TITLE);
            g2d.drawString(title, 10, 20);

            // Tableau
            table.print(g2d);

            return Printable.PAGE_EXISTS;
        };

        job.setPrintable(printable);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(table, "Erreur d'impression : " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static JMenuItem styledMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(Theme.FONT_LABEL);
        item.setForeground(Theme.TEXT_PRIMARY);
        item.setPreferredSize(new Dimension(180, 26));
        return item;
    }
}
