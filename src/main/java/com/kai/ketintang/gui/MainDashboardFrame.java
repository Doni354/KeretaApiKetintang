package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.BSTJadwal;
import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLKeretaJadwal;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.component.BaseKaiPanel;
import com.kai.ketintang.gui.component.HeroBannerPanel;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.SidebarPanel;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.UserNode;
import com.kai.ketintang.service.AuthService;
import com.kai.ketintang.service.BookingService;
import com.kai.ketintang.service.ScheduleService;
import com.kai.ketintang.service.StatistikService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Frame utama dashboard KAI Jawa Timur.
 * Mengorkestrasi navigasi antar-panel secara polimorfik melalui BaseKaiPanel,
 * SidebarPanel, dan HeroBannerPanel.
 */
public class MainDashboardFrame extends JFrame {
    public static final String CARD_BERANDA = "beranda";
    public static final String CARD_CARI = "cari";
    public static final String CARD_PENUMPANG = "penumpang";
    public static final String CARD_REVIEW = "review";
    public static final String CARD_JADWAL = "jadwal";
    public static final String CARD_KERANJANG = "keranjang";
    public static final String CARD_TIKET = "tiket";
    public static final String CARD_RIWAYAT = "riwayat";
    public static final String CARD_STATISTIK = "statistik";

    private final GraphStasiun graph;
    private final MLLKeretaJadwal mllKereta;
    private final BSTJadwal bstJadwal;
    private final MLLPemesanan mllPesan;
    private final AuthService authService;
    private final ScheduleService scheduleService;
    private final BookingService bookingService;
    private final StatistikService statistikService;
    private final UserNode currentUser;

    private String tanggalSimulasi;

    private final CardLayout cardLayout;
    private final JPanel cardArea;
    private final SidebarPanel sidebarPanel;
    private final HeroBannerPanel heroBanner;
    private final Map<String, BaseKaiPanel> panelMap;
    private final String[] menuKeys;
    private final String[] menuTitles;
    private final String[] menuSubtitles;

    private final HomePanel homePanel;
    private final SearchSchedulePanel searchSchedulePanel;
    private final PassengerFormPanel passengerFormPanel;
    private final ReviewPaymentPanel reviewPaymentPanel;
    private final MyTicketsPanel myTicketsPanel;

    public MainDashboardFrame(GraphStasiun graph, MLLKeretaJadwal mllKereta,
                              BSTJadwal bstJadwal, MLLPemesanan mllPesan,
                              AuthService authService, ScheduleService scheduleService,
                              BookingService bookingService, StatistikService statistikService,
                              UserNode currentUser) {
        super("KAI Jawa Timur - Sistem Pemesanan Tiket Kereta Api Ketintang");
        this.graph = graph;
        this.mllKereta = mllKereta;
        this.bstJadwal = bstJadwal;
        this.mllPesan = mllPesan;
        this.authService = authService;
        this.scheduleService = scheduleService;
        this.bookingService = bookingService;
        this.statistikService = statistikService;
        this.currentUser = currentUser;
        this.tanggalSimulasi = LocalDate.now().toString();
        this.panelMap = new LinkedHashMap<>();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setSize(1320, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        this.menuKeys = new String[]{
            CARD_BERANDA, CARD_CARI, CARD_JADWAL, CARD_KERANJANG, CARD_TIKET, CARD_RIWAYAT, CARD_STATISTIK
        };
        this.menuTitles = new String[]{
            "Beranda", "Cari & Pesan", "Semua Jadwal", "Keranjang", "Tiket Saya", "Riwayat", "Statistik"
        };
        this.menuSubtitles = new String[]{
            "Pilih layanan Kereta Lokal Jawa Timur atau Antarkota untuk memulai pemesanan tiket.",
            "Cari rute tercepat dengan Graph & BST In-Order, isi data penumpang, dan bayar langsung.",
            "Daftar seluruh jadwal kereta lokal Jatim dan antarkota, terurut menurut jam keberangkatan.",
            "Kelola pesanan yang menunggu pembayaran dan kursi yang sedang ditahan.",
            "Akses E-Ticket LUNAS untuk perjalanan aktif sesuai tanggal simulasi.",
            "Lihat kembali seluruh transaksi dan perjalanan yang telah Anda lakukan.",
            "Ringkasan kepadatan jadwal kereta dan stasiun tujuan terpopuler."
        };

        // --- Instansiasi seluruh panel modul (semuanya turunan BaseKaiPanel) ---
        this.homePanel = new HomePanel(
            graph, bstJadwal, mllPesan, bookingService, currentUser,
            new HomePanel.HomeActionListener() {
                @Override
                public void onSelectServiceType(String tipeLayanan) {
                    bukaPencarianLayanan(tipeLayanan);
                }

                @Override
                public void onNavigateMenu(String cardKey) {
                    tampilkanHalaman(cardKey);
                }
            }
        );

        AllSchedulePanel allSchedulePanel = new AllSchedulePanel(scheduleService, bstJadwal);
        CartPanel cartPanel = new CartPanel(mllPesan, bookingService, currentUser);
        this.myTicketsPanel = new MyTicketsPanel(mllPesan, bookingService, currentUser);
        HistoryPanel historyPanel = new HistoryPanel(mllPesan, bookingService, currentUser);
        StatistikPanel statistikPanel = new StatistikPanel(statistikService, mllKereta, mllPesan);

        this.reviewPaymentPanel = new ReviewPaymentPanel(
            graph, mllPesan, bookingService, scheduleService,
            new ReviewPaymentPanel.ReviewActionListener() {
                @Override
                public void onPaymentSuccess(PesananNode pesanan) {
                    sinkronkanSemuaData();
                    tampilkanHalaman(CARD_TIKET);
                }

                @Override
                public void onSaveToCart(PesananNode pesanan) {
                    sinkronkanSemuaData();
                    tampilkanHalaman(CARD_KERANJANG);
                }

                @Override
                public void onBookingCancelled() {
                    sinkronkanSemuaData();
                    tampilkanHalaman(CARD_CARI);
                }
            }
        );

        this.passengerFormPanel = new PassengerFormPanel(
            graph, mllPesan, bookingService, scheduleService, currentUser,
            new PassengerFormPanel.NavigationListener() {
                @Override
                public void onBackToSearch() {
                    tampilkanHalaman(CARD_CARI);
                }

                @Override
                public void onBookingCreated(PesananNode pesanan, int[] detailPerjalanan) {
                    sinkronkanSemuaData();
                    reviewPaymentPanel.loadPesanan(pesanan, detailPerjalanan);
                    tampilkanAlurPemesanan(CARD_REVIEW, "Review & Pembayaran",
                            "Selesaikan pembayaran tiket, simpan ke Keranjang, atau batalkan pesanan.");
                }
            }
        );

        this.searchSchedulePanel = new SearchSchedulePanel(
            graph, mllKereta, bstJadwal, scheduleService,
            (jadwal, asal, tujuan, tanggal, jumlah, detail) -> {
                passengerFormPanel.loadSelection(jadwal, asal, tujuan, tanggal, jumlah, detail);
                tampilkanAlurPemesanan(CARD_PENUMPANG, "Data Penumpang",
                        "Lengkapi identitas seluruh penumpang sebelum penahanan stok dan review pemesanan.");
            }
        );

        cartPanel.setOnDataChanged(this::sinkronkanSemuaData);

        // Registrasi panel secara polimorfik ke CardLayout + Map<String, BaseKaiPanel>
        this.cardLayout = new CardLayout();
        this.cardArea = new JPanel(cardLayout);
        this.cardArea.setBackground(KaiTheme.BG_LIGHT);

        registerPanel(CARD_BERANDA, homePanel);
        registerPanel(CARD_CARI, searchSchedulePanel);
        registerPanel(CARD_PENUMPANG, passengerFormPanel);
        registerPanel(CARD_REVIEW, reviewPaymentPanel);
        registerPanel(CARD_JADWAL, allSchedulePanel);
        registerPanel(CARD_KERANJANG, cartPanel);
        registerPanel(CARD_TIKET, myTicketsPanel);
        registerPanel(CARD_RIWAYAT, historyPanel);
        registerPanel(CARD_STATISTIK, statistikPanel);

        this.heroBanner = new HeroBannerPanel();

        JPanel rightContent = new JPanel(new BorderLayout(0, 12));
        rightContent.setBackground(KaiTheme.BG_LIGHT);
        rightContent.setBorder(new EmptyBorder(16, 22, 16, 22));
        rightContent.add(heroBanner, BorderLayout.NORTH);
        rightContent.add(cardArea, BorderLayout.CENTER);

        this.sidebarPanel = new SidebarPanel(
            currentUser, tanggalSimulasi,
            menuTitles, menuKeys,
            this::tampilkanHalaman,
            this::tampilkanDialogGantiTanggal,
            this::prosesLogout
        );

        add(sidebarPanel, BorderLayout.WEST);
        add(rightContent, BorderLayout.CENTER);

        sinkronkanSemuaData();
        tampilkanHalaman(CARD_BERANDA);
    }

    private void registerPanel(String key, BaseKaiPanel panel) {
        panelMap.put(key, panel);
        cardArea.add(panel, key);
    }

    private void bukaPencarianLayanan(String tipe) {
        searchSchedulePanel.setTipeLayanan(tipe);
        searchSchedulePanel.setTanggalDefault(tanggalSimulasi);
        tampilkanHalaman(CARD_CARI);
    }

    private void tampilkanHalaman(String cardKey) {
        cardLayout.show(cardArea, cardKey);
        sidebarPanel.setActiveMenu(cardKey);

        int activeIdx = 0;
        int i = 0;
        while (i < menuKeys.length) {
            if (menuKeys[i].equals(cardKey)) {
                activeIdx = i;
            }
            i++;
        }
        heroBanner.setContext(menuTitles[activeIdx], menuSubtitles[activeIdx]);

        // Refresh polimorfik tanpa if-else instanceof
        BaseKaiPanel activePanel = panelMap.get(cardKey);
        if (activePanel != null) {
            activePanel.refreshData();
        }
        updateCartBadge();
    }

    private void tampilkanAlurPemesanan(String cardKey, String heroTitle, String heroSub) {
        cardLayout.show(cardArea, cardKey);
        sidebarPanel.setActiveMenu(CARD_CARI);
        heroBanner.setContext(heroTitle, heroSub);
        updateCartBadge();
    }

    private void sinkronkanSemuaData() {
        for (BaseKaiPanel panel : panelMap.values()) {
            panel.refreshData();
        }
        updateCartBadge();
    }

    private void updateCartBadge() {
        int pendingCount = 0;
        if (mllPesan != null && currentUser != null) {
            PesananNode curr = mllPesan.firstPesanan;
            while (curr != null) {
                boolean milikUser = curr.user != null && curr.user.idUser != null
                        && curr.user.idUser.equals(currentUser.idUser);
                if (milikUser && "BELUM_BAYAR".equalsIgnoreCase(curr.statusBayar)) {
                    pendingCount++;
                }
                curr = curr.next;
            }
        }
        sidebarPanel.setBadgeCount(CARD_KERANJANG, pendingCount);
    }

    private void tampilkanDialogGantiTanggal() {
        JDialog dialog = new JDialog(this, "Simulasi Tanggal Hari Ini", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(390, 215);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(KaiTheme.SURFACE_WHITE);
        body.setBorder(new EmptyBorder(18, 20, 14, 20));

        JLabel lblTitle = new JLabel("Atur Tanggal Simulasi Sistem");
        lblTitle.setFont(KaiTheme.fontBold(15));
        lblTitle.setForeground(KaiTheme.KAI_BLUE);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html>Digunakan untuk menguji filter Tiket Aktif sesuai tanggal simulasi.</html>");
        lblDesc.setFont(KaiTheme.FONT_SMALL);
        lblDesc.setForeground(KaiTheme.TEXT_MUTED);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        LocalDate curDate = LocalDate.now();
        try {
            curDate = LocalDate.parse(tanggalSimulasi);
        } catch (Exception ignored) {
            curDate = LocalDate.now();
        }
        Date initDate = Date.from(curDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner spDate = new JSpinner(new SpinnerDateModel(initDate, null, null, java.util.Calendar.DAY_OF_MONTH));
        spDate.setEditor(new JSpinner.DateEditor(spDate, "yyyy-MM-dd"));
        spDate.setFont(KaiTheme.fontBold(14));
        spDate.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        spDate.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(lblTitle);
        body.add(Box.createVerticalStrut(6));
        body.add(lblDesc);
        body.add(Box.createVerticalStrut(12));
        body.add(spDate);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(KaiTheme.SURFACE_SOFT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, KaiTheme.BORDER_SOFT));

        KaiButton btnReset = new KaiButton("Reset Hari Ini", KaiButton.Style.SUBTLE, 12, 6, 12);
        btnReset.addActionListener(e -> {
            terapkanTanggalSimulasi(LocalDate.now().toString());
            dialog.dispose();
        });

        KaiButton btnSimpan = new KaiButton("Terapkan", KaiButton.Style.PRIMARY, 12, 7, 16);
        btnSimpan.addActionListener(e -> {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String tglBaru = sdf.format((Date) spDate.getValue());
            terapkanTanggalSimulasi(tglBaru);
            dialog.dispose();
        });

        footer.add(btnReset);
        footer.add(btnSimpan);

        dialog.add(body, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void terapkanTanggalSimulasi(String tanggalBaru) {
        this.tanggalSimulasi = tanggalBaru;
        this.sidebarPanel.setTanggalSimulasi(tanggalBaru);
        this.myTicketsPanel.setTanggalHariIni(tanggalBaru);
        this.searchSchedulePanel.setTanggalDefault(tanggalBaru);
        this.homePanel.setTanggalSimulasi(tanggalBaru);
        updateCartBadge();
    }

    private void prosesLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin keluar dari akun " + (currentUser != null ? currentUser.namaLengkap : "") + "?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            LoginFrame loginFrame = new LoginFrame(
                graph, mllKereta, bstJadwal, mllPesan,
                authService, scheduleService, bookingService, statistikService
            );
            loginFrame.setVisible(true);
        }
    }
}
