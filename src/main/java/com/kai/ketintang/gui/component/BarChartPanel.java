package com.kai.ketintang.gui.component;

import java.awt.*;

/**
 * Komponen grafik batang horizontal murni Java Swing (Graphics2D).
 * Mewarisi RoundedCardPanel sebagai kartu visualisasi statistik reusable.
 */
public class BarChartPanel extends RoundedCardPanel {
    private final String chartTitle;
    private final Color barColor;
    private String[] labels = new String[0];
    private int[] values = new int[0];
    private int count = 0;

    public BarChartPanel(String chartTitle, Color barColor) {
        super(new BorderLayout(), null);
        this.chartTitle = chartTitle;
        this.barColor = barColor;
    }

    public void setData(String[] labels, int[] values, int count) {
        this.labels = labels == null ? new String[0] : labels;
        this.values = values == null ? new int[0] : values;
        this.count = Math.max(0, count);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Title
        g2.setColor(KaiTheme.KAI_BLUE);
        g2.setFont(KaiTheme.fontBold(14));
        g2.drawString(chartTitle, 18, 28);

        if (count == 0) {
            g2.setColor(KaiTheme.TEXT_MUTED);
            g2.setFont(KaiTheme.fontItalic(13));
            g2.drawString("Belum ada data untuk ditampilkan.", 18, getHeight() / 2);
            g2.dispose();
            return;
        }

        int maxVal = 1;
        int k = 0;
        while (k < count) {
            if (values[k] > maxVal) {
                maxVal = values[k];
            }
            k++;
        }

        int startY = 50;
        int availH = getHeight() - startY - 18;
        int maxShow = Math.min(count, 7);
        int rowH = Math.max(22, availH / Math.max(1, maxShow));
        int labelW = 135;
        int barStartX = labelW + 12;
        int maxBarW = Math.max(40, getWidth() - barStartX - 50);

        int i = 0;
        while (i < maxShow) {
            int y = startY + i * rowH;
            String lbl = labels[i] == null ? "-" : labels[i];
            if (lbl.length() > 17) {
                lbl = lbl.substring(0, 15) + "..";
            }

            g2.setColor(KaiTheme.TEXT_BODY);
            g2.setFont(KaiTheme.FONT_SMALL);
            g2.drawString(lbl, 16, y + (rowH / 2) + 4);

            int barH = Math.min(18, rowH - 8);
            int barY = y + (rowH - barH) / 2;
            int barW = Math.max(4, (int) ((double) values[i] / maxVal * maxBarW));

            g2.setColor(KaiTheme.SURFACE_SUBTLE);
            g2.fillRoundRect(barStartX, barY, maxBarW, barH, 6, 6);

            g2.setColor(barColor);
            g2.fillRoundRect(barStartX, barY, barW, barH, 6, 6);

            g2.setColor(KaiTheme.TEXT_DARK);
            g2.setFont(KaiTheme.FONT_LABEL);
            g2.drawString(String.valueOf(values[i]), barStartX + barW + 8, barY + barH - 4);
            i++;
        }

        g2.dispose();
    }
}

