package com.kai.ketintang.gui.component;

import com.kai.ketintang.model.PenumpangNode;
import com.kai.ketintang.model.PesananNode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dialog modal E-Ticket & Detail Transaksi beserta daftar penumpang 2-baris
 * yang dipakai bersama oleh MyTicketsPanel, ReviewPaymentPanel, dan HistoryPanel.
 */
public class ETicketDialog extends JDialog {

    public ETicketDialog(Component parentComponent, PesananNode pesanan,
                         String dialogTitle, String headerBrandText,
                         String jamLabelKey, String jamValueText,
                         String closeButtonText,
                         int width, int height) {
        super(SwingUtilities.getWindowAncestor(parentComponent), dialogTitle, Dialog.ModalityType.APPLICATION_MODAL);
        setSize(width, height);
        setResizable(false);
        setLocationRelativeTo(parentComponent);
        setLayout(new BorderLayout());

        // Header Biru + Aksen Oranye (konsisten dengan KaiDialog)
        String statusText = (pesanan.statusBayar != null && !pesanan.statusBayar.isEmpty())
                ? pesanan.statusBayar : "LUNAS";
        add(KaiDialog.createHeaderPanel(
            headerBrandText,
            "Kode Booking: " + pesanan.kodeBooking + "  |  Status: " + statusText
        ), BorderLayout.NORTH);

        // Body detail tiket + linked list penumpang (format 2 baris agar rapi tanpa scroll horizontal)
        String namaKereta = (pesanan.jadwal != null && pesanan.jadwal.parentKereta != null)
                ? pesanan.jadwal.parentKereta.namaKereta : "-";
        String tipeKereta = (pesanan.jadwal != null && pesanan.jadwal.parentKereta != null)
                ? pesanan.jadwal.parentKereta.tipeKereta : "-";

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(KaiTheme.SURFACE_WHITE);
        body.setBorder(new EmptyBorder(18, 22, 16, 22));

        JPanel detailGrid = new JPanel(new GridLayout(6, 2, 10, 7));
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

        detailGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 162));
        detailGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(detailGrid);

        body.add(Box.createVerticalStrut(14));
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(sep);
        body.add(Box.createVerticalStrut(12));

        JLabel lblPaxTitle = new JLabel("Daftar Penumpang:");
        lblPaxTitle.setFont(KaiTheme.FONT_BODY_BOLD);
        lblPaxTitle.setForeground(KaiTheme.KAI_BLUE);
        lblPaxTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lblPaxTitle);
        body.add(Box.createVerticalStrut(8));

        JPanel paxListPanel = new JPanel();
        paxListPanel.setLayout(new BoxLayout(paxListPanel, BoxLayout.Y_AXIS));
        paxListPanel.setBackground(KaiTheme.SURFACE_SOFT);
        paxListPanel.setBorder(new EmptyBorder(6, 10, 6, 10));

        PenumpangNode pn = pesanan.firstPenumpang;
        int no = 1;
        while (pn != null) {
            JPanel paxItem = new JPanel(new GridLayout(2, 1, 0, 2));
            paxItem.setBackground(no % 2 == 1 ? KaiTheme.SURFACE_WHITE : KaiTheme.SURFACE_SOFT);
            paxItem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, KaiTheme.BORDER_SOFT),
                new EmptyBorder(6, 8, 6, 8)
            ));
            paxItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            paxItem.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblNama = new JLabel(no + ". " + pn.namaPenumpang);
            lblNama.setFont(KaiTheme.FONT_BODY_BOLD);
            lblNama.setForeground(KaiTheme.TEXT_DARK);

            JLabel lblInfo = new JLabel("NIK: " + pn.nik + "   \u2022   No. HP: " + pn.noTelp);
            lblInfo.setFont(KaiTheme.fontPlain(11));
            lblInfo.setForeground(KaiTheme.TEXT_MUTED);

            paxItem.add(lblNama);
            paxItem.add(lblInfo);
            paxListPanel.add(paxItem);

            pn = pn.next;
            no++;
        }
        if (no == 1) {
            JLabel lblKosong = new JLabel("Data penumpang tidak tercatat");
            lblKosong.setFont(KaiTheme.fontItalic(12));
            lblKosong.setForeground(KaiTheme.TEXT_MUTED);
            lblKosong.setBorder(new EmptyBorder(8, 6, 8, 6));
            paxListPanel.add(lblKosong);
        }

        JScrollPane paxScroll = new JScrollPane(paxListPanel);
        paxScroll.setBorder(BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT));
        paxScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        paxScroll.getVerticalScrollBar().setUnitIncrement(12);
        paxScroll.setPreferredSize(new Dimension(450, 118));
        paxScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        paxScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(paxScroll);

        // Footer
        JPanel footer = KaiDialog.createFooterPanel();
        KaiButton btnTutup = new KaiButton(closeButtonText, KaiButton.Style.SECONDARY, 12, 8, 22);
        btnTutup.addActionListener(e -> dispose());
        footer.add(btnTutup);

        add(body, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        KaiDialog.bindEscapeKey(this, this::dispose);
        getRootPane().setDefaultButton(btnTutup);
    }
}
