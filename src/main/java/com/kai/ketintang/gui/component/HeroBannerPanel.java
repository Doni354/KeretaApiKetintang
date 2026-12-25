package com.kai.ketintang.gui.component;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Hero banner kontekstual bersih dengan gradasi warna KAI untuk MainDashboardFrame.
 */
public class HeroBannerPanel extends JPanel {
    private String activeTitle = "Beranda";
    private String subtitle = "Pilih layanan Kereta Lokal Jawa Timur atau Antarkota untuk memulai pemesanan.";

    public HeroBannerPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(800, 112));
        setMinimumSize(new Dimension(520, 112));
    }

    public void setContext(String title, String subtitle) {
        this.activeTitle = title == null ? "" : title;
        this.subtitle = subtitle == null ? "" : subtitle;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setClip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));

        g.setPaint(new GradientPaint(0, 0, KaiTheme.KAI_NAVY, getWidth(), getHeight(), KaiTheme.KAI_BLUE));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(KaiTheme.KAI_ORANGE);
        g.fillRoundRect(24, 16, 4, 17, 3, 3);
        g.setFont(KaiTheme.FONT_BADGE);
        g.setColor(new Color(255, 205, 167));
        String upperTitle = activeTitle.toUpperCase();
        g.drawString(upperTitle, 36, 29);

        int pillX = 36 + g.getFontMetrics().stringWidth(upperTitle) + 14;
        g.setColor(new Color(255, 255, 255, 32));
        g.fillRoundRect(pillX, 15, 102, 20, 10, 10);
        g.setColor(new Color(240, 247, 255));
        g.setFont(KaiTheme.fontPlain(10));
        g.drawString("KAI Jawa Timur", pillX + 12, 29);

        g.setFont(KaiTheme.fontBold(19));
        g.setColor(Color.WHITE);
        g.drawString("Perjalanan Nyaman Bersama KAI Jawa Timur", 24, 60);
        g.setFont(KaiTheme.FONT_SMALL);
        g.setColor(new Color(228, 239, 252));
        String fittedSubtitle = fitText(g, subtitle, Math.max(220, getWidth() - 64));
        g.drawString(fittedSubtitle, 24, 84);
        g.dispose();

        Graphics2D border = (Graphics2D) graphics.create();
        border.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        border.setColor(KaiTheme.BORDER_SOFT);
        border.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        border.dispose();
    }

    private static String fitText(Graphics2D g, String text, int maxWidth) {
        String fitted = text == null ? "" : text;
        FontMetrics metrics = g.getFontMetrics();
        while (fitted.length() > 1 && metrics.stringWidth(fitted) > maxWidth) {
            fitted = fitted.substring(0, fitted.length() - 2) + "\u2026";
        }
        return fitted;
    }
}
