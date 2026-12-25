package com.kai.ketintang.gui.component;

import com.kai.ketintang.model.PenumpangNode;
import com.kai.ketintang.model.PesananNode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dialog modal E-Ticket beserta daftar penumpang & barcode Java2D
 * yang dipakai bersama oleh MyTicketsPanel dan ReviewPaymentPanel.
 */
public class ETicketDialog extends JDialog {

    public ETicketDialog(Component parentComponent, PesananNode pesanan,
                         String dialogTitle, String headerBrandText,
                         String jamLabelKey, String jamValueText,
                         String fallbackCodeSeed, String closeButtonText,
                         int width, int height) {
        super(SwingUtilities.getWindowAncestor(parentComponent), dialogTitle, Dialog.ModalityType.APPLICATION_MODAL);
        setSize(width, height);
        setLocationRelativeTo(parentComponent);
        setLayout(new BorderLayout());

        // Header Biru + Aksen Oranye
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(KaiTheme.KAI_BLUE);
        header.setBorder(new EmptyBorder(18, 22, 18, 22));
        JLabel lblBrand = new JLabel(headerBrandText);
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(KaiTheme.fontBold(15));
        JLabel lblCode = new JLabel("Kode Booking: " + pesanan.kodeBooking + "  |  Status: LUNAS");
        lblCode.setForeground(new Color(219, 234, 254));
        lblCode.setFont(KaiTheme.FONT_BODY);
        header.add(lblBrand, BorderLayout.NORTH);
        header.add(lblCode, BorderLayout.SOUTH);

        JPanel accentBar = new JPanel();
        accentBar.setBackground(KaiTheme.KAI_ORANGE);
        accentBar.setPreferredSize(new Dimension(0, 4));
        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.add(header, BorderLayout.CENTER);
        northWrap.add(accentBar, BorderLayout.SOUTH);

        // Body detail tiket + linked list penumpang
        String namaKereta = (pesanan.jadwal != null && pesanan.jadwal.parentKereta != null)
                ? pesanan.jadwal.parentKereta.namaKereta : "-";
        String tipeKereta = (pesanan.jadwal != null && pesanan.jadwal.parentKereta != null)
                ? pesanan.jadwal.parentKereta.tipeKereta : "-";

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(KaiTheme.SURFACE_WHITE);
        body.setBorder(new EmptyBorder(18, 22, 14, 22));

        JPanel detailGrid = new JPanel(new GridLayout(6, 2, 8, 6));
        detailGrid.setBackground(KaiTheme.SURFACE_WHITE);
        detailGrid.add(KaiTheme.createDetailKey("Kereta / Layanan"));
        detailGrid.add(KaiTheme.createDetailVal(namaKereta + " - " + tipeKereta, 12));
        detailGrid.add(KaiTheme.createDetailKey("Rute Perjalanan"));
        detailGrid.add(KaiTheme.createDetailVal(pesanan.stasiunNaik + " \u2192 " + pesanan.stasiunTurun, 12));
        detailGrid.add(KaiTheme.createDetailKey("Tanggal Berangkat"));
        detailGrid.add(KaiTheme.createDetailVal(pesanan.tanggalBerangkat, 12));
        detailGrid.add(KaiTheme.createDetailKey(jamLabelKey));
        detailGrid.add(KaiTheme.createDetailVal(jamValueText, 12));
        detailGrid.add(KaiTheme.createDetailKey("Total Harga"));
        detailGrid.add(KaiTheme.createDetailVal(KaiTheme.formatRupiah(pesanan.totalHarga) + "  |  " + pesanan.jumlahTiket + " tiket", 12));
        detailGrid.add(KaiTheme.createDetailKey("Pembayaran / Kembali"));
        detailGrid.add(KaiTheme.createDetailVal(KaiTheme.formatRupiah(pesanan.uangDibayar) + " / " + KaiTheme.formatRupiah(pesanan.kembalian), 12));

        detailGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        detailGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(detailGrid);

        body.add(Box.createVerticalStrut(14));
        JSeparator sep = new JSeparator();
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(sep);
        body.add(Box.createVerticalStrut(10));

        JLabel lblPaxTitle = new JLabel("Daftar Penumpang:");
        lblPaxTitle.setFont(KaiTheme.FONT_BODY_BOLD);
        lblPaxTitle.setForeground(KaiTheme.KAI_BLUE);
        lblPaxTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lblPaxTitle);
        body.add(Box.createVerticalStrut(6));

        JPanel paxListPanel = new JPanel();
        paxListPanel.setLayout(new BoxLayout(paxListPanel, BoxLayout.Y_AXIS));
        paxListPanel.setBackground(KaiTheme.SURFACE_SOFT);
        paxListPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT),
            new EmptyBorder(8, 12, 8, 12)
        ));

        PenumpangNode pn = pesanan.firstPenumpang;
        int no = 1;
        while (pn != null) {
            JLabel lblPn = new JLabel(no + ". " + pn.namaPenumpang + " | NIK: " + pn.nik + " | HP: " + pn.noTelp);
            lblPn.setFont(KaiTheme.FONT_SMALL);
            lblPn.setBorder(new EmptyBorder(2, 0, 2, 0));
            paxListPanel.add(lblPn);
            pn = pn.next;
            no++;
        }
        if (no == 1) {
            JLabel lblKosong = new JLabel("Data penumpang tidak tercatat");
            lblKosong.setFont(KaiTheme.fontItalic(12));
            lblKosong.setForeground(KaiTheme.TEXT_MUTED);
            paxListPanel.add(lblKosong);
        }

        JScrollPane paxScroll = new JScrollPane(paxListPanel);
        paxScroll.setBorder(null);
        paxScroll.setPreferredSize(new Dimension(430, 88));
        paxScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        paxScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(paxScroll);

        body.add(Box.createVerticalStrut(14));

        String kodeSeed = pesanan.kodeBooking == null ? fallbackCodeSeed : pesanan.kodeBooking;
        BarcodePanel barcodePanel = new BarcodePanel(kodeSeed);
        barcodePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(barcodePanel);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footer.setBackground(KaiTheme.SURFACE_SOFT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, KaiTheme.BORDER_SOFT));
        KaiButton btnTutup = new KaiButton(closeButtonText, KaiButton.Style.SECONDARY);
        btnTutup.addActionListener(e -> dispose());
        footer.add(btnTutup);

        add(northWrap, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Komponen grafis barcode boarding pass murni Java 2D.
     */
    public static class BarcodePanel extends JPanel {
        private final String kodeSeed;

        public BarcodePanel(String kodeSeed) {
            this.kodeSeed = (kodeSeed == null || kodeSeed.isEmpty()) ? "KAI000" : kodeSeed;
            setPreferredSize(new Dimension(420, 54));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            setBorder(BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(KaiTheme.TEXT_DARK);
            int x = 12;
            int idx = 0;
            int maxW = getWidth() - 12;
            while (x < maxW) {
                char ch = kodeSeed.charAt(idx % kodeSeed.length());
                int w = 1 + ((ch + idx) % 4);
                if (idx % 2 == 0) {
                    g2.fillRect(x, 6, w, getHeight() - 22);
                }
                x = x + w + 2;
                idx++;
            }
            g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
            g2.drawString("BOARDING PASS - " + kodeSeed, 12, getHeight() - 4);
            g2.dispose();
        }
    }
}

