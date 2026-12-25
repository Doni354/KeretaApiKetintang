package com.kai.ketintang.gui.component;

import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.model.StasiunNode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/**
 * Pusat konstanta tampilan (warna, font, jarak) dan helper utilitas UI
 * untuk seluruh antarmuka KAI Jawa Timur (hanya konstanta immutable, tanpa state global).
 */
public final class KaiTheme {
    // Palet Warna Utama KAI
    public static final Color BG_LIGHT = new Color(245, 247, 250);
    public static final Color KAI_NAVY = new Color(0, 43, 91);
    public static final Color KAI_BLUE = new Color(0, 62, 126);
    public static final Color KAI_ORANGE = new Color(238, 108, 46);
    public static final Color TEAL = new Color(15, 118, 110);
    public static final Color SLATE = new Color(71, 85, 105);

    // Warna Status & Feedback
    public static final Color GREEN_OK = new Color(22, 130, 74);
    public static final Color RED_EMPTY = new Color(198, 40, 40);
    public static final Color DANGER_RED = new Color(211, 47, 47);
    public static final Color WARN_BG = new Color(255, 247, 230);
    public static final Color WARN_BORDER = new Color(245, 198, 95);
    public static final Color WARN_TEXT = new Color(120, 72, 0);
    public static final Color AMBER_TEXT = new Color(180, 83, 9);

    // Warna Permukaan, Border, dan Teks
    public static final Color SURFACE_WHITE = Color.WHITE;
    public static final Color SURFACE_SOFT = new Color(248, 250, 252);
    public static final Color SURFACE_SUBTLE = new Color(241, 245, 249);
    public static final Color SURFACE_TINT_BLUE = new Color(236, 243, 252);
    public static final Color ROW_ALT = new Color(248, 250, 253);
    public static final Color GRID_SOFT = new Color(235, 240, 246);
    public static final Color SELECTION_BG = new Color(224, 238, 255);
    public static final Color BORDER_SOFT = new Color(220, 226, 234);
    public static final Color TEXT_DARK = new Color(15, 23, 42);
    public static final Color TEXT_TABLE = new Color(30, 41, 59);
    public static final Color TEXT_BODY = new Color(51, 65, 85);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color DISABLED_BG = new Color(180, 188, 198);

    // Konstanta Font Standar
    public static final String FONT_FAMILY = "SansSerif";
    public static final Font FONT_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_SECTION_TITLE = new Font(FONT_FAMILY, Font.BOLD, 23);
    public static final Font FONT_CARD_TITLE = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_LABEL = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_BADGE = new Font(FONT_FAMILY, Font.BOLD, 11);

    // Radius Standar
    public static final int CARD_RADIUS = 12;

    private KaiTheme() {
        // Utility class: tidak diinstansiasi
    }

    public static Font fontBold(int size) {
        return new Font(FONT_FAMILY, Font.BOLD, size);
    }

    public static Font fontPlain(int size) {
        return new Font(FONT_FAMILY, Font.PLAIN, size);
    }

    public static Font fontItalic(int size) {
        return new Font(FONT_FAMILY, Font.ITALIC, size);
    }

    public static String formatAngka(int amount) {
        DecimalFormatSymbols sym = new DecimalFormatSymbols();
        sym.setGroupingSeparator('.');
        DecimalFormat fmt = new DecimalFormat("#,###", sym);
        return fmt.format(amount);
    }

    public static String formatRupiah(int amount) {
        return "Rp " + formatAngka(amount);
    }

    public static String formatJam(int totalMenit) {
        int jam = (totalMenit / 60) % 24;
        int menit = totalMenit % 60;
        return String.format("%02d:%02d", jam, menit);
    }

    public static boolean cocokFilterTipe(String tipeData, String filterPilihan) {
        if (tipeData == null || filterPilihan == null) {
            return false;
        }
        String dataLower = tipeData.toLowerCase();
        String filterLower = filterPilihan.toLowerCase();
        if (filterLower.contains("lokal")) {
            return dataLower.contains("lokal");
        }
        return dataLower.contains(filterLower);
    }

    public static String ambilNamaStasiun(GraphStasiun graph, String kode) {
        String hasil = kode == null ? "-" : kode;
        if (graph != null && kode != null) {
            StasiunNode node = graph.cariStasiun(kode);
            if (node != null && node.namaStasiun != null) {
                hasil = node.namaStasiun;
            }
        }
        return hasil;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_BODY);
        return lbl;
    }

    public static JLabel createDetailKey(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    public static JLabel createDetailVal(String text, int fontSize) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(fontBold(fontSize));
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    public static JTextField createInputField(int width, int height) {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setPreferredSize(new Dimension(width, height));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_SOFT),
            new EmptyBorder(4, 10, 4, 10)
        ));
        return field;
    }

    public static JPasswordField createPasswordField(int width, int height) {
        JPasswordField field = new JPasswordField();
        field.setFont(FONT_BODY);
        field.setPreferredSize(new Dimension(width, height));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_SOFT),
            new EmptyBorder(5, 11, 5, 11)
        ));
        return field;
    }

    public static JLabel createTypeBadge(String tipeKereta) {
        String teks = tipeKereta == null ? "-" : tipeKereta;
        boolean isLokal = teks.toLowerCase().contains("lokal");
        JLabel badge = new JLabel("  " + teks + "  ");
        badge.setOpaque(true);
        badge.setBackground(isLokal ? TEAL : KAI_BLUE);
        badge.setForeground(Color.WHITE);
        badge.setFont(FONT_BADGE);
        return badge;
    }

    public static JPanel createWarningBanner(JLabel label) {
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        banner.setBackground(WARN_BG);
        banner.setBorder(BorderFactory.createLineBorder(WARN_BORDER));
        label.setFont(FONT_SMALL);
        label.setForeground(WARN_TEXT);
        banner.add(label);
        return banner;
    }

    public static JPanel createEmptyStateCard(String message) {
        RoundedCardPanel emptyCard = new RoundedCardPanel(new BorderLayout(), new EmptyBorder(36, 24, 36, 24));
        emptyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        emptyCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lbl = new JLabel(message, SwingConstants.CENTER);
        lbl.setFont(fontItalic(14));
        lbl.setForeground(TEXT_MUTED);
        emptyCard.add(lbl, BorderLayout.CENTER);
        return emptyCard;
    }
}

