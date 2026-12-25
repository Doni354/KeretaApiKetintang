package com.kai.ketintang.gui.component;

import javax.swing.border.Border;
import java.awt.*;

/**
 * Kartu rounded dengan strip aksen berwarna di sisi kiri.
 * Mewarisi RoundedCardPanel untuk menerapkan Inheritance & Override paintComponent.
 */
public class AccentCardPanel extends RoundedCardPanel {
    private final Color accentColor;

    public AccentCardPanel(LayoutManager layout, Border padding, Color accentColor) {
        super(layout, padding, KaiTheme.CARD_RADIUS);
        this.accentColor = accentColor != null ? accentColor : KaiTheme.KAI_BLUE;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int radius = getCornerRadius();
        g2.setColor(KaiTheme.SURFACE_WHITE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        g2.setColor(accentColor);
        g2.fillRoundRect(0, 0, 10, getHeight(), radius, radius);
        g2.fillRect(5, 0, 2, getHeight());
        g2.setColor(KaiTheme.SURFACE_WHITE);
        g2.fillRect(5, 1, 6, getHeight() - 2);
        g2.setColor(KaiTheme.BORDER_SOFT);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        g2.dispose();
    }
}

