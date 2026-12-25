package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.component.AccentCardPanel;
import com.kai.ketintang.gui.component.BaseKaiPanel;
import com.kai.ketintang.gui.component.ETicketDialog;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.RoundedCardPanel;
import com.kai.ketintang.gui.component.StepIndicatorBar;
import com.kai.ketintang.model.PenumpangNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.service.BookingService;
import com.kai.ketintang.service.ScheduleService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class ReviewPaymentPanel extends BaseKaiPanel {

    public interface ReviewActionListener {
        void onPaymentSuccess(PesananNode pesanan);
        void onSaveToCart(PesananNode pesanan);
        void onBookingCancelled();
    }

    private final GraphStasiun graph;
    private final MLLPemesanan mllPesan;
    private final BookingService bookingService;
    private final ScheduleService scheduleService;
    private final ReviewActionListener reviewActionListener;

    private final JLabel lblWarnText;
    private final JLabel lblKodeBooking;
    private final JLabel lblKereta;
    private final JLabel lblRute;
    private final JLabel lblTanggalJam;
    private final JLabel lblJumlahTiket;
    private final JLabel lblTotalHarga;
    private final JPanel paxListPanel;
    private final JLabel lblTagihanBesar;
    private final JTextField txtNominalBayar;
    private final JLabel lblPreviewKembalian;

    private PesananNode activePesanan;
    private int[] activeDetail;

    public ReviewPaymentPanel(GraphStasiun graph, MLLPemesanan mllPesan,
                              BookingService bookingService, ScheduleService scheduleService,
                              ReviewActionListener reviewActionListener) {
        super(14, 20, 28);
        this.graph = graph;
        this.mllPesan = mllPesan;
        this.bookingService = bookingService;
        this.scheduleService = scheduleService;
        this.reviewActionListener = reviewActionListener;

        // --- Header + Step Bar + Banner Penahanan Stok ---
        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setBackground(KaiTheme.BG_LIGHT);

        JPanel headerRow = new JPanel(new BorderLayout(12, 0));
        headerRow.setBackground(KaiTheme.BG_LIGHT);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Periksa kembali detail tiket dan daftar penumpang sebelum menyelesaikan pembayaran.");
        headerRow.add(createTitleBlock("Review Pemesanan & Pembayaran", subtitle, 23), BorderLayout.CENTER);
        headerRow.add(new StepIndicatorBar(3), BorderLayout.EAST);

        lblWarnText = new JLabel("Stok tiket sementara ditahan dengan status BELUM_BAYAR. Selesaikan pembayaran, simpan di Keranjang, atau batalkan pesanan.");
        JPanel warningBanner = KaiTheme.createWarningBanner(lblWarnText);
        warningBanner.setAlignmentX(Component.LEFT_ALIGNMENT);

        topStack.add(headerRow);
        topStack.add(Box.createVerticalStrut(10));
        topStack.add(warningBanner);

        // --- Center Split: Kiri Ringkasan & Penumpang, Kanan Panel Pembayaran ---
        JPanel centerGrid = new JPanel(new GridBagLayout());
        centerGrid.setBackground(KaiTheme.BG_LIGHT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Kiri
        JPanel leftStack = new JPanel();
        leftStack.setLayout(new BoxLayout(leftStack, BoxLayout.Y_AXIS));
        leftStack.setBackground(KaiTheme.BG_LIGHT);

        AccentCardPanel detailCard = new AccentCardPanel(new BorderLayout(0, 10), new EmptyBorder(16, 20, 16, 18), KaiTheme.KAI_BLUE);
        detailCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblDetailTitle = new JLabel("Ringkasan Perjalanan");
        lblDetailTitle.setFont(KaiTheme.fontBold(15));
        lblDetailTitle.setForeground(KaiTheme.KAI_BLUE);

        JPanel infoGrid = new JPanel(new GridLayout(6, 2, 10, 7));
        infoGrid.setOpaque(false);
        lblKodeBooking = KaiTheme.createDetailVal("-", 13);
        lblKereta = KaiTheme.createDetailVal("-", 13);
        lblRute = KaiTheme.createDetailVal("-", 13);
        lblTanggalJam = KaiTheme.createDetailVal("-", 13);
        lblJumlahTiket = KaiTheme.createDetailVal("-", 13);
        lblTotalHarga = KaiTheme.createDetailVal("Rp 0", 13);
        lblTotalHarga.setForeground(KaiTheme.KAI_ORANGE);

        infoGrid.add(KaiTheme.createDetailKey("Kode Booking"));
        infoGrid.add(lblKodeBooking);
        infoGrid.add(KaiTheme.createDetailKey("Kereta / Layanan"));
        infoGrid.add(lblKereta);
        infoGrid.add(KaiTheme.createDetailKey("Rute Perjalanan"));
        infoGrid.add(lblRute);
        infoGrid.add(KaiTheme.createDetailKey("Tanggal & Jam"));
        infoGrid.add(lblTanggalJam);
        infoGrid.add(KaiTheme.createDetailKey("Jumlah Tiket"));
        infoGrid.add(lblJumlahTiket);
        infoGrid.add(KaiTheme.createDetailKey("Total Harga"));
        infoGrid.add(lblTotalHarga);

        detailCard.add(lblDetailTitle, BorderLayout.NORTH);
        detailCard.add(infoGrid, BorderLayout.CENTER);

        RoundedCardPanel paxCard = new RoundedCardPanel(new BorderLayout(0, 10), new EmptyBorder(16, 18, 16, 18));
        paxCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblPaxTitle = new JLabel("Daftar Penumpang");
        lblPaxTitle.setFont(KaiTheme.fontBold(15));
        lblPaxTitle.setForeground(KaiTheme.KAI_BLUE);

        paxListPanel = new JPanel();
        paxListPanel.setLayout(new BoxLayout(paxListPanel, BoxLayout.Y_AXIS));
        paxListPanel.setBackground(KaiTheme.SURFACE_WHITE);

        JScrollPane paxScroll = new JScrollPane(paxListPanel);
        paxScroll.setBorder(BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT));
        paxScroll.getViewport().setBackground(KaiTheme.SURFACE_WHITE);
        paxScroll.setPreferredSize(new Dimension(380, 150));

        paxCard.add(lblPaxTitle, BorderLayout.NORTH);
        paxCard.add(paxScroll, BorderLayout.CENTER);

        leftStack.add(detailCard);
        leftStack.add(Box.createVerticalStrut(12));
        leftStack.add(paxCard);

        // Kanan: Pembayaran Manual
        AccentCardPanel paymentCard = new AccentCardPanel(new BorderLayout(0, 14), new EmptyBorder(18, 22, 18, 20), KaiTheme.KAI_ORANGE);

        JPanel payTop = new JPanel();
        payTop.setOpaque(false);
        payTop.setLayout(new BoxLayout(payTop, BoxLayout.Y_AXIS));

        JLabel lblPayTitle = new JLabel("Pembayaran Tiket");
        lblPayTitle.setFont(KaiTheme.fontBold(17));
        lblPayTitle.setForeground(KaiTheme.KAI_BLUE);
        lblPayTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTagihanSub = KaiTheme.createDetailKey("Total Tagihan:");
        lblTagihanSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTagihanBesar = new JLabel("Rp 0");
        lblTagihanBesar.setFont(KaiTheme.fontBold(26));
        lblTagihanBesar.setForeground(KaiTheme.KAI_ORANGE);
        lblTagihanBesar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblInputUang = KaiTheme.createFieldLabel("Masukkan Nominal Uang Pembayaran:");
        lblInputUang.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtNominalBayar = KaiTheme.createInputField(260, 40);
        txtNominalBayar.setFont(KaiTheme.fontBold(16));
        txtNominalBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtNominalBayar.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtNominalBayar.addActionListener(e -> prosesPembayaran());
        txtNominalBayar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePreviewKembalian();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePreviewKembalian();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePreviewKembalian();
            }
        });

        // Tombol Nominal Cepat
        JPanel quickRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quickRow.setOpaque(false);
        quickRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        KaiButton btnUangPas = new KaiButton("Uang Pas", KaiButton.Style.SUBTLE, 11, 5, 10);
        btnUangPas.addActionListener(e -> {
            if (activePesanan != null) {
                txtNominalBayar.setText(String.valueOf(activePesanan.totalHarga));
            }
        });
        KaiButton btnPlus50 = new KaiButton("+50.000", KaiButton.Style.SUBTLE, 11, 5, 10);
        btnPlus50.addActionListener(e -> tambahNominal(50000));
        KaiButton btnPlus100 = new KaiButton("+100.000", KaiButton.Style.SUBTLE, 11, 5, 10);
        btnPlus100.addActionListener(e -> tambahNominal(100000));
        KaiButton btnReset = new KaiButton("Reset", KaiButton.Style.SUBTLE, 11, 5, 10);
        btnReset.addActionListener(e -> txtNominalBayar.setText(""));
        quickRow.add(btnUangPas);
        quickRow.add(btnPlus50);
        quickRow.add(btnPlus100);
        quickRow.add(btnReset);

        lblPreviewKembalian = new JLabel("Masukkan nominal pembayaran untuk menghitung kembalian.");
        lblPreviewKembalian.setFont(KaiTheme.FONT_LABEL);
        lblPreviewKembalian.setForeground(KaiTheme.TEXT_MUTED);
        lblPreviewKembalian.setAlignmentX(Component.LEFT_ALIGNMENT);

        payTop.add(lblPayTitle);
        payTop.add(Box.createVerticalStrut(12));
        payTop.add(lblTagihanSub);
        payTop.add(Box.createVerticalStrut(2));
        payTop.add(lblTagihanBesar);
        payTop.add(Box.createVerticalStrut(16));
        payTop.add(lblInputUang);
        payTop.add(Box.createVerticalStrut(6));
        payTop.add(txtNominalBayar);
        payTop.add(Box.createVerticalStrut(8));
        payTop.add(quickRow);
        payTop.add(Box.createVerticalStrut(12));
        payTop.add(lblPreviewKembalian);

        // Tombol Aksi
        JPanel actionStack = new JPanel(new GridLayout(3, 1, 0, 10));
        actionStack.setOpaque(false);

        KaiButton btnBayar = new KaiButton("Bayar Sekarang", KaiButton.Style.PRIMARY, 13, 10, 16);
        btnBayar.addActionListener(e -> prosesPembayaran());

        KaiButton btnBayarNanti = new KaiButton("Bayar Nanti", KaiButton.Style.SECONDARY, 13, 10, 16);
        btnBayarNanti.addActionListener(e -> prosesBayarNanti());

        KaiButton btnCancel = new KaiButton("Cancel Booking", KaiButton.Style.OUTLINE_DANGER, 13, 11, 16);
        btnCancel.addActionListener(e -> prosesCancelBooking());

        actionStack.add(btnBayar);
        actionStack.add(btnBayarNanti);
        actionStack.add(btnCancel);

        paymentCard.add(payTop, BorderLayout.CENTER);
        paymentCard.add(actionStack, BorderLayout.SOUTH);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.57;
        gbc.insets = new Insets(0, 0, 0, 14);
        centerGrid.add(leftStack, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.43;
        gbc.insets = new Insets(0, 0, 0, 0);
        centerGrid.add(paymentCard, gbc);

        add(topStack, BorderLayout.NORTH);
        add(centerGrid, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        // Data pesanan dimuat lewat loadPesanan(...)
    }

    public void loadPesanan(PesananNode pesanan, int[] detailPerjalanan) {
        this.activePesanan = pesanan;
        this.activeDetail = detailPerjalanan;

        if (pesanan == null) {
            return;
        }

        String namaKereta = (pesanan.jadwal != null && pesanan.jadwal.parentKereta != null)
                ? pesanan.jadwal.parentKereta.namaKereta : "-";
        String tipeKereta = (pesanan.jadwal != null && pesanan.jadwal.parentKereta != null)
                ? pesanan.jadwal.parentKereta.tipeKereta : "-";
        int sisaStok = pesanan.jadwal != null ? pesanan.jadwal.stokTiket : 0;

        lblWarnText.setText("Stok sejumlah " + pesanan.jumlahTiket + " kursi sedang ditahan untuk booking "
                + pesanan.kodeBooking + ". Sisa stok jadwal: " + sisaStok + " kursi.");

        lblKodeBooking.setText(pesanan.kodeBooking + "  [" + pesanan.statusBayar + "]");
        lblKereta.setText(namaKereta + " - " + tipeKereta);
        lblRute.setText(KaiTheme.ambilNamaStasiun(graph, pesanan.stasiunNaik) + " \u2192 "
                + KaiTheme.ambilNamaStasiun(graph, pesanan.stasiunTurun));

        String jamText = "-";
        if (pesanan.jadwal != null) {
            if (detailPerjalanan != null && detailPerjalanan.length >= 3) {
                String durasi = scheduleService != null ? scheduleService.formatDurasi(detailPerjalanan[2]) : (detailPerjalanan[2] + "m");
                jamText = pesanan.jadwal.formatMenitKeJam(detailPerjalanan[0])
                        + " \u2192 " + pesanan.jadwal.formatMenitKeJam(detailPerjalanan[1])
                        + "  |  " + durasi;
            } else {
                jamText = pesanan.jadwal.formatMenitKeJam(pesanan.jadwal.jamBerangkatMenit);
            }
        }
        lblTanggalJam.setText(pesanan.tanggalBerangkat + "  |  " + jamText);
        lblJumlahTiket.setText(pesanan.jumlahTiket + " Penumpang");
        lblTotalHarga.setText(KaiTheme.formatRupiah(pesanan.totalHarga));
        lblTagihanBesar.setText(KaiTheme.formatRupiah(pesanan.totalHarga));

        // Daftar Penumpang
        paxListPanel.removeAll();
        PenumpangNode pn = pesanan.firstPenumpang;
        int no = 1;
        while (pn != null) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(no % 2 == 1 ? KaiTheme.ROW_ALT : KaiTheme.SURFACE_WHITE);
            row.setBorder(new EmptyBorder(8, 12, 8, 12));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            JLabel lblPn = new JLabel(no + ". " + pn.namaPenumpang + "   |   NIK: " + pn.nik + "   |   HP: " + pn.noTelp);
            lblPn.setFont(KaiTheme.FONT_SMALL);
            lblPn.setForeground(KaiTheme.TEXT_DARK);
            row.add(lblPn, BorderLayout.WEST);
            paxListPanel.add(row);
            pn = pn.next;
            no++;
        }
        if (no == 1) {
            JLabel kosong = new JLabel("  Belum ada data penumpang");
            kosong.setFont(KaiTheme.fontItalic(12));
            kosong.setForeground(KaiTheme.TEXT_MUTED);
            paxListPanel.add(kosong);
        }
        paxListPanel.revalidate();
        paxListPanel.repaint();

        txtNominalBayar.setText("");
        updatePreviewKembalian();
    }

    private void tambahNominal(int tambahan) {
        int sekarang = parseNominalAman(txtNominalBayar.getText());
        txtNominalBayar.setText(String.valueOf(sekarang + tambahan));
    }

    private void updatePreviewKembalian() {
        if (activePesanan == null) {
            lblPreviewKembalian.setText("-");
            return;
        }
        String raw = txtNominalBayar.getText() == null ? "" : txtNominalBayar.getText().trim();
        if (raw.isEmpty()) {
            lblPreviewKembalian.setForeground(KaiTheme.TEXT_MUTED);
            lblPreviewKembalian.setText("Masukkan nominal pembayaran untuk menghitung kembalian.");
            return;
        }
        String bersih = raw.replace(".", "").replace(",", "");
        try {
            int uang = Integer.parseInt(bersih);
            if (uang < activePesanan.totalHarga) {
                int kurang = activePesanan.totalHarga - uang;
                lblPreviewKembalian.setForeground(KaiTheme.DANGER_RED);
                lblPreviewKembalian.setText("Nominal kurang " + KaiTheme.formatRupiah(kurang));
            } else {
                int kembali = uang - activePesanan.totalHarga;
                lblPreviewKembalian.setForeground(KaiTheme.GREEN_OK);
                lblPreviewKembalian.setText("Estimasi Kembalian: " + KaiTheme.formatRupiah(kembali));
            }
        } catch (NumberFormatException ex) {
            lblPreviewKembalian.setForeground(KaiTheme.DANGER_RED);
            lblPreviewKembalian.setText("Format nominal tidak valid, masukkan angka saja.");
        }
    }

    private void prosesPembayaran() {
        if (activePesanan == null || bookingService == null || mllPesan == null) {
            return;
        }
        String raw = txtNominalBayar.getText() == null ? "" : txtNominalBayar.getText().trim();
        if (raw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal uang pembayaran terlebih dahulu.", "Input Kosong", JOptionPane.WARNING_MESSAGE);
            txtNominalBayar.requestFocusInWindow();
            return;
        }

        try {
            String bersih = raw.replace(".", "").replace(",", "");
            int uangInput = Integer.parseInt(bersih);
            int kembalian = bookingService.prosesBayar(mllPesan, activePesanan.kodeBooking, uangInput);
            if (kembalian >= 0) {
                tampilkanModalETicket(activePesanan);
                if (reviewActionListener != null) {
                    reviewActionListener.onPaymentSuccess(activePesanan);
                }
            } else if (kembalian == -2) {
                int kurang = activePesanan.totalHarga - uangInput;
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

    private void prosesBayarNanti() {
        if (activePesanan == null) {
            return;
        }
        JOptionPane.showMessageDialog(
            this,
            "Pesanan " + activePesanan.kodeBooking + " disimpan di menu Keranjang dengan status BELUM_BAYAR.\nAnda dapat melanjutkan pembayaran atau membatalkannya kapan saja.",
            "Tersimpan di Keranjang",
            JOptionPane.INFORMATION_MESSAGE
        );
        if (reviewActionListener != null) {
            reviewActionListener.onSaveToCart(activePesanan);
        }
    }

    private void prosesCancelBooking() {
        if (activePesanan == null || bookingService == null || mllPesan == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin membatalkan pesanan " + activePesanan.kodeBooking + "?\nStok sejumlah "
                + activePesanan.jumlahTiket + " tiket akan dikembalikan ke jadwal.",
            "Konfirmasi Cancel Booking",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = bookingService.cancelBooking(mllPesan, activePesanan.kodeBooking);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Booking dibatalkan dan stok tiket telah dikembalikan.", "Berhasil Dibatalkan", JOptionPane.INFORMATION_MESSAGE);
                activePesanan = null;
                if (reviewActionListener != null) {
                    reviewActionListener.onBookingCancelled();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Gagal membatalkan booking.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void tampilkanModalETicket(PesananNode p) {
        String jamStr = "-";
        if (p.jadwal != null) {
            if (activeDetail != null && activeDetail.length >= 2) {
                jamStr = p.jadwal.formatMenitKeJam(activeDetail[0]) + " \u2192 " + p.jadwal.formatMenitKeJam(activeDetail[1]);
            } else {
                jamStr = p.jadwal.formatMenitKeJam(p.jadwal.jamBerangkatMenit);
            }
        }
        ETicketDialog dialog = new ETicketDialog(
            this, p,
            "Pembayaran Berhasil - E-Ticket",
            "PEMBAYARAN LUNAS - E-TICKET KAI JATIM",
            "Jam Perjalanan", jamStr,
            "KAI000", "Lihat di Tiket Saya",
            500, 520
        );
        dialog.setVisible(true);
    }

    private int parseNominalAman(String text) {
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
}
