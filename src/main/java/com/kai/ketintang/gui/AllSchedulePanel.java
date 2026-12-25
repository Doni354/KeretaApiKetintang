package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.BSTJadwal;
import com.kai.ketintang.gui.component.BaseKaiPanel;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiTable;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.KpiCardPanel;
import com.kai.ketintang.gui.component.RoundedCardPanel;
import com.kai.ketintang.model.BSTNode;
import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.service.ScheduleService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AllSchedulePanel extends BaseKaiPanel {
    private final ScheduleService scheduleService;
    private final BSTJadwal bstJadwal;
    private final DefaultTableModel tableModel;
    private final JTextField txtCari;
    private final JComboBox<String> cbFilterTipe;
    private final JLabel lblInfoRingkas;
    private final KpiCardPanel kpiTotalJadwal;
    private final KpiCardPanel kpiJadwalAwal;
    private final KpiCardPanel kpiJadwalMalam;

    public AllSchedulePanel(ScheduleService scheduleService, BSTJadwal bstJadwal) {
        super(16, 24, 28);
        this.scheduleService = scheduleService;
        this.bstJadwal = bstJadwal;

        // --- Header + Ringkasan BST ---
        JPanel topWrapper = new JPanel(new BorderLayout(0, 14));
        topWrapper.setBackground(KaiTheme.BG_LIGHT);

        lblInfoRingkas = new JLabel("Daftar seluruh jadwal kereta yang terurut dari pagi hingga malam");
        JPanel headerPanel = createTitleBlock("Semua Jadwal Kereta", lblInfoRingkas, 24);

        // KPI Cards (getMin, getMax, countNodes dari BST)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiGrid.setBackground(KaiTheme.BG_LIGHT);
        kpiTotalJadwal = new KpiCardPanel("Total Jadwal Aktif", "0 Jadwal", 16, KaiTheme.KAI_BLUE);
        kpiJadwalAwal = new KpiCardPanel("Keberangkatan Terawal", "-", 16, KaiTheme.TEAL);
        kpiJadwalMalam = new KpiCardPanel("Keberangkatan Termalam", "-", 16, KaiTheme.KAI_ORANGE);
        kpiGrid.add(kpiTotalJadwal);
        kpiGrid.add(kpiJadwalAwal);
        kpiGrid.add(kpiJadwalMalam);

        // Bar Pencarian / Filter lokal
        RoundedCardPanel filterCard = new RoundedCardPanel(new BorderLayout(12, 0), new EmptyBorder(12, 16, 12, 16));
        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterLeft.setOpaque(false);

        txtCari = new JTextField(20);
        txtCari.setPreferredSize(new Dimension(210, 32));
        txtCari.addActionListener(e -> refreshData());

        cbFilterTipe = new JComboBox<>(new String[]{"Semua", "Lokal Jatim", "Antarkota"});
        cbFilterTipe.setPreferredSize(new Dimension(130, 32));
        cbFilterTipe.addActionListener(e -> refreshData());

        filterLeft.add(KaiTheme.createFieldLabel("Cari Kereta / Rute:"));
        filterLeft.add(txtCari);
        filterLeft.add(KaiTheme.createFieldLabel("Tipe:"));
        filterLeft.add(cbFilterTipe);

        KaiButton btnRefresh = new KaiButton("Cari / Refresh", KaiButton.Style.PRIMARY, 12, 8, 18);
        btnRefresh.addActionListener(e -> refreshData());

        filterCard.add(filterLeft, BorderLayout.CENTER);
        filterCard.add(btnRefresh, BorderLayout.EAST);

        JPanel upperStack = new JPanel();
        upperStack.setLayout(new BoxLayout(upperStack, BoxLayout.Y_AXIS));
        upperStack.setBackground(KaiTheme.BG_LIGHT);
        upperStack.add(kpiGrid);
        upperStack.add(Box.createVerticalStrut(12));
        upperStack.add(filterCard);

        topWrapper.add(headerPanel, BorderLayout.NORTH);
        topWrapper.add(upperStack, BorderLayout.CENTER);

        // --- Tabel Jadwal ---
        String[] kolom = {"ID Jadwal", "Nama Kereta", "Tipe Layanan", "Rute", "Jam Berangkat", "Harga Tiket", "Stok", "Status"};
        tableModel = KaiTable.createReadOnlyModel(kolom);
        KaiTable table = new KaiTable(tableModel, 36, 13);

        table.applyUniformRenderer(new KaiTable.AlternatingRowRenderer(10) {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (column == 4 || column == 6 || column == 7) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else if (column == 5) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                if (!isSelected && column == 7 && value != null) {
                    c.setForeground("Tersedia".equalsIgnoreCase(value.toString()) ? KaiTheme.GREEN_OK : KaiTheme.RED_EMPTY);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (!isSelected && column == 1) {
                    setFont(getFont().deriveFont(Font.BOLD));
                    c.setForeground(KaiTheme.KAI_BLUE);
                }
                return c;
            }
        });

        add(topWrapper, BorderLayout.NORTH);
        add(table.wrapInScrollPane(), BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void refreshData() {
        tableModel.setRowCount(0);
        String keyword = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase();
        String filterTipe = cbFilterTipe.getSelectedItem() == null ? "Semua" : cbFilterTipe.getSelectedItem().toString();

        JadwalNode[] daftar = scheduleService != null ? scheduleService.getSemuaJadwal(bstJadwal) : null;
        int tampil = 0;

        if (daftar != null) {
            int i = 0;
            while (i < daftar.length) {
                JadwalNode j = daftar[i];
                if (j != null) {
                    String namaKereta = (j.parentKereta != null && j.parentKereta.namaKereta != null) ? j.parentKereta.namaKereta : "-";
                    String tipeKereta = (j.parentKereta != null && j.parentKereta.tipeKereta != null) ? j.parentKereta.tipeKereta : "-";
                    String rute = formatRute(j.ruteStasiun);

                    boolean cocokTipe = "Semua".equalsIgnoreCase(filterTipe) || KaiTheme.cocokFilterTipe(tipeKereta, filterTipe);
                    boolean cocokKeyword = keyword.isEmpty()
                            || namaKereta.toLowerCase().contains(keyword)
                            || rute.toLowerCase().contains(keyword)
                            || (j.idJadwal != null && j.idJadwal.toLowerCase().contains(keyword));

                    if (cocokTipe && cocokKeyword) {
                        String status = j.stokTiket > 0 ? "Tersedia" : "Habis";
                        tableModel.addRow(new Object[]{
                            j.idJadwal,
                            namaKereta,
                            tipeKereta,
                            rute,
                            KaiTheme.formatJam(j.jamBerangkatMenit),
                            KaiTheme.formatRupiah(j.hargaTiket),
                            j.stokTiket + " kursi",
                            status
                        });
                        tampil++;
                    }
                }
                i++;
            }
        }

        int totalNode = bstJadwal != null ? bstJadwal.countNodes() : 0;
        kpiTotalJadwal.setValueText(totalNode + " Jadwal");

        BSTNode minNode = bstJadwal != null ? bstJadwal.getMin() : null;
        if (minNode != null && minNode.dataJadwal != null) {
            String namaMin = minNode.dataJadwal.parentKereta != null ? minNode.dataJadwal.parentKereta.namaKereta : "";
            kpiJadwalAwal.setValueText(namaMin.isEmpty()
                    ? KaiTheme.formatJam(minNode.keyJamMenit)
                    : KaiTheme.formatJam(minNode.keyJamMenit) + " - " + namaMin);
        } else {
            kpiJadwalAwal.setValueText("-");
        }

        BSTNode maxNode = bstJadwal != null ? bstJadwal.getMax() : null;
        if (maxNode != null && maxNode.dataJadwal != null) {
            String namaMax = maxNode.dataJadwal.parentKereta != null ? maxNode.dataJadwal.parentKereta.namaKereta : "";
            kpiJadwalMalam.setValueText(namaMax.isEmpty()
                    ? KaiTheme.formatJam(maxNode.keyJamMenit)
                    : KaiTheme.formatJam(maxNode.keyJamMenit) + " - " + namaMax);
        } else {
            kpiJadwalMalam.setValueText("-");
        }

        lblInfoRingkas.setText("Menampilkan " + tampil + " dari " + totalNode + " jadwal aktif");
    }

    private String formatRute(String[] ruteStasiun) {
        if (ruteStasiun == null || ruteStasiun.length == 0) {
            return "-";
        }
        if (ruteStasiun.length == 1) {
            return ruteStasiun[0];
        }
        return ruteStasiun[0] + " \u2192 " + ruteStasiun[ruteStasiun.length - 1];
    }
}
