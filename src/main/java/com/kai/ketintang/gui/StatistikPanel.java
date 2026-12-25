package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.MLLKeretaJadwal;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.component.BarChartPanel;
import com.kai.ketintang.gui.component.BaseKaiPanel;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiTable;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.KpiCardPanel;
import com.kai.ketintang.gui.component.RoundedCardPanel;
import com.kai.ketintang.model.KeretaNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.service.StatistikService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StatistikPanel extends BaseKaiPanel {
    private final StatistikService statistikService;
    private final MLLKeretaJadwal mllKereta;
    private final MLLPemesanan mllPesan;

    private final KpiCardPanel kpiKeretaTerpadat;
    private final KpiCardPanel kpiTujuanPopuler;
    private final KpiCardPanel kpiTotalArmada;
    private final KpiCardPanel kpiTotalTransaksi;

    private final BarChartPanel chartJadwal;
    private final BarChartPanel chartTujuan;
    private final DefaultTableModel rankingModel;

    public StatistikPanel(StatistikService statistikService, MLLKeretaJadwal mllKereta, MLLPemesanan mllPesan) {
        super(16, 24, 28);
        this.statistikService = statistikService;
        this.mllKereta = mllKereta;
        this.mllPesan = mllPesan;

        // --- Header ---
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(KaiTheme.BG_LIGHT);
        JLabel subtitle = new JLabel("Laporan agregasi jadwal terpadat dan stasiun tujuan terpopuler");
        JPanel titleStack = createTitleBlock("Statistik Operasional", subtitle, 24);

        KaiButton btnRefresh = new KaiButton("Perbarui Statistik", KaiButton.Style.SECONDARY, 12, 9, 18);
        btnRefresh.addActionListener(e -> refreshData());

        headerRow.add(titleStack, BorderLayout.WEST);
        headerRow.add(btnRefresh, BorderLayout.EAST);

        // --- Body scrollable ---
        JPanel contentStack = new JPanel();
        contentStack.setLayout(new BoxLayout(contentStack, BoxLayout.Y_AXIS));
        contentStack.setBackground(KaiTheme.BG_LIGHT);

        // 1. KPI Cards (4 kolom)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setBackground(KaiTheme.BG_LIGHT);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        kpiKeretaTerpadat = new KpiCardPanel("Jadwal Terbanyak", "-", "0 jadwal aktif", KaiTheme.KAI_BLUE);
        kpiTujuanPopuler = new KpiCardPanel("Tujuan Terpopuler", "-", "0 tiket terjual", KaiTheme.KAI_ORANGE);
        kpiTotalArmada = new KpiCardPanel("Total Armada Kereta", "0 Armada", "Lokal Jatim & Antarkota", KaiTheme.TEAL);
        kpiTotalTransaksi = new KpiCardPanel("Total Transaksi Lunas", "0 Transaksi", "Status LUNAS", KaiTheme.SLATE);

        kpiGrid.add(kpiKeretaTerpadat);
        kpiGrid.add(kpiTujuanPopuler);
        kpiGrid.add(kpiTotalArmada);
        kpiGrid.add(kpiTotalTransaksi);

        // 2. Charts (2 kolom side-by-side)
        JPanel chartsGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        chartsGrid.setBackground(KaiTheme.BG_LIGHT);
        chartsGrid.setPreferredSize(new Dimension(0, 250));
        chartsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 265));

        chartJadwal = new BarChartPanel("Frekuensi Jadwal per Kereta", KaiTheme.KAI_BLUE);
        chartTujuan = new BarChartPanel("Tujuan Terpopuler Berdasarkan Tiket", KaiTheme.KAI_ORANGE);
        chartsGrid.add(chartJadwal);
        chartsGrid.add(chartTujuan);

        // 3. Tabel Peringkat Kereta
        RoundedCardPanel tableCard = new RoundedCardPanel(new BorderLayout(0, 10), new EmptyBorder(16, 18, 16, 18));
        tableCard.setPreferredSize(new Dimension(0, 220));
        JLabel tblTitle = new JLabel("Tabel Distribusi Jadwal per Kereta");
        tblTitle.setFont(KaiTheme.fontBold(14));
        tblTitle.setForeground(KaiTheme.KAI_BLUE);

        rankingModel = KaiTable.createReadOnlyModel(
                new String[] { "No", "Kode Kereta", "Nama Kereta", "Tipe Layanan", "Jumlah Jadwal" });
        KaiTable tblRank = new KaiTable(rankingModel, 32, 12);
        tblRank.centerColumns(0, 1, 4);

        tableCard.add(tblTitle, BorderLayout.NORTH);
        tableCard.add(tblRank.wrapInScrollPane(), BorderLayout.CENTER);

        contentStack.add(kpiGrid);
        contentStack.add(Box.createVerticalStrut(16));
        contentStack.add(chartsGrid);
        contentStack.add(Box.createVerticalStrut(16));
        contentStack.add(tableCard);

        add(headerRow, BorderLayout.NORTH);
        add(createCleanScrollPane(contentStack), BorderLayout.CENTER);

        refreshData();
    }

    @Override
    public void refreshData() {
        // KPI 1: Kereta jadwal terbanyak
        KeretaNode maxKereta = statistikService != null ? statistikService.keretaJadwalTerbanyak(mllKereta) : null;
        if (maxKereta != null && mllKereta != null) {
            int jmlMax = mllKereta.hitungJadwalPerKereta(maxKereta.kodeKereta);
            kpiKeretaTerpadat.setValueText(maxKereta.namaKereta);
            kpiKeretaTerpadat.setSubText(jmlMax + " jadwal keberangkatan aktif");
        } else {
            kpiKeretaTerpadat.setValueText("-");
            kpiKeretaTerpadat.setSubText("0 jadwal");
        }

        // KPI 2: Tujuan terpopuler
        String[][] rankingTujuan = (statistikService != null && mllPesan != null)
                ? statistikService.getRankingTujuan(mllPesan, null)
                : new String[0][0];
        String tujuan = (statistikService != null && mllPesan != null)
                ? statistikService.tujuanTerpopuler(mllPesan)
                : "-";
        int tiketTujuan = (rankingTujuan != null && rankingTujuan.length > 0)
                ? parseSafeInt(rankingTujuan[0][2])
                : 0;
        kpiTujuanPopuler.setValueText(tujuan);
        kpiTujuanPopuler.setSubText(tiketTujuan + " tiket terjual");

        // KPI 3 & 4
        kpiTotalArmada.setValueText(hitungTotalArmada(mllKereta) + " Armada");
        kpiTotalTransaksi.setValueText(hitungTotalTransaksiLunas(mllPesan) + " Transaksi");

        // Data Grafik & Tabel MLL-00 (selection sort tanpa break/return)
        String[] namaKeretaArr = new String[100];
        String[] kodeArr = new String[100];
        String[] tipeArr = new String[100];
        int[] jmlJadwalArr = new int[100];
        int nKereta = 0;

        if (mllKereta != null) {
            KeretaNode curr = mllKereta.firstKereta;
            while (curr != null && nKereta < namaKeretaArr.length) {
                kodeArr[nKereta] = curr.kodeKereta;
                namaKeretaArr[nKereta] = curr.namaKereta;
                tipeArr[nKereta] = curr.tipeKereta;
                jmlJadwalArr[nKereta] = mllKereta.hitungJadwalPerKereta(curr.kodeKereta);
                nKereta++;
                curr = curr.next;
            }
        }

        int i = 0;
        while (i < nKereta - 1) {
            int maxIdx = i;
            int j = i + 1;
            while (j < nKereta) {
                if (jmlJadwalArr[j] > jmlJadwalArr[maxIdx]) {
                    maxIdx = j;
                }
                j++;
            }
            if (maxIdx != i) {
                int tmpJ = jmlJadwalArr[i];
                jmlJadwalArr[i] = jmlJadwalArr[maxIdx];
                jmlJadwalArr[maxIdx] = tmpJ;

                String tmpN = namaKeretaArr[i];
                namaKeretaArr[i] = namaKeretaArr[maxIdx];
                namaKeretaArr[maxIdx] = tmpN;

                String tmpK = kodeArr[i];
                kodeArr[i] = kodeArr[maxIdx];
                kodeArr[maxIdx] = tmpK;

                String tmpT = tipeArr[i];
                tipeArr[i] = tipeArr[maxIdx];
                tipeArr[maxIdx] = tmpT;
            }
            i++;
        }

        rankingModel.setRowCount(0);
        int r = 0;
        while (r < nKereta) {
            rankingModel.addRow(
                    new Object[] { r + 1, kodeArr[r], namaKeretaArr[r], tipeArr[r], jmlJadwalArr[r] + " jadwal" });
            r++;
        }
        chartJadwal.setData(namaKeretaArr, jmlJadwalArr, nKereta);

        // Data Grafik MLL-02
        int nTujuan = rankingTujuan == null ? 0 : Math.min(rankingTujuan.length, 6);
        String[] stasiunArr = new String[nTujuan];
        int[] tiketArr = new int[nTujuan];
        int t = 0;
        while (t < nTujuan) {
            stasiunArr[t] = rankingTujuan[t][0];
            tiketArr[t] = parseSafeInt(rankingTujuan[t][2]);
            t++;
        }
        chartTujuan.setData(stasiunArr, tiketArr, nTujuan);
    }

    private int hitungTotalArmada(MLLKeretaJadwal mll) {
        int total = 0;
        if (mll != null) {
            KeretaNode curr = mll.firstKereta;
            while (curr != null) {
                total++;
                curr = curr.next;
            }
        }
        return total;
    }

    private int hitungTotalTransaksiLunas(MLLPemesanan mll) {
        int total = 0;
        if (mll != null) {
            PesananNode curr = mll.firstPesanan;
            while (curr != null) {
                if ("LUNAS".equalsIgnoreCase(curr.statusBayar)) {
                    total++;
                }
                curr = curr.next;
            }
        }
        return total;
    }

    private int parseSafeInt(String text) {
        int value = 0;
        if (text != null) {
            try {
                value = Integer.parseInt(text.trim());
            } catch (NumberFormatException ignored) {
                value = 0;
            }
        }
        return value;
    }
}
