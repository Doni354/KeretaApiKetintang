package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.component.BaseKaiPanel;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.KpiCardPanel;
import com.kai.ketintang.gui.component.RoundedCardPanel;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.UserNode;
import com.kai.ketintang.service.BookingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CartPanel extends BaseKaiPanel {
    private final MLLPemesanan mllPesan;
    private final BookingService bookingService;
    private final UserNode currentUser;
    private final JPanel listContainer;
    private final KpiCardPanel kpiTotalBayar;
    private final KpiCardPanel kpiJumlahPesanan;
    private final KpiCardPanel kpiTotalTiket;
    private Runnable onDataChanged;

    public CartPanel(MLLPemesanan mllPesan, BookingService bookingService, UserNode currentUser) {
        super(16, 24, 28);
        this.mllPesan = mllPesan;
        this.bookingService = bookingService;
        this.currentUser = currentUser;

        // --- Header & Banner ---
        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setBackground(KaiTheme.BG_LIGHT);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(KaiTheme.BG_LIGHT);
        JLabel title = new JLabel("Keranjang / Pesanan Belum Dibayar");
        title.setFont(KaiTheme.FONT_PAGE_TITLE);
        title.setForeground(KaiTheme.KAI_BLUE);
        KaiButton btnRefresh = new KaiButton("Refresh", KaiButton.Style.SECONDARY);
        btnRefresh.addActionListener(e -> refreshData());
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(btnRefresh, BorderLayout.EAST);

        JLabel lblWarn = new JLabel("Stok tiket sementara ditahan untuk pesanan BELUM_BAYAR. Lakukan pembayaran atau Cancel Booking untuk mengembalikan stok.");
        JPanel warningBanner = KaiTheme.createWarningBanner(lblWarn);

        JPanel summaryGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        summaryGrid.setBackground(KaiTheme.BG_LIGHT);
        kpiTotalBayar = new KpiCardPanel("Total Belum Dibayar", "Rp 0", KaiTheme.KAI_ORANGE);
        kpiJumlahPesanan = new KpiCardPanel("Jumlah Pesanan", "0 Pesanan", KaiTheme.KAI_BLUE);
        kpiTotalTiket = new KpiCardPanel("Total Kursi Ditahan", "0 Tiket", KaiTheme.TEAL);
        summaryGrid.add(kpiTotalBayar);
        summaryGrid.add(kpiJumlahPesanan);
        summaryGrid.add(kpiTotalTiket);

        topStack.add(titleRow);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(warningBanner);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(summaryGrid);

        // --- List Pesanan ---
        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(KaiTheme.BG_LIGHT);

        add(topStack, BorderLayout.NORTH);
        add(createCleanScrollPane(listContainer), BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void refreshData() {
        listContainer.removeAll();
        int totalNominal = 0;
        int jmlPesanan = 0;
        int jmlTiket = 0;

        if (mllPesan != null && currentUser != null) {
            PesananNode curr = mllPesan.firstPesanan;
            while (curr != null) {
                boolean milikUser = curr.user != null && curr.user.idUser != null && curr.user.idUser.equals(currentUser.idUser);
                if (milikUser && "BELUM_BAYAR".equalsIgnoreCase(curr.statusBayar)) {
                    jmlPesanan++;
                    jmlTiket = jmlTiket + curr.jumlahTiket;
                    totalNominal = totalNominal + curr.totalHarga;
                    listContainer.add(createPesananCard(curr));
                    listContainer.add(Box.createVerticalStrut(12));
                }
                curr = curr.next;
            }
        }

        kpiTotalBayar.setValueText(KaiTheme.formatRupiah(totalNominal));
        kpiJumlahPesanan.setValueText(jmlPesanan + " Pesanan");
        kpiTotalTiket.setValueText(jmlTiket + " Tiket");

        if (jmlPesanan == 0) {
            listContainer.add(KaiTheme.createEmptyStateCard("Tidak ada pesanan yang menunggu pembayaran saat ini."));
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    public void setOnDataChanged(Runnable callback) {
        this.onDataChanged = callback;
    }

    private JPanel createPesananCard(PesananNode p) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(20, 8), new EmptyBorder(16, 20, 16, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 122));

        String namaKereta = (p.jadwal != null && p.jadwal.parentKereta != null) ? p.jadwal.parentKereta.namaKereta : "-";
        String tipeKereta = (p.jadwal != null && p.jadwal.parentKereta != null) ? p.jadwal.parentKereta.tipeKereta : "-";
        String jamBerangkat = p.jadwal != null ? KaiTheme.formatJam(p.jadwal.jamBerangkatMenit) : "-";

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 5));
        info.setOpaque(false);

        JLabel lblKode = new JLabel("Booking ID: " + p.kodeBooking + "  |  " + namaKereta + " - " + tipeKereta);
        lblKode.setFont(KaiTheme.fontBold(15));
        lblKode.setForeground(KaiTheme.KAI_BLUE);

        JLabel lblRute = new JLabel("Rute: " + p.stasiunNaik + " \u2192 " + p.stasiunTurun
                + "  |  Tanggal: " + p.tanggalBerangkat + "  |  Jam: " + jamBerangkat);
        lblRute.setFont(KaiTheme.FONT_BODY);
        lblRute.setForeground(KaiTheme.TEXT_BODY);

        JLabel lblHarga = new JLabel(p.jumlahTiket + " Penumpang  |  Total: " + KaiTheme.formatRupiah(p.totalHarga) + "  |  Status: BELUM_BAYAR");
        lblHarga.setFont(KaiTheme.FONT_BODY_BOLD);
        lblHarga.setForeground(KaiTheme.AMBER_TEXT);

        info.add(lblKode);
        info.add(lblRute);
        info.add(lblHarga);

        // Panel Tombol Aksi (Bayar & Cancel Booking)
        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 8));
        actions.setOpaque(false);
        actions.setPreferredSize(new Dimension(165, 76));

        KaiButton btnBayar = new KaiButton("Bayar Sekarang", KaiButton.Style.PRIMARY);
        btnBayar.addActionListener(e -> tampilkanDialogBayar(p));

        KaiButton btnCancel = new KaiButton("Cancel Booking", KaiButton.Style.OUTLINE_DANGER);
        btnCancel.addActionListener(e -> konfirmasiCancel(p));

        actions.add(btnBayar);
        actions.add(btnCancel);

        card.add(info, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    private void konfirmasiCancel(PesananNode p) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin membatalkan pesanan " + p.kodeBooking + "?\nStok sejumlah " + p.jumlahTiket + " tiket akan dikembalikan ke jadwal.",
            "Konfirmasi Cancel Booking",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            boolean berhasil = bookingService != null && bookingService.cancelBooking(mllPesan, p.kodeBooking);
            if (berhasil) {
                JOptionPane.showMessageDialog(this, "Pesanan berhasil dibatalkan dan stok dikembalikan.", "Berhasil", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
                notifyDataChanged();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal membatalkan pesanan. Kode booking tidak ditemukan.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void tampilkanDialogBayar(PesananNode p) {
        String input = JOptionPane.showInputDialog(
            this,
            "Kode Booking: " + p.kodeBooking
                + "\nTotal Tagihan: " + KaiTheme.formatRupiah(p.totalHarga)
                + "\n\nMasukkan nominal uang pembayaran:",
            "Pembayaran Tiket",
            JOptionPane.PLAIN_MESSAGE
        );

        if (input != null && !input.trim().isEmpty()) {
            try {
                String bersih = input.trim().replace(".", "").replace(",", "");
                int uangInput = Integer.parseInt(bersih);
                int kembalian = bookingService != null ? bookingService.prosesBayar(mllPesan, p.kodeBooking, uangInput) : -1;
                if (kembalian >= 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran LUNAS!\nTotal: " + KaiTheme.formatRupiah(p.totalHarga)
                            + "\nDibayar: " + KaiTheme.formatRupiah(uangInput)
                            + "\nKembalian: " + KaiTheme.formatRupiah(kembalian)
                            + "\n\nE-Ticket sudah tersedia di menu Tiket Saya.",
                        "Pembayaran Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    refreshData();
                    notifyDataChanged();
                } else if (kembalian == -2) {
                    int kurang = p.totalHarga - uangInput;
                    JOptionPane.showMessageDialog(
                        this,
                        "Uang pembayaran kurang! Kekurangan: " + KaiTheme.formatRupiah(Math.max(0, kurang)),
                        "Pembayaran Ditolak",
                        JOptionPane.WARNING_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Transaksi tidak valid atau pesanan sudah berstatus LUNAS.",
                        "Pembayaran Gagal",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nominal harus berupa angka yang valid.", "Input Tidak Valid", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void notifyDataChanged() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
