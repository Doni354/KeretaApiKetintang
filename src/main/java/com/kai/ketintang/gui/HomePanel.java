package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.BSTJadwal;
import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.component.AccentCardPanel;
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
import java.time.LocalDate;

/**
 * Halaman Beranda (hasil pemecahan SRP dari MainDashboardFrame).
 * Menampilkan ringkasan KPI, 2 kartu layanan utama (Lokal Jatim & Antarkota),
 * serta pintasan cepat ke menu lain.
 */
public class HomePanel extends BaseKaiPanel {

    public interface HomeActionListener {
        void onSelectServiceType(String tipeLayanan);
        void onNavigateMenu(String cardKey);
    }

    private final GraphStasiun graph;
    private final BSTJadwal bstJadwal;
    private final MLLPemesanan mllPesan;
    private final BookingService bookingService;
    private final UserNode currentUser;

    private final KpiCardPanel kpiStasiun;
    private final KpiCardPanel kpiJadwal;
    private final KpiCardPanel kpiKeranjang;
    private final KpiCardPanel kpiTiketAktif;
    private String tanggalSimulasi;

    public HomePanel(GraphStasiun graph, BSTJadwal bstJadwal, MLLPemesanan mllPesan,
                     BookingService bookingService, UserNode currentUser,
                     HomeActionListener actionListener) {
        super(18, 18, 28);
        this.graph = graph;
        this.bstJadwal = bstJadwal;
        this.mllPesan = mllPesan;
        this.bookingService = bookingService;
        this.currentUser = currentUser;
        this.tanggalSimulasi = LocalDate.now().toString();

        // Header sapaan
        String namaUser = (currentUser != null && currentUser.namaLengkap != null) ? currentUser.namaLengkap : "Penumpang";
        JLabel lblSubGreet = new JLabel("Pilih layanan perjalanan kereta api di bawah ini untuk langsung mencari jadwal dan memesan tiket.");
        JPanel greetRow = new JPanel(new BorderLayout());
        greetRow.setBackground(KaiTheme.BG_LIGHT);
        greetRow.add(createTitleBlock("Selamat Datang, " + namaUser, lblSubGreet, 24), BorderLayout.WEST);

        // Body scrollable
        JPanel bodyStack = new JPanel();
        bodyStack.setLayout(new BoxLayout(bodyStack, BoxLayout.Y_AXIS));
        bodyStack.setBackground(KaiTheme.BG_LIGHT);

        // 1. Ringkasan Cepat (4 KPI cards)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setBackground(KaiTheme.BG_LIGHT);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        kpiGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        kpiStasiun = new KpiCardPanel("Jaringan Stasiun", "0 Stasiun", KaiTheme.KAI_BLUE);
        kpiJadwal = new KpiCardPanel("Jadwal Aktif", "0 Jadwal", KaiTheme.TEAL);
        kpiKeranjang = new KpiCardPanel("Keranjang Belum Bayar", "0 Pesanan", KaiTheme.KAI_ORANGE);
        kpiTiketAktif = new KpiCardPanel("Tiket Aktif Anda", "0 Tiket", KaiTheme.GREEN_OK);

        kpiGrid.add(kpiStasiun);
        kpiGrid.add(kpiJadwal);
        kpiGrid.add(kpiKeranjang);
        kpiGrid.add(kpiTiketAktif);

        // 2. Judul Pilihan Layanan
        JLabel lblPilihLayanan = new JLabel("Pilih Layanan Kereta");
        lblPilihLayanan.setFont(KaiTheme.FONT_CARD_TITLE);
        lblPilihLayanan.setForeground(KaiTheme.TEXT_DARK);
        lblPilihLayanan.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 3. Dua Kartu Layanan Besar: Lokal Jatim & Antarkota
        JPanel layananGrid = new JPanel(new GridLayout(1, 2, 18, 0));
        layananGrid.setBackground(KaiTheme.BG_LIGHT);
        layananGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        layananGrid.setPreferredSize(new Dimension(0, 225));
        layananGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        layananGrid.add(createServiceCard(
            "LAYANAN DAOP 8 SURABAYA & DAOP 7 MADIUN",
            "Kereta Lokal Jawa Timur",
            "Commuter Line Dhoho, Commuter Line Penataran, dan Commuter Line Tumapel. Melayani rute lingkar Jawa Timur meliputi Surabaya, Mojokerto, Kediri, Blitar, Malang, dan Sidoarjo.",
            "Pesan Kereta Lokal \u2192",
            KaiTheme.TEAL,
            KaiButton.Style.TEAL,
            () -> {
                if (actionListener != null) {
                    actionListener.onSelectServiceType("Lokal Jatim");
                }
            }
        ));

        layananGrid.add(createServiceCard(
            "LAYANAN LINTAS JAWA",
            "Kereta Antarkota",
            "KA Sancaka, KA Argo Wilis, KA Gajayana, dan KA Probowangi. Menghubungkan Surabaya & Malang menuju Madiun, Solo, Yogyakarta, Bandung, Jakarta, dan Jember.",
            "Pesan Kereta Antarkota \u2192",
            KaiTheme.KAI_ORANGE,
            KaiButton.Style.PRIMARY,
            () -> {
                if (actionListener != null) {
                    actionListener.onSelectServiceType("Antarkota");
                }
            }
        ));

        // 4. Pintasan Cepat
        RoundedCardPanel shortcutCard = new RoundedCardPanel(new BorderLayout(12, 0), new EmptyBorder(14, 18, 14, 18));
        shortcutCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        shortcutCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblShortcut = new JLabel("Akses Cepat Menu Lainnya:");
        lblShortcut.setFont(KaiTheme.FONT_BODY_BOLD);
        lblShortcut.setForeground(KaiTheme.TEXT_BODY);

        JPanel shortcutBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        shortcutBtns.setOpaque(false);
        shortcutBtns.add(createShortcutButton("Lihat Semua Jadwal", MainDashboardFrame.CARD_JADWAL, actionListener));
        shortcutBtns.add(createShortcutButton("Buka Keranjang", MainDashboardFrame.CARD_KERANJANG, actionListener));
        shortcutBtns.add(createShortcutButton("Tiket Saya", MainDashboardFrame.CARD_TIKET, actionListener));
        shortcutBtns.add(createShortcutButton("Lihat Statistik", MainDashboardFrame.CARD_STATISTIK, actionListener));

        shortcutCard.add(lblShortcut, BorderLayout.WEST);
        shortcutCard.add(shortcutBtns, BorderLayout.EAST);

        bodyStack.add(kpiGrid);
        bodyStack.add(Box.createVerticalStrut(20));
        bodyStack.add(lblPilihLayanan);
        bodyStack.add(Box.createVerticalStrut(10));
        bodyStack.add(layananGrid);
        bodyStack.add(Box.createVerticalStrut(18));
        bodyStack.add(shortcutCard);

        add(greetRow, BorderLayout.NORTH);
        add(createCleanScrollPane(bodyStack), BorderLayout.CENTER);

        refreshData();
    }

    public void setTanggalSimulasi(String tanggalSimulasi) {
        if (tanggalSimulasi != null && !tanggalSimulasi.trim().isEmpty()) {
            this.tanggalSimulasi = tanggalSimulasi.trim();
        }
        refreshData();
    }

    @Override
    public void refreshData() {
        int jmlStasiun = graph != null ? graph.hitungJumlahStasiun() : 0;
        int jmlJadwal = bstJadwal != null ? bstJadwal.countNodes() : 0;
        int pendingCount = hitungPesananBelumBayar();
        int jmlTiketAktif = (bookingService != null && mllPesan != null && currentUser != null)
                ? bookingService.getTiketAktif(mllPesan, currentUser, tanggalSimulasi, "Semua").length
                : 0;

        kpiStasiun.setValueText(jmlStasiun + " Stasiun");
        kpiJadwal.setValueText(jmlJadwal + " Jadwal");
        kpiKeranjang.setValueText(pendingCount + " Pesanan");
        kpiTiketAktif.setValueText(jmlTiketAktif + " Tiket");
    }

    private int hitungPesananBelumBayar() {
        int count = 0;
        if (mllPesan != null && currentUser != null) {
            PesananNode curr = mllPesan.firstPesanan;
            while (curr != null) {
                boolean milikUser = curr.user != null && curr.user.idUser != null
                        && curr.user.idUser.equals(currentUser.idUser);
                if (milikUser && "BELUM_BAYAR".equalsIgnoreCase(curr.statusBayar)) {
                    count++;
                }
                curr = curr.next;
            }
        }
        return count;
    }

    private JButton createShortcutButton(String text, String targetKey, HomeActionListener listener) {
        KaiButton btn = new KaiButton(text, KaiButton.Style.SUBTLE, 12, 6, 12);
        btn.addActionListener(e -> {
            if (listener != null) {
                listener.onNavigateMenu(targetKey);
            }
        });
        return btn;
    }

    private JPanel createServiceCard(String badgeText, String titleText, String descText,
                                     String ctaText, Color accentColor, KaiButton.Style btnStyle,
                                     Runnable onClick) {
        AccentCardPanel card = new AccentCardPanel(new BorderLayout(0, 12), new EmptyBorder(20, 24, 20, 22), accentColor);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel lblBadge = new JLabel(badgeText);
        lblBadge.setFont(KaiTheme.fontBold(10));
        lblBadge.setForeground(accentColor);
        lblBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel(titleText);
        lblTitle.setFont(KaiTheme.fontBold(21));
        lblTitle.setForeground(KaiTheme.KAI_BLUE);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea txtDesc = new JTextArea(descText);
        txtDesc.setEditable(false);
        txtDesc.setFocusable(false);
        txtDesc.setOpaque(false);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setFont(KaiTheme.FONT_BODY);
        txtDesc.setForeground(KaiTheme.TEXT_BODY);
        txtDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(lblBadge);
        top.add(Box.createVerticalStrut(4));
        top.add(lblTitle);
        top.add(Box.createVerticalStrut(10));
        top.add(txtDesc);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.setOpaque(false);
        KaiButton btnCta = new KaiButton(ctaText, btnStyle, 13, 10, 20);
        btnCta.addActionListener(e -> onClick.run());
        bottom.add(btnCta);

        card.add(top, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }
}

