package com.kai.ketintang.gui.component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Superclass abstrak untuk seluruh panel halaman konten pada dashboard KAI.
 * Menerapkan Abstraction, Inheritance, dan Polymorphism (refreshData()).
 */
public abstract class BaseKaiPanel extends JPanel {

    protected BaseKaiPanel() {
        this(16, 24, 28);
    }

    protected BaseKaiPanel(int verticalGap, int padVertical, int padHorizontal) {
        setLayout(new BorderLayout(0, verticalGap));
        setBackground(KaiTheme.BG_LIGHT);
        setBorder(new EmptyBorder(padVertical, padHorizontal, padVertical, padHorizontal));
    }

    /**
     * Kontrak polimorfik agar MainDashboardFrame dapat memperbarui panel aktif
     * tanpa percabangan tipe kelas (if-else instanceof).
     */
    public abstract void refreshData();

    protected JPanel createTitleBlock(String titleText, JLabel subtitleLabel, int titleSize) {
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        titlePanel.setBackground(KaiTheme.BG_LIGHT);
        JLabel title = new JLabel(titleText);
        title.setFont(KaiTheme.fontBold(titleSize));
        title.setForeground(KaiTheme.KAI_BLUE);
        subtitleLabel.setFont(titleSize >= 24 ? KaiTheme.FONT_SUBTITLE : KaiTheme.FONT_SMALL);
        subtitleLabel.setForeground(KaiTheme.TEXT_MUTED);
        titlePanel.add(title);
        titlePanel.add(subtitleLabel);
        return titlePanel;
    }

    protected JScrollPane createCleanScrollPane(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(KaiTheme.BG_LIGHT);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }
}

