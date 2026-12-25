package com.kai.ketintang.gui.component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Kartu KPI / ringkasan angka yang mewarisi AccentCardPanel.
 * Mendukung mode 2 baris (judul + nilai) dan 3 baris (judul + nilai + keterangan).
 */
public class KpiCardPanel extends AccentCardPanel {
    private final JLabel valueLabel;
    private final JLabel subLabel;

    public KpiCardPanel(String title, String initialValue, Color accentColor) {
        this(title, initialValue, 18, accentColor);
    }

    public KpiCardPanel(String title, String initialValue, int valueFontSize, Color accentColor) {
        super(new BorderLayout(0, 6), new EmptyBorder(12, 18, 12, 14), accentColor);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(KaiTheme.FONT_SMALL);
        lblTitle.setForeground(KaiTheme.TEXT_MUTED);

        this.valueLabel = new JLabel(initialValue);
        this.valueLabel.setFont(KaiTheme.fontBold(valueFontSize));
        this.valueLabel.setForeground(KaiTheme.TEXT_DARK);
        this.subLabel = null;

        add(lblTitle, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public KpiCardPanel(String title, String initialValue, String initialSub, Color accentColor) {
        super(new GridLayout(3, 1, 0, 4), new EmptyBorder(12, 18, 12, 14), accentColor);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(KaiTheme.fontPlain(11));
        lblTitle.setForeground(KaiTheme.TEXT_MUTED);

        this.valueLabel = new JLabel(initialValue);
        this.valueLabel.setFont(KaiTheme.fontBold(17));
        this.valueLabel.setForeground(KaiTheme.TEXT_DARK);

        this.subLabel = new JLabel(initialSub);
        this.subLabel.setFont(KaiTheme.fontPlain(11));
        this.subLabel.setForeground(KaiTheme.TEXT_MUTED);

        add(lblTitle);
        add(valueLabel);
        add(subLabel);
    }

    public void setValueText(String text) {
        this.valueLabel.setText(text);
    }

    public void setSubText(String text) {
        if (this.subLabel != null) {
            this.subLabel.setText(text);
        }
    }
}

