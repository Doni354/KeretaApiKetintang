package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.component.AccentCardPanel;
import com.kai.ketintang.gui.component.BaseKaiPanel;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.RoundedCardPanel;
import com.kai.ketintang.gui.component.StepIndicatorBar;
import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.UserNode;
import com.kai.ketintang.service.BookingService;
import com.kai.ketintang.service.ScheduleService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PassengerFormPanel extends BaseKaiPanel {

    public interface NavigationListener {
        void onBackToSearch();
        void onBookingCreated(PesananNode pesanan, int[] detailPerjalanan);
    }

    private static class PassengerRow {
        final JTextField txtNama;
        final JTextField txtNik;
        final JTextField txtTelp;

        PassengerRow(JTextField txtNama, JTextField txtNik, JTextField txtTelp) {
            this.txtNama = txtNama;
            this.txtNik = txtNik;
            this.txtTelp = txtTelp;
        }
    }

    private final GraphStasiun graph;
    private final MLLPemesanan mllPesan;
    private final BookingService bookingService;
    private final ScheduleService scheduleService;
    private final UserNode currentUser;
    private final NavigationListener navListener;

    private final JLabel lblKeretaInfo;
    private final JLabel lblRuteInfo;
    private final JLabel lblHargaInfo;
    private final JPanel formListContainer;
    private final List<PassengerRow> passengerRows;

    private JadwalNode selectedJadwal;
    private String selectedAsal;
    private String selectedTujuan;
    private String selectedTanggal;
    private int selectedJumlah;
    private int[] selectedDetail;

    public PassengerFormPanel(GraphStasiun graph, MLLPemesanan mllPesan,
                              BookingService bookingService, ScheduleService scheduleService,
                              UserNode currentUser, NavigationListener navListener) {
        super(14, 20, 28);
        this.graph = graph;
        this.mllPesan = mllPesan;
        this.bookingService = bookingService;
        this.scheduleService = scheduleService;
        this.currentUser = currentUser;
        this.navListener = navListener;
        this.passengerRows = new ArrayList<>();

        // --- Top: Header + Step Bar + Ringkasan Perjalanan ---
        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setBackground(KaiTheme.BG_LIGHT);

        JPanel headerRow = new JPanel(new BorderLayout(12, 0));
        headerRow.setBackground(KaiTheme.BG_LIGHT);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Lengkapi identitas setiap penumpang. Stok tiket akan langsung ditahan saat lanjut ke Review.");
        headerRow.add(createTitleBlock("Form Data Penumpang", subtitle, 23), BorderLayout.CENTER);
        headerRow.add(new StepIndicatorBar(2), BorderLayout.EAST);

        // Ringkasan perjalanan
        AccentCardPanel summaryCard = new AccentCardPanel(new BorderLayout(16, 4), new EmptyBorder(14, 20, 14, 18), KaiTheme.KAI_BLUE);
        summaryCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel summaryLeft = new JPanel(new GridLayout(2, 1, 0, 4));
        summaryLeft.setOpaque(false);
        lblKeretaInfo = new JLabel("Belum ada jadwal dipilih");
        lblKeretaInfo.setFont(KaiTheme.FONT_CARD_TITLE);
        lblKeretaInfo.setForeground(KaiTheme.KAI_BLUE);
        lblRuteInfo = new JLabel("-");
        lblRuteInfo.setFont(KaiTheme.FONT_BODY);
        lblRuteInfo.setForeground(KaiTheme.TEXT_BODY);
        summaryLeft.add(lblKeretaInfo);
        summaryLeft.add(lblRuteInfo);

        lblHargaInfo = new JLabel("Rp 0");
        lblHargaInfo.setFont(KaiTheme.fontBold(18));
        lblHargaInfo.setForeground(KaiTheme.KAI_ORANGE);
        lblHargaInfo.setHorizontalAlignment(SwingConstants.RIGHT);

        summaryCard.add(summaryLeft, BorderLayout.CENTER);
        summaryCard.add(lblHargaInfo, BorderLayout.EAST);

        topStack.add(headerRow);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(summaryCard);

        // --- Center: Form Dinamis N Penumpang ---
        formListContainer = new JPanel();
        formListContainer.setLayout(new BoxLayout(formListContainer, BoxLayout.Y_AXIS));
        formListContainer.setBackground(KaiTheme.BG_LIGHT);

        // --- Footer Aksi ---
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(KaiTheme.BG_LIGHT);
        footer.setBorder(new EmptyBorder(6, 0, 0, 0));

        JLabel lblNote = new JLabel("Pastikan Nama, NIK, dan No. Telepon terisi dengan benar.");
        lblNote.setFont(KaiTheme.fontItalic(12));
        lblNote.setForeground(KaiTheme.TEXT_MUTED);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnGroup.setBackground(KaiTheme.BG_LIGHT);
        KaiButton btnKembali = new KaiButton("\u2190 Kembali ke Jadwal", KaiButton.Style.OUTLINE_PRIMARY, 13, 10, 18);
        btnKembali.addActionListener(e -> {
            if (navListener != null) {
                navListener.onBackToSearch();
            }
        });
        KaiButton btnLanjut = new KaiButton("Lanjut ke Review Pemesanan \u2192", KaiButton.Style.PRIMARY, 13, 10, 20);
        btnLanjut.addActionListener(e -> prosesLanjutReview());
        btnGroup.add(btnKembali);
        btnGroup.add(btnLanjut);

        footer.add(lblNote, BorderLayout.WEST);
        footer.add(btnGroup, BorderLayout.EAST);

        add(topStack, BorderLayout.NORTH);
        add(createCleanScrollPane(formListContainer), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    @Override
    public void refreshData() {
        // Data dimuat khusus saat jadwal dipilih melalui loadSelection(...)
    }

    public void loadSelection(JadwalNode jadwal, String stasiunAsal, String stasiunTujuan,
                              String tanggalBerangkat, int jumlahPenumpang, int[] detailPerjalanan) {
        this.selectedJadwal = jadwal;
        this.selectedAsal = stasiunAsal;
        this.selectedTujuan = stasiunTujuan;
        this.selectedTanggal = tanggalBerangkat;
        this.selectedJumlah = Math.max(1, jumlahPenumpang);
        this.selectedDetail = detailPerjalanan;

        String namaKereta = (jadwal != null && jadwal.parentKereta != null) ? jadwal.parentKereta.namaKereta : "-";
        String tipeKereta = (jadwal != null && jadwal.parentKereta != null) ? jadwal.parentKereta.tipeKereta : "-";
        String jamInfo = "";
        if (jadwal != null && detailPerjalanan != null && detailPerjalanan.length >= 4) {
            String durasi = scheduleService != null ? scheduleService.formatDurasi(detailPerjalanan[2]) : (detailPerjalanan[2] + "m");
            jamInfo = "  |  " + jadwal.formatMenitKeJam(detailPerjalanan[0])
                    + " \u2192 " + jadwal.formatMenitKeJam(detailPerjalanan[1])
                    + "  |  " + durasi + ", " + detailPerjalanan[3] + " km";
        }

        lblKeretaInfo.setText(namaKereta + " - " + tipeKereta + "  [" + (jadwal != null ? jadwal.idJadwal : "-") + "]");
        lblRuteInfo.setText(KaiTheme.ambilNamaStasiun(graph, stasiunAsal) + " \u2192 "
                + KaiTheme.ambilNamaStasiun(graph, stasiunTujuan) + "  |  Tanggal: " + tanggalBerangkat + jamInfo);

        int totalHarga = (jadwal != null) ? (jadwal.hargaTiket * this.selectedJumlah) : 0;
        lblHargaInfo.setText("<html><div style='text-align:right;'>Total: " + KaiTheme.formatRupiah(totalHarga)
                + "<br><span style='font-size:10px;color:#64748B;font-weight:normal;'>"
                + this.selectedJumlah + " Penumpang</span></div></html>");

        bangunFormPenumpang(this.selectedJumlah);
    }

    private void bangunFormPenumpang(int jumlah) {
        formListContainer.removeAll();
        passengerRows.clear();

        int i = 0;
        while (i < jumlah) {
            final int nomor = i + 1;
            RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(0, 10), new EmptyBorder(14, 18, 16, 18));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 146));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel cardHeader = new JPanel(new BorderLayout());
            cardHeader.setOpaque(false);
            JLabel lblNo = new JLabel("Data Penumpang #" + nomor);
            lblNo.setFont(KaiTheme.fontBold(14));
            lblNo.setForeground(KaiTheme.KAI_BLUE);
            cardHeader.add(lblNo, BorderLayout.WEST);

            JTextField txtNama = KaiTheme.createInputField(180, 34);
            JTextField txtNik = KaiTheme.createInputField(180, 34);
            JTextField txtTelp = KaiTheme.createInputField(180, 34);

            if (nomor == 1 && currentUser != null && currentUser.namaLengkap != null) {
                KaiButton btnAutoFill = new KaiButton("Isi dari Akun", KaiButton.Style.TINT_BLUE, 11, 4, 10);
                btnAutoFill.addActionListener(e -> {
                    txtNama.setText(currentUser.namaLengkap);
                    txtNik.requestFocusInWindow();
                });
                cardHeader.add(btnAutoFill, BorderLayout.EAST);
            }

            JPanel fieldsGrid = new JPanel(new GridLayout(2, 3, 14, 4));
            fieldsGrid.setOpaque(false);
            fieldsGrid.add(KaiTheme.createFieldLabel("Nama Lengkap *"));
            fieldsGrid.add(KaiTheme.createFieldLabel("NIK / No. Identitas *"));
            fieldsGrid.add(KaiTheme.createFieldLabel("No. Telepon *"));
            fieldsGrid.add(txtNama);
            fieldsGrid.add(txtNik);
            fieldsGrid.add(txtTelp);

            card.add(cardHeader, BorderLayout.NORTH);
            card.add(fieldsGrid, BorderLayout.CENTER);

            passengerRows.add(new PassengerRow(txtNama, txtNik, txtTelp));
            formListContainer.add(card);
            formListContainer.add(Box.createVerticalStrut(12));
            i++;
        }

        formListContainer.revalidate();
        formListContainer.repaint();
    }

    private void prosesLanjutReview() {
        if (selectedJadwal == null || bookingService == null || mllPesan == null || currentUser == null) {
            JOptionPane.showMessageDialog(this, "Data jadwal atau akun belum lengkap.", "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int n = passengerRows.size();
        String[][] dataPenumpang = new String[n][3];
        String errorMsg = null;

        int i = 0;
        while (i < n && errorMsg == null) {
            PassengerRow row = passengerRows.get(i);
            String nama = row.txtNama.getText() == null ? "" : row.txtNama.getText().trim();
            String nik = row.txtNik.getText() == null ? "" : row.txtNik.getText().trim();
            String telp = row.txtTelp.getText() == null ? "" : row.txtTelp.getText().trim();

            if (nama.isEmpty() || nik.isEmpty() || telp.isEmpty()) {
                errorMsg = "Semua kolom pada Penumpang #" + (i + 1) + " wajib diisi.";
            } else if (!isAllDigits(nik) || nik.length() < 8 || nik.length() > 20) {
                errorMsg = "NIK Penumpang #" + (i + 1) + " harus berupa angka 8 sampai 20 digit.";
            } else if (!isAllDigits(telp) || telp.length() < 8 || telp.length() > 15) {
                errorMsg = "No. Telepon Penumpang #" + (i + 1) + " harus berupa angka 8 sampai 15 digit.";
            } else {
                dataPenumpang[i][0] = nama;
                dataPenumpang[i][1] = nik;
                dataPenumpang[i][2] = telp;
                i++;
            }
        }

        if (errorMsg != null) {
            JOptionPane.showMessageDialog(this, errorMsg, "Validasi Data Penumpang", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!bookingService.validasiDataPenumpang(dataPenumpang)) {
            JOptionPane.showMessageDialog(this, "Data penumpang tidak valid. Pastikan seluruh kolom terisi.", "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PesananNode pesananBaru = bookingService.buatPesanan(
            mllPesan, currentUser, selectedJadwal, selectedTanggal,
            selectedAsal, selectedTujuan, dataPenumpang
        );

        if (pesananBaru == null) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal membuat pesanan. Stok tiket mungkin sudah tidak mencukupi, sisa " + selectedJadwal.stokTiket + " kursi.",
                "Pemesanan Gagal",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if (navListener != null) {
            navListener.onBookingCreated(pesananBaru, selectedDetail);
        }
    }

    private boolean isAllDigits(String text) {
        boolean valid = (text != null && !text.isEmpty());
        int idx = 0;
        while (valid && idx < text.length()) {
            if (!Character.isDigit(text.charAt(idx))) {
                valid = false;
            } else {
                idx++;
            }
        }
        return valid;
    }
}
