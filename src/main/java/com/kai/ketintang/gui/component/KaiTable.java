package com.kai.ketintang.gui.component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Tabel terenkapsulasi dengan styling standar KAI Jawa Timur.
 */
public class KaiTable extends JTable {

    public KaiTable(DefaultTableModel model, int rowHeight, int headerFontSize) {
        super(model);
        setRowHeight(rowHeight);
        setFont(KaiTheme.FONT_BODY);
        setGridColor(KaiTheme.GRID_SOFT);
        setShowVerticalLines(false);
        setSelectionBackground(KaiTheme.SELECTION_BG);
        setSelectionForeground(Color.BLACK);

        JTableHeader header = getTableHeader();
        header.setBackground(KaiTheme.KAI_BLUE);
        header.setForeground(Color.WHITE);
        header.setFont(KaiTheme.fontBold(headerFontSize));
        header.setReorderingAllowed(false);
        header.setOpaque(true);
        header.setDefaultRenderer(new HeaderCellRenderer(headerFontSize));
        if (headerFontSize >= 13) {
            header.setPreferredSize(new Dimension(0, 38));
        } else {
            header.setPreferredSize(new Dimension(0, 34));
        }
    }

    public static DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public void applyUniformRenderer(DefaultTableCellRenderer renderer) {
        int col = 0;
        while (col < getColumnCount()) {
            getColumnModel().getColumn(col).setCellRenderer(renderer);
            col++;
        }
    }

    public void centerColumns(int... columnIndices) {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        int i = 0;
        while (i < columnIndices.length) {
            int colIdx = columnIndices[i];
            if (colIdx >= 0 && colIdx < getColumnCount()) {
                getColumnModel().getColumn(colIdx).setCellRenderer(centerRenderer);
            }
            i++;
        }
    }

    public JScrollPane wrapInScrollPane() {
        JScrollPane scrollPane = new JScrollPane(this);
        scrollPane.setBorder(BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT));
        scrollPane.getViewport().setBackground(KaiTheme.SURFACE_WHITE);
        return scrollPane;
    }

    /**
     * Renderer khusus header tabel agar warna latar biru KAI & teks putih
     * tetap tampil konsisten pada Windows Look and Feel.
     */
    private static class HeaderCellRenderer extends DefaultTableCellRenderer {
        private final Font headerFont;

        HeaderCellRenderer(int fontSize) {
            this.headerFont = KaiTheme.fontBold(fontSize);
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setOpaque(true);
            setBackground(KaiTheme.KAI_BLUE);
            setForeground(Color.WHITE);
            setFont(headerFont);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(255, 255, 255, 45)),
                new EmptyBorder(0, 10, 0, 10)
            ));
            return this;
        }
    }

    /**
     * Renderer dasar dengan padding horizontal & warna baris selang-seling.
     */
    public static class AlternatingRowRenderer extends DefaultTableCellRenderer {
        private final int horizontalPad;

        public AlternatingRowRenderer(int horizontalPad) {
            this.horizontalPad = horizontalPad;
        }

        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, horizontalPad, 0, horizontalPad));
            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? KaiTheme.SURFACE_WHITE : KaiTheme.ROW_ALT);
                c.setForeground(KaiTheme.TEXT_TABLE);
            }
            return c;
        }
    }
}

