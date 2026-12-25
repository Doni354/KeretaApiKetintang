package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.BSTJadwal;
import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLKeretaJadwal;
import com.kai.ketintang.gui.component.BaseKaiPanel;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.RoundedCardPanel;
import com.kai.ketintang.gui.component.StepIndicatorBar;
import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.model.StasiunNode;
import com.kai.ketintang.service.ScheduleService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class SearchSchedulePanel extends BaseKaiPanel {

    public interface SelectionListener {
        void onScheduleSelected(JadwalNode jadwal, String stasiunAsal, String stasiunTujuan,
                                String tanggalBerangkat, int jumlahPenumpang, int[] detailPerjalanan);
    }

    private static class StationOption {
        final String kode;
        final String nama;
        final String kota;

        StationOption(StasiunNode node) {
            this.kode = node.kodeStasiun;
            this.nama = node.namaStasiun;
            this.kota = node.kota;
        }

        @Override
        public String toString() {
            return kode + " - " + nama + ", " + kota;
        }
    }

    private final GraphStasiun graph;
    private final MLLKeretaJadwal mllKereta;
    private final BSTJadwal bstJadwal;
    private final ScheduleService scheduleService;
    private final SelectionListener selectionListener;
    private final SimpleDateFormat dateFmt;

    private String selectedTipe;
    private final KaiButton btnTipeLokal;
    private final KaiButton btnTipeAntarkota;
    private final JComboBox<StationOption> cbAsal;
    private final JComboBox<StationOption> cbTujuan;
    private final JSpinner spTanggal;
    private final JSpinner spJumlah;
    private final JLabel lblResultSummary;
    private final JPanel resultListPanel;

    private boolean hasSearched;
    private String lastAsal;
    private String lastTujuan;
    private String lastTanggal;
    private int lastJumlah;

    public SearchSchedulePanel(GraphStasiun graph, MLLKeretaJadwal mllKereta,
                               BSTJadwal bstJadwal, ScheduleService scheduleService,
                               SelectionListener selectionListener) {
        super(14, 20, 28);
        this.graph = graph;
        this.mllKereta = mllKereta;
        this.bstJadwal = bstJadwal;
        this.scheduleService = scheduleService;
        this.selectionListener = selectionListener;
        this.selectedTipe = "Lokal Jatim";
        this.hasSearched = false;
        this.dateFmt = new SimpleDateFormat("yyyy-MM-dd");

        // --- Header + Step Indicator + Form Card ---
        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setBackground(KaiTheme.BG_LIGHT);

        JPanel headerRow = new JPanel(new BorderLayout(12, 0));
        headerRow.setBackground(KaiTheme.BG_LIGHT);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Pilih tipe layanan, rute perjalanan, tanggal berangkat, dan jumlah penumpang");
        headerRow.add(createTitleBlock("Cari & Pesan Tiket Kereta", subtitle, 23), BorderLayout.CENTER);
        headerRow.add(new StepIndicatorBar(1), BorderLayout.EAST);

        // Form Card
        RoundedCardPanel formCard = new RoundedCardPanel(new BorderLayout(0, 14), new EmptyBorder(16, 18, 16, 18));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Baris 1: Pilih Tipe Layanan
        JPanel tipeRow = new JPanel(new BorderLayout(12, 0));
        tipeRow.setOpaque(false);
        JLabel lblTipe = new JLabel("1. Tipe Layanan:");
        lblTipe.setFont(KaiTheme.FONT_BODY_BOLD);
        lblTipe.setForeground(KaiTheme.TEXT_DARK);

        JPanel tipeBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tipeBtns.setOpaque(false);
        btnTipeLokal = new KaiButton("Kereta Lokal Jawa Timur", KaiButton.Style.TEAL, 12, 8, 16);
        btnTipeAntarkota = new KaiButton("Kereta Antarkota", KaiButton.Style.SUBTLE, 12, 8, 16);
        btnTipeLokal.addActionListener(e -> setTipeLayanan("Lokal Jatim"));
        btnTipeAntarkota.addActionListener(e -> setTipeLayanan("Antarkota"));
        tipeBtns.add(btnTipeLokal);
        tipeBtns.add(btnTipeAntarkota);

        tipeRow.add(lblTipe, BorderLayout.WEST);
        tipeRow.add(tipeBtns, BorderLayout.CENTER);

        // Baris 2: Detail Perjalanan
        JPanel detailGrid = new JPanel(new GridBagLayout());
        detailGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        cbAsal = new JComboBox<>();
        cbAsal.setFont(KaiTheme.FONT_BODY);
        cbAsal.setPreferredSize(new Dimension(240, 34));

        cbTujuan = new JComboBox<>();
        cbTujuan.setFont(KaiTheme.FONT_BODY);
        cbTujuan.setPreferredSize(new Dimension(240, 34));

        KaiButton btnSwap = new KaiButton("\u21C4", KaiButton.Style.TINT_BLUE, 15, 0, 0);
        btnSwap.setToolTipText("Tukar Stasiun Asal dan Tujuan");
        btnSwap.setPreferredSize(new Dimension(42, 34));
        btnSwap.addActionListener(e -> tukarStasiun());

        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        spTanggal = new JSpinner(dateModel);
        spTanggal.setEditor(new JSpinner.DateEditor(spTanggal, "yyyy-MM-dd"));
        spTanggal.setFont(KaiTheme.FONT_BODY);
        spTanggal.setPreferredSize(new Dimension(130, 34));

        KaiButton btnHariIni = new KaiButton("Hari Ini", KaiButton.Style.SUBTLE, 11, 6, 10);
        btnHariIni.addActionListener(e -> setTanggalSpinner(LocalDate.now()));
        KaiButton btnBesok = new KaiButton("Besok", KaiButton.Style.SUBTLE, 11, 6, 10);
        btnBesok.addActionListener(e -> setTanggalSpinner(LocalDate.now().plusDays(1)));

        JPanel dateWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        dateWrap.setOpaque(false);
        dateWrap.add(spTanggal);
        dateWrap.add(btnHariIni);
        dateWrap.add(btnBesok);

        spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        spJumlah.setFont(KaiTheme.FONT_BODY_BOLD);
        spJumlah.setPreferredSize(new Dimension(74, 34));

        KaiButton btnCari = new KaiButton("Cari Jadwal Kereta", KaiButton.Style.PRIMARY);
        btnCari.setPreferredSize(new Dimension(170, 36));
        btnCari.addActionListener(e -> jalankanPencarian());

        // Labels Row
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0.34;
        detailGrid.add(KaiTheme.createFieldLabel("Stasiun Keberangkatan"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        detailGrid.add(new JLabel(""), gbc);
        gbc.gridx = 2;
        gbc.weightx = 0.34;
        detailGrid.add(KaiTheme.createFieldLabel("Stasiun Tujuan"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.24;
        detailGrid.add(KaiTheme.createFieldLabel("Tanggal Berangkat"), gbc);
        gbc.gridx = 4;
        gbc.weightx = 0.08;
        detailGrid.add(KaiTheme.createFieldLabel("Penumpang"), gbc);

        // Controls Row
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.34;
        detailGrid.add(cbAsal, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        detailGrid.add(btnSwap, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0.34;
        detailGrid.add(cbTujuan, gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.24;
        detailGrid.add(dateWrap, gbc);
        gbc.gridx = 4;
        gbc.weightx = 0.08;
        detailGrid.add(spJumlah, gbc);

        JPanel formFooter = new JPanel(new BorderLayout());
        formFooter.setOpaque(false);
        lblResultSummary = new JLabel("Pilih stasiun asal dan tujuan lalu tekan Cari Jadwal Kereta.");
        lblResultSummary.setFont(KaiTheme.FONT_SMALL);
        lblResultSummary.setForeground(KaiTheme.TEXT_MUTED);
        formFooter.add(lblResultSummary, BorderLayout.WEST);
        formFooter.add(btnCari, BorderLayout.EAST);

        formCard.add(tipeRow, BorderLayout.NORTH);
        formCard.add(detailGrid, BorderLayout.CENTER);
        formCard.add(formFooter, BorderLayout.SOUTH);

        topStack.add(headerRow);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(formCard);

        // --- Daftar Hasil Pencarian ---
        resultListPanel = new JPanel();
        resultListPanel.setLayout(new BoxLayout(resultListPanel, BoxLayout.Y_AXIS));
        resultListPanel.setBackground(KaiTheme.BG_LIGHT);

        add(topStack, BorderLayout.NORTH);
        add(createCleanScrollPane(resultListPanel), BorderLayout.CENTER);

        setTipeLayanan("Lokal Jatim");
    }

    @Override
    public void refreshData() {
        refreshLastSearch();
    }

    public void setTipeLayanan(String tipe) {
        this.selectedTipe = ("Antarkota".equalsIgnoreCase(tipe)) ? "Antarkota" : "Lokal Jatim";
        boolean isLokal = "Lokal Jatim".equalsIgnoreCase(selectedTipe);
        btnTipeLokal.setToggleState(isLokal, KaiTheme.TEAL, 8, 16);
        btnTipeAntarkota.setToggleState(!isLokal, KaiTheme.KAI_BLUE, 8, 16);
        muatDropdownStasiun();
        this.hasSearched = false;
        tampilkanPlaceholder("Pilih stasiun asal dan tujuan untuk layanan " + selectedTipe
                + ", lalu klik \"Cari Jadwal Kereta\".");
        lblResultSummary.setText("Menampilkan stasiun yang dilalui layanan " + selectedTipe + ".");
    }

    public void setTanggalDefault(String tanggalIso) {
        if (tanggalIso != null && tanggalIso.trim().length() == 10) {
            try {
                LocalDate parsed = LocalDate.parse(tanggalIso.trim());
                setTanggalSpinner(parsed);
            } catch (Exception ignored) {
                // Abaikan format tanggal tidak valid
            }
        }
    }

    public void refreshLastSearch() {
        if (hasSearched && lastAsal != null && lastTujuan != null && lastTanggal != null) {
            tampilkanHasilPencarian(lastAsal, lastTujuan, lastTanggal, lastJumlah);
        }
    }

    private void setTanggalSpinner(LocalDate localDate) {
        Date utilDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        spTanggal.setValue(utilDate);
    }

    private void muatDropdownStasiun() {
        cbAsal.removeAllItems();
        cbTujuan.removeAllItems();

        if (scheduleService != null && graph != null && mllKereta != null) {
            StasiunNode[] daftar = scheduleService.getStasiunByTipe(graph, mllKereta, selectedTipe);
            int i = 0;
            while (i < daftar.length) {
                cbAsal.addItem(new StationOption(daftar[i]));
                cbTujuan.addItem(new StationOption(daftar[i]));
                i++;
            }
            if (daftar.length >= 2) {
                cbAsal.setSelectedIndex(0);
                cbTujuan.setSelectedIndex(1);
            }
        }
    }

    private void tukarStasiun() {
        int idxAsal = cbAsal.getSelectedIndex();
        int idxTujuan = cbTujuan.getSelectedIndex();
        if (idxAsal >= 0 && idxTujuan >= 0) {
            cbAsal.setSelectedIndex(idxTujuan);
            cbTujuan.setSelectedIndex(idxAsal);
        }
    }

    private void jalankanPencarian() {
        StationOption optAsal = (StationOption) cbAsal.getSelectedItem();
        StationOption optTujuan = (StationOption) cbTujuan.getSelectedItem();
        if (optAsal == null || optTujuan == null) {
            JOptionPane.showMessageDialog(this, "Daftar stasiun belum tersedia.", "Informasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (optAsal.kode.equalsIgnoreCase(optTujuan.kode)) {
            JOptionPane.showMessageDialog(this, "Stasiun keberangkatan dan stasiun tujuan tidak boleh sama.", "Rute Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date dateVal = (Date) spTanggal.getValue();
        String tanggalStr = dateFmt.format(dateVal);
        int jumlah = ((Number) spJumlah.getValue()).intValue();

        this.hasSearched = true;
        this.lastAsal = optAsal.kode;
        this.lastTujuan = optTujuan.kode;
        this.lastTanggal = tanggalStr;
        this.lastJumlah = jumlah;

        tampilkanHasilPencarian(optAsal.kode, optTujuan.kode, tanggalStr, jumlah);
    }

    private void tampilkanHasilPencarian(String kodeAsal, String kodeTujuan, String tanggalStr, int jumlah) {
        resultListPanel.removeAll();

        JadwalNode[] hasil = (scheduleService != null && bstJadwal != null && graph != null)
                ? scheduleService.cariJadwalByRute(bstJadwal, graph, selectedTipe, kodeAsal, kodeTujuan, jumlah)
                : new JadwalNode[0];

        String namaAsal = KaiTheme.ambilNamaStasiun(graph, kodeAsal);
        String namaTujuan = KaiTheme.ambilNamaStasiun(graph, kodeTujuan);

        if (hasil == null || hasil.length == 0) {
            lblResultSummary.setText("Tidak ditemukan jadwal " + selectedTipe + " untuk rute "
                    + kodeAsal + " \u2192 " + kodeTujuan + " pada " + tanggalStr + ".");
            tampilkanPlaceholder("Tidak ada jadwal kereta " + selectedTipe + " yang melayani rute "
                    + namaAsal + " \u2192 " + namaTujuan + ". Coba tukar stasiun atau pilih layanan lain.");
        } else {
            lblResultSummary.setText("Ditemukan " + hasil.length + " jadwal " + selectedTipe
                    + "  |  " + kodeAsal + " \u2192 " + kodeTujuan + "  |  " + tanggalStr + "  |  " + jumlah
                    + " penumpang");

            int i = 0;
            while (i < hasil.length) {
                JadwalNode j = hasil[i];
                if (j != null) {
                    int[] detail = scheduleService.hitungDetailPerjalanan(graph, j, kodeAsal, kodeTujuan);
                    if (detail != null) {
                        resultListPanel.add(createScheduleCard(j, kodeAsal, kodeTujuan, tanggalStr, jumlah, detail));
                        resultListPanel.add(Box.createVerticalStrut(12));
                    }
                }
                i++;
            }
        }

        resultListPanel.revalidate();
        resultListPanel.repaint();
    }

    private JPanel createScheduleCard(JadwalNode j, String kodeAsal, String kodeTujuan,
                                      String tanggalStr, int jumlah, int[] detail) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(18, 6), new EmptyBorder(16, 20, 16, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 128));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        String namaKereta = (j.parentKereta != null) ? j.parentKereta.namaKereta : "-";
        String tipeKereta = (j.parentKereta != null) ? j.parentKereta.tipeKereta : "-";
        boolean tersedia = scheduleService.isStokTersedia(j, jumlah);

        String jamBerangkat = j.formatMenitKeJam(detail[0]);
        String jamTiba = j.formatMenitKeJam(detail[1]);
        String durasi = scheduleService.formatDurasi(detail[2]);
        int jarakKm = detail[3];

        // Kiri: Info Kereta & Waktu
        JPanel leftInfo = new JPanel(new GridLayout(3, 1, 0, 5));
        leftInfo.setOpaque(false);

        JPanel rowTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rowTop.setOpaque(false);
        JLabel lblNama = new JLabel(namaKereta);
        lblNama.setFont(KaiTheme.FONT_CARD_TITLE);
        lblNama.setForeground(KaiTheme.KAI_BLUE);

        JLabel lblId = new JLabel("[" + j.idJadwal + "]");
        lblId.setFont(KaiTheme.FONT_SMALL);
        lblId.setForeground(KaiTheme.TEXT_MUTED);

        rowTop.add(lblNama);
        rowTop.add(KaiTheme.createTypeBadge(tipeKereta));
        rowTop.add(lblId);

        JLabel lblWaktu = new JLabel(jamBerangkat + " " + kodeAsal + "  \u2192  " + jamTiba + " " + kodeTujuan
                + "   |   Durasi: " + durasi + "   |   Jarak: " + jarakKm + " km");
        lblWaktu.setFont(KaiTheme.fontBold(14));
        lblWaktu.setForeground(KaiTheme.TEXT_DARK);

        JLabel lblStasiunDetail = new JLabel(KaiTheme.ambilNamaStasiun(graph, kodeAsal) + " \u2192 "
                + KaiTheme.ambilNamaStasiun(graph, kodeTujuan) + "   |   Tanggal: " + tanggalStr);
        lblStasiunDetail.setFont(KaiTheme.FONT_SMALL);
        lblStasiunDetail.setForeground(KaiTheme.TEXT_MUTED);

        leftInfo.add(rowTop);
        leftInfo.add(lblWaktu);
        leftInfo.add(lblStasiunDetail);

        // Kanan: Harga, Status Stok & Tombol Pilih
        JPanel rightCol = new JPanel();
        rightCol.setOpaque(false);
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setPreferredSize(new Dimension(200, 92));

        JLabel lblHarga = new JLabel(KaiTheme.formatRupiah(j.hargaTiket) + " /org");
        lblHarga.setFont(KaiTheme.FONT_CARD_TITLE);
        lblHarga.setForeground(KaiTheme.KAI_ORANGE);
        lblHarga.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel lblStok = new JLabel(tersedia ? ("Tersedia, " + j.stokTiket + " kursi") : ("Habis, sisa " + j.stokTiket + " kursi"));
        lblStok.setFont(KaiTheme.FONT_LABEL);
        lblStok.setForeground(tersedia ? KaiTheme.GREEN_OK : KaiTheme.RED_EMPTY);
        lblStok.setAlignmentX(Component.RIGHT_ALIGNMENT);

        KaiButton btnPilih = new KaiButton(
            tersedia ? "Pilih Jadwal" : "Stok Habis",
            tersedia ? KaiButton.Style.PRIMARY : KaiButton.Style.DISABLED
        );
        btnPilih.setEnabled(tersedia);
        btnPilih.setAlignmentX(Component.RIGHT_ALIGNMENT);
        btnPilih.addActionListener(e -> {
            if (selectionListener != null) {
                selectionListener.onScheduleSelected(j, kodeAsal, kodeTujuan, tanggalStr, jumlah, detail);
            }
        });

        rightCol.add(lblHarga);
        rightCol.add(Box.createVerticalStrut(4));
        rightCol.add(lblStok);
        rightCol.add(Box.createVerticalStrut(8));
        rightCol.add(btnPilih);

        card.add(leftInfo, BorderLayout.CENTER);
        card.add(rightCol, BorderLayout.EAST);
        return card;
    }

    private void tampilkanPlaceholder(String pesan) {
        resultListPanel.removeAll();
        resultListPanel.add(KaiTheme.createEmptyStateCard(pesan));
        resultListPanel.revalidate();
        resultListPanel.repaint();
    }
}
