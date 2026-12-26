package com.kai.ketintang.gui.component;

import com.kai.ketintang.model.PesananNode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * Dialog modal standar bertema KAI Jawa Timur (pengganti JOptionPane bawaan Windows).
 * Menggunakan header biru KAI + garis aksen oranye, ikon status Java2D, dan tombol KaiButton.
 */
public final class KaiDialog {

    public enum Type {
        INFO,
        SUCCESS,
        WARNING,
        ERROR,
        QUESTION
    }

    private KaiDialog() {
        // Utility class
    }

    public static void showInfo(Component parent, String title, String message) {
        showMessage(parent, title, message, Type.INFO);
    }

    public static void showSuccess(Component parent, String title, String message) {
        showMessage(parent, title, message, Type.SUCCESS);
    }

    public static void showWarning(Component parent, String title, String message) {
        showMessage(parent, title, message, Type.WARNING);
    }

    public static void showError(Component parent, String title, String message) {
        showMessage(parent, title, message, Type.ERROR);
    }

    public static void showMessage(Component parent, String title, String message, Type type) {
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        dialog.add(createHeaderPanel(title, getSubtitleForType(type)), BorderLayout.NORTH);
        dialog.add(createMessageBody(message, type), BorderLayout.CENTER);

        JPanel footer = createFooterPanel();
        KaiButton.Style btnStyle = (type == Type.WARNING || type == Type.ERROR)
                ? KaiButton.Style.PRIMARY
                : KaiButton.Style.SECONDARY;
        KaiButton btnOk = new KaiButton("OK", btnStyle, 12, 8, 26);
        btnOk.addActionListener(e -> dialog.dispose());
        footer.add(btnOk);

        dialog.add(footer, BorderLayout.SOUTH);
        bindEscapeKey(dialog, dialog::dispose);
        dialog.getRootPane().setDefaultButton(btnOk);

        dialog.pack();
        int width = Math.max(410, Math.min(520, dialog.getWidth()));
        dialog.setSize(width, Math.max(210, dialog.getHeight()));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    public static boolean showConfirm(Component parent, String title, String message,
                                      String confirmText, String cancelText, boolean isDanger) {
        final boolean[] confirmed = {false};
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        Type iconType = isDanger ? Type.WARNING : Type.QUESTION;
        dialog.add(createHeaderPanel(title, "Konfirmasi Tindakan"), BorderLayout.NORTH);
        dialog.add(createMessageBody(message, iconType), BorderLayout.CENTER);

        JPanel footer = createFooterPanel();
        KaiButton btnCancel = new KaiButton(cancelText, KaiButton.Style.SUBTLE, 12, 8, 18);
        btnCancel.addActionListener(e -> {
            confirmed[0] = false;
            dialog.dispose();
        });

        KaiButton btnConfirm = new KaiButton(
            confirmText,
            isDanger ? KaiButton.Style.PRIMARY : KaiButton.Style.SECONDARY,
            12, 8, 20
        );
        if (isDanger) {
            btnConfirm.setCustomSolidStyle(KaiTheme.DANGER_RED, 8, 20);
        }
        btnConfirm.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        footer.add(btnCancel);
        footer.add(btnConfirm);

        dialog.add(footer, BorderLayout.SOUTH);
        bindEscapeKey(dialog, () -> {
            confirmed[0] = false;
            dialog.dispose();
        });
        dialog.getRootPane().setDefaultButton(btnConfirm);

        dialog.pack();
        int width = Math.max(430, Math.min(540, dialog.getWidth()));
        dialog.setSize(width, Math.max(220, dialog.getHeight()));
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return confirmed[0];
    }

    /**
     * Dialog khusus pembayaran tiket di Keranjang (CartPanel), dilengkapi ringkasan tagihan,
     * preview kembalian/kekurangan realtime, dan tombol nominal cepat.
     * Mengembalikan Integer nominal input jika user menekan Bayar Sekarang, atau null jika dibatalkan.
     */
    public static Integer showPaymentDialog(Component parent, PesananNode pesanan) {
        if (pesanan == null) {
            return null;
        }
        final Integer[] result = {null};
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Pembayaran Tiket", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.setResizable(false);

        String namaKereta = (pesanan.jadwal != null && pesanan.jadwal.parentKereta != null)
                ? pesanan.jadwal.parentKereta.namaKereta : "-";
        dialog.add(createHeaderPanel(
            "Pembayaran Tiket",
            "Kode Booking: " + pesanan.kodeBooking + "  |  " + namaKereta
        ), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(KaiTheme.SURFACE_WHITE);
        body.setBorder(new EmptyBorder(18, 22, 16, 22));

        // Kotak ringkasan tagihan
        JPanel summaryBox = new JPanel(new BorderLayout(10, 4));
        summaryBox.setBackground(KaiTheme.SURFACE_SOFT);
        summaryBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT),
            new EmptyBorder(12, 14, 12, 14)
        ));
        summaryBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));

        JPanel sumLeft = new JPanel(new GridLayout(2, 1, 0, 3));
        sumLeft.setOpaque(false);
        JLabel lblRute = new JLabel(pesanan.stasiunNaik + " \u2192 " + pesanan.stasiunTurun
                + "  \u2022  " + pesanan.tanggalBerangkat);
        lblRute.setFont(KaiTheme.FONT_BODY_BOLD);
        lblRute.setForeground(KaiTheme.KAI_BLUE);
        JLabel lblPax = new JLabel(pesanan.jumlahTiket + " Penumpang  \u2022  Total Tagihan");
        lblPax.setFont(KaiTheme.FONT_SMALL);
        lblPax.setForeground(KaiTheme.TEXT_MUTED);
        sumLeft.add(lblRute);
        sumLeft.add(lblPax);

        JLabel lblTagihan = new JLabel(KaiTheme.formatRupiah(pesanan.totalHarga));
        lblTagihan.setFont(KaiTheme.fontBold(20));
        lblTagihan.setForeground(KaiTheme.KAI_ORANGE);
        lblTagihan.setHorizontalAlignment(SwingConstants.RIGHT);

        summaryBox.add(sumLeft, BorderLayout.CENTER);
        summaryBox.add(lblTagihan, BorderLayout.EAST);

        JLabel lblInputTitle = KaiTheme.createFieldLabel("Masukkan Nominal Uang Pembayaran:");
        lblInputTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtNominal = KaiTheme.createInputField(360, 40);
        txtNominal.setFont(KaiTheme.fontBold(16));
        txtNominal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtNominal.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPreview = new JLabel("Masukkan nominal pembayaran untuk menghitung kembalian.");
        lblPreview.setFont(KaiTheme.FONT_LABEL);
        lblPreview.setForeground(KaiTheme.TEXT_MUTED);
        lblPreview.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable updatePreview = () -> {
            String raw = txtNominal.getText() == null ? "" : txtNominal.getText().trim();
            if (raw.isEmpty()) {
                lblPreview.setForeground(KaiTheme.TEXT_MUTED);
                lblPreview.setText("Masukkan nominal pembayaran untuk menghitung kembalian.");
                return;
            }
            String bersih = raw.replace(".", "").replace(",", "");
            try {
                int uang = Integer.parseInt(bersih);
                if (uang < pesanan.totalHarga) {
                    int kurang = pesanan.totalHarga - uang;
                    lblPreview.setForeground(KaiTheme.DANGER_RED);
                    lblPreview.setText("Nominal kurang " + KaiTheme.formatRupiah(kurang));
                } else {
                    int kembali = uang - pesanan.totalHarga;
                    lblPreview.setForeground(KaiTheme.GREEN_OK);
                    lblPreview.setText("Estimasi Kembalian: " + KaiTheme.formatRupiah(kembali));
                }
            } catch (NumberFormatException ex) {
                lblPreview.setForeground(KaiTheme.DANGER_RED);
                lblPreview.setText("Format nominal tidak valid, masukkan angka saja.");
            }
        };

        txtNominal.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePreview.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePreview.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePreview.run();
            }
        });

        // Tombol nominal cepat
        JPanel quickRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quickRow.setOpaque(false);
        quickRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        quickRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        KaiButton btnUangPas = new KaiButton("Uang Pas", KaiButton.Style.SUBTLE, 11, 5, 10);
        btnUangPas.addActionListener(e -> txtNominal.setText(String.valueOf(pesanan.totalHarga)));

        KaiButton btnPlus50 = new KaiButton("+50.000", KaiButton.Style.SUBTLE, 11, 5, 10);
        btnPlus50.addActionListener(e -> txtNominal.setText(String.valueOf(parseNominalAman(txtNominal.getText()) + 50000)));

        KaiButton btnPlus100 = new KaiButton("+100.000", KaiButton.Style.SUBTLE, 11, 5, 10);
        btnPlus100.addActionListener(e -> txtNominal.setText(String.valueOf(parseNominalAman(txtNominal.getText()) + 100000)));

        KaiButton btnReset = new KaiButton("Reset", KaiButton.Style.SUBTLE, 11, 5, 10);
        btnReset.addActionListener(e -> txtNominal.setText(""));

        quickRow.add(btnUangPas);
        quickRow.add(btnPlus50);
        quickRow.add(btnPlus100);
        quickRow.add(btnReset);

        body.add(summaryBox);
        body.add(Box.createVerticalStrut(14));
        body.add(lblInputTitle);
        body.add(Box.createVerticalStrut(6));
        body.add(txtNominal);
        body.add(Box.createVerticalStrut(8));
        body.add(quickRow);
        body.add(Box.createVerticalStrut(10));
        body.add(lblPreview);

        Runnable submitAction = () -> {
            String raw = txtNominal.getText() == null ? "" : txtNominal.getText().trim();
            if (raw.isEmpty()) {
                lblPreview.setForeground(KaiTheme.DANGER_RED);
                lblPreview.setText("Masukkan nominal uang pembayaran terlebih dahulu.");
                txtNominal.requestFocusInWindow();
                return;
            }
            try {
                String bersih = raw.replace(".", "").replace(",", "");
                result[0] = Integer.parseInt(bersih);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                lblPreview.setForeground(KaiTheme.DANGER_RED);
                lblPreview.setText("Nominal harus berupa angka yang valid.");
                txtNominal.requestFocusInWindow();
            }
        };

        txtNominal.addActionListener(e -> submitAction.run());

        JPanel footer = createFooterPanel();
        KaiButton btnBatal = new KaiButton("Batal", KaiButton.Style.SUBTLE, 12, 8, 18);
        btnBatal.addActionListener(e -> {
            result[0] = null;
            dialog.dispose();
        });
        KaiButton btnBayar = new KaiButton("Bayar Sekarang", KaiButton.Style.PRIMARY, 12, 8, 20);
        btnBayar.addActionListener(e -> submitAction.run());

        footer.add(btnBatal);
        footer.add(btnBayar);

        dialog.add(body, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        bindEscapeKey(dialog, () -> {
            result[0] = null;
            dialog.dispose();
        });
        dialog.getRootPane().setDefaultButton(btnBayar);

        dialog.setSize(460, 365);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }

    /**
     * Header biru KAI + garis aksen oranye 4px (reusable untuk seluruh dialog modal).
     */
    public static JPanel createHeaderPanel(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setBackground(KaiTheme.KAI_BLUE);
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(KaiTheme.fontBold(15));
        header.add(lblTitle, BorderLayout.NORTH);

        if (subtitle != null && !subtitle.trim().isEmpty()) {
            JLabel lblSub = new JLabel(subtitle);
            lblSub.setForeground(new Color(219, 234, 254));
            lblSub.setFont(KaiTheme.fontPlain(11));
            header.add(lblSub, BorderLayout.SOUTH);
        }

        JPanel accentBar = new JPanel();
        accentBar.setBackground(KaiTheme.KAI_ORANGE);
        accentBar.setPreferredSize(new Dimension(0, 4));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(header, BorderLayout.CENTER);
        wrap.add(accentBar, BorderLayout.SOUTH);
        return wrap;
    }

    public static JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 11));
        footer.setBackground(KaiTheme.SURFACE_SOFT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, KaiTheme.BORDER_SOFT));
        return footer;
    }

    public static void bindEscapeKey(JDialog dialog, Runnable onEscape) {
        dialog.getRootPane().registerKeyboardAction(
            e -> onEscape.run(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private static JPanel createMessageBody(String message, Type type) {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setBackground(KaiTheme.SURFACE_WHITE);
        body.setBorder(new EmptyBorder(20, 22, 20, 24));

        JPanel iconWrap = new JPanel(new BorderLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(new StatusIconPanel(type), BorderLayout.NORTH);

        JTextArea txtMsg = new JTextArea(message == null ? "" : message);
        txtMsg.setEditable(false);
        txtMsg.setFocusable(false);
        txtMsg.setOpaque(false);
        txtMsg.setLineWrap(true);
        txtMsg.setWrapStyleWord(true);
        txtMsg.setFont(KaiTheme.FONT_BODY);
        txtMsg.setForeground(KaiTheme.TEXT_DARK);
        txtMsg.setBorder(new EmptyBorder(4, 0, 0, 0));
        txtMsg.setColumns(34);

        body.add(iconWrap, BorderLayout.WEST);
        body.add(txtMsg, BorderLayout.CENTER);
        return body;
    }

    private static String getSubtitleForType(Type type) {
        if (type == Type.SUCCESS) {
            return "KAI Jawa Timur  \u2022  Berhasil";
        }
        if (type == Type.WARNING) {
            return "KAI Jawa Timur  \u2022  Peringatan";
        }
        if (type == Type.ERROR) {
            return "KAI Jawa Timur  \u2022  Terjadi Kesalahan";
        }
        if (type == Type.QUESTION) {
            return "KAI Jawa Timur  \u2022  Konfirmasi";
        }
        return "KAI Jawa Timur  \u2022  Informasi";
    }

    private static int parseNominalAman(String text) {
        int val = 0;
        if (text != null && !text.trim().isEmpty()) {
            try {
                val = Integer.parseInt(text.trim().replace(".", "").replace(",", ""));
            } catch (NumberFormatException ignored) {
                val = 0;
            }
        }
        return val;
    }

    /**
     * Ikon status bundar modern Java2D tanpa aset eksternal.
     */
    private static class StatusIconPanel extends JPanel {
        private final Type type;

        StatusIconPanel(Type type) {
            this.type = type;
            setOpaque(false);
            setPreferredSize(new Dimension(42, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            Color fg;
            String symbol;

            if (type == Type.SUCCESS) {
                bg = new Color(220, 252, 231);
                fg = KaiTheme.GREEN_OK;
                symbol = "\u2713";
            } else if (type == Type.WARNING) {
                bg = KaiTheme.WARN_BG;
                fg = KaiTheme.KAI_ORANGE;
                symbol = "!";
            } else if (type == Type.ERROR) {
                bg = new Color(254, 226, 226);
                fg = KaiTheme.DANGER_RED;
                symbol = "\u00D7";
            } else if (type == Type.QUESTION) {
                bg = KaiTheme.SURFACE_TINT_BLUE;
                fg = KaiTheme.KAI_BLUE;
                symbol = "?";
            } else {
                bg = KaiTheme.SURFACE_TINT_BLUE;
                fg = KaiTheme.KAI_BLUE;
                symbol = "i";
            }

            g2.setColor(bg);
            g2.fillOval(1, 1, 40, 40);
            g2.setColor(fg);
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawOval(1, 1, 40, 40);

            g2.setFont(KaiTheme.fontBold(20));
            FontMetrics fm = g2.getFontMetrics();
            int x = (42 - fm.stringWidth(symbol)) / 2;
            int y = (42 - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(symbol, x, y);
            g2.dispose();
        }
    }
}

