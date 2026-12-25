package com.kai.ketintang.gui.component;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Kartu putih bersudut membulat dengan border lembut (reusable di seluruh GUI).
 */
public class RoundedCardPanel extends JPanel {
    private final int cornerRadius;

    public RoundedCardPanel(LayoutManager layout, Border padding) {
        this(layout, padding, KaiTheme.CARD_RADIUS);
    }

    public RoundedCardPanel(LayoutManager layout, Border padding, int cornerRadius) {
        super(layout);
        this.cornerRadius = cornerRadius;
        setOpaque(false);
        if (padding != null) {
            setBorder(padding);
        }
    }

    protected int getCornerRadius() {
        return cornerRadius;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(KaiTheme.SURFACE_WHITE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        g2.setColor(KaiTheme.BORDER_SOFT);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
        g2.dispose();
        super.paintComponent(g);
    }
}

