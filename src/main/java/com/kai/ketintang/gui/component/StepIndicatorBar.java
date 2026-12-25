package com.kai.ketintang.gui.component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Indikator progres 3 tahap pemesanan tiket:
 * 1. Cari Jadwal -> 2. Data Penumpang -> 3. Review & Bayar.
 */
public class StepIndicatorBar extends JPanel {

    public StepIndicatorBar(int activeStep) {
        super(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        setBackground(KaiTheme.BG_LIGHT);
        add(createStepPill("1. Cari Jadwal", activeStep == 1, activeStep > 1));
        add(createArrowLabel());
        add(createStepPill("2. Data Penumpang", activeStep == 2, activeStep > 2));
        add(createArrowLabel());
        add(createStepPill("3. Review & Bayar", activeStep == 3, false));
    }

    private JLabel createStepPill(String text, boolean active, boolean done) {
        JLabel lbl = new JLabel("  " + text + "  ");
        lbl.setOpaque(true);
        lbl.setFont(KaiTheme.FONT_BADGE);
        if (active) {
            lbl.setBackground(KaiTheme.KAI_ORANGE);
            lbl.setForeground(Color.WHITE);
        } else if (done) {
            lbl.setBackground(KaiTheme.GREEN_OK);
            lbl.setForeground(Color.WHITE);
        } else {
            lbl.setBackground(new Color(226, 232, 240));
            lbl.setForeground(KaiTheme.TEXT_MUTED);
        }
        lbl.setBorder(new EmptyBorder(5, 8, 5, 8));
        return lbl;
    }

    private JLabel createArrowLabel() {
        JLabel arrow = new JLabel("\u2192");
        arrow.setFont(KaiTheme.FONT_LABEL);
        arrow.setForeground(KaiTheme.TEXT_MUTED);
        return arrow;
    }
}

