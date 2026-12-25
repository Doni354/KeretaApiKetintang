package com.kai.ketintang.gui.component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Tombol terenkapsulasi dengan gaya standar KAI Jawa Timur.
 */
public class KaiButton extends JButton {

    public enum Style {
        PRIMARY,
        SECONDARY,
        TEAL,
        OUTLINE_PRIMARY,
        OUTLINE_DANGER,
        SUBTLE,
        TINT_BLUE,
        DISABLED
    }

    public KaiButton(String text, Style style) {
        this(text, style, 12, 8, 16);
    }

    public KaiButton(String text, Style style, int fontSize, int padV, int padH) {
        super(text);
        setFont(KaiTheme.fontBold(fontSize));
        setFocusPainted(false);
        setOpaque(true);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        applyStyle(style, padV, padH);
    }

    public void setButtonStyle(Style style, int padV, int padH) {
        applyStyle(style, padV, padH);
        repaint();
    }

    public void setCustomSolidStyle(Color bg, int padV, int padH) {
        setBackground(bg);
        setForeground(Color.WHITE);
        setBorderPainted(false);
        setBorder(new EmptyBorder(padV, padH, padV, padH));
        repaint();
    }

    public void setToggleState(boolean active, Color activeColor, int padV, int padH) {
        if (active) {
            setCustomSolidStyle(activeColor, padV, padH);
        } else {
            setBackground(Color.WHITE);
            setForeground(KaiTheme.TEXT_BODY);
            setBorderPainted(true);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT),
                new EmptyBorder(Math.max(1, padV - 1), Math.max(1, padH - 1), Math.max(1, padV - 1), Math.max(1, padH - 1))
            ));
            repaint();
        }
    }

    private void applyStyle(Style style, int padV, int padH) {
        if (style == Style.PRIMARY) {
            setBackground(KaiTheme.KAI_ORANGE);
            setForeground(Color.WHITE);
            setBorderPainted(false);
            setBorder(new EmptyBorder(padV, padH, padV, padH));
        } else if (style == Style.SECONDARY) {
            setBackground(KaiTheme.KAI_BLUE);
            setForeground(Color.WHITE);
            setBorderPainted(false);
            setBorder(new EmptyBorder(padV, padH, padV, padH));
        } else if (style == Style.TEAL) {
            setBackground(KaiTheme.TEAL);
            setForeground(Color.WHITE);
            setBorderPainted(false);
            setBorder(new EmptyBorder(padV, padH, padV, padH));
        } else if (style == Style.OUTLINE_PRIMARY) {
            setBackground(Color.WHITE);
            setForeground(KaiTheme.KAI_BLUE);
            setBorderPainted(true);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KaiTheme.KAI_BLUE),
                new EmptyBorder(Math.max(1, padV - 1), Math.max(1, padH - 1), Math.max(1, padV - 1), Math.max(1, padH - 1))
            ));
        } else if (style == Style.OUTLINE_DANGER) {
            setBackground(Color.WHITE);
            setForeground(KaiTheme.DANGER_RED);
            setBorderPainted(true);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KaiTheme.DANGER_RED),
                new EmptyBorder(Math.max(1, padV - 2), Math.max(1, padH - 2), Math.max(1, padV - 2), Math.max(1, padH - 2))
            ));
        } else if (style == Style.TINT_BLUE) {
            setBackground(KaiTheme.SURFACE_TINT_BLUE);
            setForeground(KaiTheme.KAI_BLUE);
            setBorderPainted(true);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT),
                new EmptyBorder(padV, padH, padV, padH)
            ));
        } else if (style == Style.DISABLED) {
            setBackground(KaiTheme.DISABLED_BG);
            setForeground(Color.WHITE);
            setBorderPainted(false);
            setBorder(new EmptyBorder(padV, padH, padV, padH));
        } else {
            // SUBTLE
            setBackground(KaiTheme.SURFACE_SUBTLE);
            setForeground(KaiTheme.KAI_BLUE);
            setBorderPainted(true);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT),
                new EmptyBorder(padV, padH, padV, padH)
            ));
        }
    }
}

