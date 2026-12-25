package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.component.BaseKaiPanel;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiTable;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.KpiCardPanel;
import com.kai.ketintang.gui.component.RoundedCardPanel;
import com.kai.ketintang.model.PenumpangNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.UserNode;
import com.kai.ketintang.service.BookingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HistoryPanel extends BaseKaiPanel {
    private final MLLPemesanan mllPesan;
    private final BookingService bookingService;
    private final UserNode currentUser;
    private final DefaultTableModel tableModel;
    private final KaiTable table;
    private final JComboBox<String> cbFilterTipe;
    private final JTextField txtCari;
    private final KpiCardPanel kpiTotalTransaksi;
    private final KpiCardPanel kpiTotalTiket;
    private final KpiCardPanel kpiTotalPengeluaran;
    private final List<PesananNode> barisData;

    public HistoryPanel(MLLPemesanan mllPesan, BookingService bookingService, UserNode currentUser) {
        super(16, 24, 28);
        this.mllPesan = mllPesan;
        this.bookingService = bookingService;
        this.currentUser = currentUser;
        this.barisData = new ArrayList<>();

        // --- Header + Ringkasan ---
        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setBackground(KaiTheme.BG_LIGHT);

        JLabel subtitle = new JLabel("Seluruh transaksi berstatus LUNAS milik akun Anda");
        JPanel titlePanel = createTitleBlock("Riwayat Pembelian Tiket", subtitle, 24);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiGrid.setBackground(KaiTheme.BG_LIGHT);
        kpiTotalTransaksi = new KpiCardPanel("Total Transaksi Lunas", "0 Transaksi", KaiTheme.KAI_BLUE);
        kpiTotalTiket = new KpiCardPanel("Total Tiket Dibeli", "0 Tiket", KaiTheme.TEAL);
        kpiTotalPengeluaran = new KpiCardPanel("Total Pengeluaran", "Rp 0", KaiTheme.KAI_ORANGE);
        kpiGrid.add(kpiTotalTransaksi);
        kpiGrid.add(kpiTotalTiket);
        kpiGrid.add(kpiTotalPengeluaran);

        RoundedCardPanel filterBar = new RoundedCardPanel(new BorderLayout(12, 0), new EmptyBorder(12, 16, 12, 16));
        JPanel inputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputs.setOpaque(false);

        cbFilterTipe = new JComboBox<>(new String[]{"Semua", "Lokal Jatim", "Antarkota"});
        cbFilterTipe.setPreferredSize(new Dimension(135, 32));
        cbFilterTipe.addActionListener(e -> refreshData());

        txtCari = new JTextField(18);
        txtCari.setPreferredSize(new Dimension(190, 32));
        txtCari.addActionListener(e -> refreshData());

        inputs.add(KaiTheme.createFieldLabel("Tipe Layanan:"));
        inputs.add(cbFilterTipe);
        inputs.add(KaiTheme.createFieldLabel("Cari Kode / Kereta:"));
        inputs.add(txtCari);

        KaiButton btnFilter = new KaiButton("Filter / Refresh", KaiButton.Style.SECONDARY);
        btnFilter.addActionListener(e -> refreshData());
        filterBar.add(inputs, BorderLayout.CENTER);
        filterBar.add(btnFilter, BorderLayout.EAST);

        topStack.add(titlePanel);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(kpiGrid);
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(filterBar);

        // --- Tabel Riwayat ---
        String[] kolom = {"Kode Booking", "Kereta", "Tipe", "Rute", "Tanggal", "Jam", "Tiket", "Total Harga", "Status"};
        tableModel = KaiTable.createReadOnlyModel(kolom);
        table = new KaiTable(tableModel, 36, 13);

        table.applyUniformRenderer(new KaiTable.AlternatingRowRenderer(8) {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (column == 4 || column == 5 || column == 6 || column == 8) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else if (column == 7) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                if (!isSelected && column == 8) {
                    c.setForeground(KaiTheme.GREEN_OK);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (!isSelected && column == 0) {
                    c.setForeground(KaiTheme.KAI_BLUE);
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });

        // Footer tombol lihat detail transaksi terpilih
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setBackground(KaiTheme.BG_LIGHT);
        KaiButton btnDetail = new KaiButton("Lihat Detail Transaksi", KaiButton.Style.PRIMARY);
        btnDetail.addActionListener(e -> tampilkanDetailTerpilih());
        footer.add(btnDetail);

        add(topStack, BorderLayout.NORTH);
        add(table.wrapInScrollPane(), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        refreshData();
    }

    @Override
    public void refreshData() {
        tableModel.setRowCount(0);
        barisData.clear();

        String filterTipe = cbFilterTipe.getSelectedItem() == null ? "Semua" : cbFilterTipe.getSelectedItem().toString();
        String keyword = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase();

        int totalTx = 0;
        int totalTiket = 0;
        int totalUang = 0;

        PesananNode[] riwayat = (bookingService != null && mllPesan != null && currentUser != null)
                ? bookingService.getRiwayatTiket(mllPesan, currentUser)
                : null;
        if (riwayat != null) {
            int i = 0;
            while (i < riwayat.length) {
                PesananNode p = riwayat[i];
                if (p != null) {
                    String namaKereta = (p.jadwal != null && p.jadwal.parentKereta != null) ? p.jadwal.parentKereta.namaKereta : "-";
                    String tipeKereta = (p.jadwal != null && p.jadwal.parentKereta != null) ? p.jadwal.parentKereta.tipeKereta : "-";
                    String jam = p.jadwal != null ? KaiTheme.formatJam(p.jadwal.jamBerangkatMenit) : "-";
                    String kode = p.kodeBooking == null ? "" : p.kodeBooking;

                    boolean cocokTipe = "Semua".equalsIgnoreCase(filterTipe) || KaiTheme.cocokFilterTipe(tipeKereta, filterTipe);
                    boolean cocokKeyword = keyword.isEmpty()
                            || kode.toLowerCase().contains(keyword)
                            || namaKereta.toLowerCase().contains(keyword);

                    if (cocokTipe && cocokKeyword) {
                        tableModel.addRow(new Object[]{
                            p.kodeBooking,
                            namaKereta,
                            tipeKereta,
                            p.stasiunNaik + " \u2192 " + p.stasiunTurun,
                            p.tanggalBerangkat,
                            jam,
                            p.jumlahTiket,
                            KaiTheme.formatRupiah(p.totalHarga),
                            p.statusBayar
                        });
                        barisData.add(p);
                        totalTx++;
                        totalTiket = totalTiket + p.jumlahTiket;
                        totalUang = totalUang + p.totalHarga;
                    }
                }
                i++;
            }
        }

        kpiTotalTransaksi.setValueText(totalTx + " Transaksi");
        kpiTotalTiket.setValueText(totalTiket + " Tiket");
        kpiTotalPengeluaran.setValueText(KaiTheme.formatRupiah(totalUang));
    }

    private void tampilkanDetailTerpilih() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= barisData.size()) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris transaksi pada tabel terlebih dahulu.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        PesananNode p = barisData.get(selectedRow);
        String namaKereta = (p.jadwal != null && p.jadwal.parentKereta != null) ? p.jadwal.parentKereta.namaKereta : "-";
        StringBuilder sb = new StringBuilder();
        sb.append("Kode Booking : ").append(p.kodeBooking).append("\n");
        sb.append("Kereta       : ").append(namaKereta).append("\n");
        sb.append("Rute         : ").append(p.stasiunNaik).append(" -> ").append(p.stasiunTurun).append("\n");
        sb.append("Tanggal      : ").append(p.tanggalBerangkat).append("\n");
        sb.append("Jumlah Tiket : ").append(p.jumlahTiket).append("\n");
        sb.append("Total Harga  : ").append(KaiTheme.formatRupiah(p.totalHarga)).append("\n");
        sb.append("Uang Dibayar : ").append(KaiTheme.formatRupiah(p.uangDibayar)).append("\n");
        sb.append("Kembalian    : ").append(KaiTheme.formatRupiah(p.kembalian)).append("\n");
        sb.append("Status       : ").append(p.statusBayar).append("\n\n");
        sb.append("Penumpang:\n");

        PenumpangNode pn = p.firstPenumpang;
        int no = 1;
        while (pn != null) {
            sb.append(no).append(". ").append(pn.namaPenumpang)
              .append(" - NIK: ").append(pn.nik).append(", HP: ").append(pn.noTelp).append("\n");
            pn = pn.next;
            no++;
        }
        if (no == 1) {
            sb.append("- Tidak ada data penumpang");
        }

        JOptionPane.showMessageDialog(this, sb.toString(), "Detail Transaksi " + p.kodeBooking, JOptionPane.INFORMATION_MESSAGE);
    }
}
