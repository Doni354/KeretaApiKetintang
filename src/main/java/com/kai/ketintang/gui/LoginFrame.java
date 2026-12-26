package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.BSTJadwal;
import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLKeretaJadwal;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiDialog;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.RoundedCardPanel;
import com.kai.ketintang.loader.DataLoader;
import com.kai.ketintang.model.UserNode;
import com.kai.ketintang.service.AuthService;
import com.kai.ketintang.service.BookingService;
import com.kai.ketintang.service.ScheduleService;
import com.kai.ketintang.service.StatistikService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private static final String MODE_LOGIN = "login";
    private static final String MODE_REGISTER = "register";

    private final GraphStasiun graph;
    private final MLLKeretaJadwal mllKereta;
    private final BSTJadwal bstJadwal;
    private final MLLPemesanan mllPesan;
    private final AuthService authService;
    private final ScheduleService scheduleService;
    private final BookingService bookingService;
    private final StatistikService statistikService;

    private final CardLayout formCardLayout;
    private final JPanel formCards;
    private final KaiButton btnTabLogin;
    private final KaiButton btnTabRegister;

    private final JTextField txtLoginUser;
    private final JPasswordField txtLoginPass;
    private final JLabel lblLoginFeedback;

    private final JTextField txtRegNama;
    private final JTextField txtRegUser;
    private final JPasswordField txtRegPass;
    private final JPasswordField txtRegPassConfirm;
    private JCheckBox chkShowRegPass;
    private char defaultRegEcho;
    private final JLabel lblRegFeedback;

    public LoginFrame(GraphStasiun graph, MLLKeretaJadwal mllKereta,
                      BSTJadwal bstJadwal, MLLPemesanan mllPesan,
                      AuthService authService, ScheduleService scheduleService,
                      BookingService bookingService, StatistikService statistikService) {
        super("KAI Jawa Timur - Masuk / Daftar Akun");
        this.graph = graph;
        this.mllKereta = mllKereta;
        this.bstJadwal = bstJadwal;
        this.mllPesan = mllPesan;
        this.authService = authService;
        this.scheduleService = scheduleService;
        this.bookingService = bookingService;
        this.statistikService = statistikService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(940, 610);
        setMinimumSize(new Dimension(840, 550));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Kiri: Branding Panel KAI Jawa Timur ---
        JPanel leftPanel = new BrandHeroPanel();
        leftPanel.setPreferredSize(new Dimension(410, 0));

        // --- Kanan: Kartu Form Login & Register ---
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(KaiTheme.BG_LIGHT);
        rightPanel.setBorder(new EmptyBorder(24, 30, 24, 30));

        RoundedCardPanel authCard = new RoundedCardPanel(new BorderLayout(0, 16), new EmptyBorder(24, 28, 24, 28), 16);
        authCard.setPreferredSize(new Dimension(430, 515));

        // Tab Switcher Masuk / Daftar
        JPanel tabRow = new JPanel(new GridLayout(1, 2, 8, 0));
        tabRow.setOpaque(false);
        btnTabLogin = new KaiButton("Masuk", KaiButton.Style.SECONDARY, 12, 9, 12);
        btnTabRegister = new KaiButton("Daftar Akun Baru", KaiButton.Style.SUBTLE, 12, 8, 11);
        btnTabLogin.addActionListener(e -> switchMode(MODE_LOGIN));
        btnTabRegister.addActionListener(e -> switchMode(MODE_REGISTER));
        tabRow.add(btnTabLogin);
        tabRow.add(btnTabRegister);

        // Card Form Login
        txtLoginUser = createFullWidthInput();
        txtLoginPass = createFullWidthPassword();
        lblLoginFeedback = createFeedbackLabel();
        JPanel loginForm = buildLoginForm();

        // Card Form Register
        txtRegNama = createFullWidthInput();
        txtRegUser = createFullWidthInput();
        txtRegPass = createFullWidthPassword();
        txtRegPassConfirm = createFullWidthPassword();
        lblRegFeedback = createFeedbackLabel();
        JPanel registerForm = buildRegisterForm();

        formCardLayout = new CardLayout();
        formCards = new JPanel(formCardLayout);
        formCards.setOpaque(false);
        formCards.add(loginForm, MODE_LOGIN);
        formCards.add(registerForm, MODE_REGISTER);

        authCard.add(tabRow, BorderLayout.NORTH);
        authCard.add(formCards, BorderLayout.CENTER);

        rightPanel.add(authCard);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        switchMode(MODE_LOGIN);
    }

    private JPanel buildLoginForm() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Selamat Datang Kembali");
        title.setFont(KaiTheme.fontBold(20));
        title.setForeground(KaiTheme.KAI_BLUE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Masuk dengan akun KAI Anda untuk memesan & mengelola tiket.");
        sub.setFont(KaiTheme.FONT_SMALL);
        sub.setForeground(KaiTheme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox chkShowPass = new JCheckBox("Tampilkan password");
        chkShowPass.setOpaque(false);
        chkShowPass.setFont(KaiTheme.fontPlain(11));
        chkShowPass.setForeground(KaiTheme.TEXT_MUTED);
        chkShowPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        char defaultEcho = txtLoginPass.getEchoChar();
        chkShowPass.addActionListener(e -> txtLoginPass.setEchoChar(chkShowPass.isSelected() ? (char) 0 : defaultEcho));

        txtLoginUser.addActionListener(e -> txtLoginPass.requestFocusInWindow());
        txtLoginPass.addActionListener(e -> prosesLogin());

        KaiButton btnMasuk = new KaiButton("Masuk ke Aplikasi", KaiButton.Style.PRIMARY, 13, 10, 16);
        btnMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMasuk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnMasuk.addActionListener(e -> prosesLogin());

        // Info akun demo (memudahkan pengujian)
        JPanel demoBox = new JPanel(new BorderLayout(0, 4));
        demoBox.setBackground(KaiTheme.SURFACE_SUBTLE);
        demoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT),
            new EmptyBorder(10, 12, 10, 12)
        ));
        demoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        JLabel lblDemoTitle = new JLabel("Akun Demo Siap Pakai:");
        lblDemoTitle.setFont(KaiTheme.FONT_BADGE);
        lblDemoTitle.setForeground(KaiTheme.KAI_BLUE);

        JLabel lblDemoList = new JLabel("<html>doni / 12345 &nbsp;|&nbsp; daffa / 12345 &nbsp;|&nbsp; alvin / 12345</html>");
        lblDemoList.setFont(KaiTheme.fontPlain(11));
        lblDemoList.setForeground(KaiTheme.TEXT_BODY);

        demoBox.add(lblDemoTitle, BorderLayout.NORTH);
        demoBox.add(lblDemoList, BorderLayout.CENTER);

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(18));
        panel.add(createLeftLabel("Username"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(txtLoginUser);
        panel.add(Box.createVerticalStrut(12));
        panel.add(createLeftLabel("Password"));
        panel.add(Box.createVerticalStrut(5));
        panel.add(txtLoginPass);
        panel.add(Box.createVerticalStrut(6));
        panel.add(chkShowPass);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblLoginFeedback);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnMasuk);
        panel.add(Box.createVerticalGlue());
        panel.add(Box.createVerticalStrut(14));
        panel.add(demoBox);
        return panel;
    }

    private JPanel buildRegisterForm() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Buat Akun KAI Baru");
        title.setFont(KaiTheme.fontBold(20));
        title.setForeground(KaiTheme.KAI_BLUE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Akun baru langsung disimpan ke parent list MLL-02.");
        sub.setFont(KaiTheme.FONT_SMALL);
        sub.setForeground(KaiTheme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        defaultRegEcho = txtRegPass.getEchoChar();
        chkShowRegPass = new JCheckBox("Tampilkan password");
        chkShowRegPass.setOpaque(false);
        chkShowRegPass.setFont(KaiTheme.fontPlain(11));
        chkShowRegPass.setForeground(KaiTheme.TEXT_MUTED);
        chkShowRegPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShowRegPass.addActionListener(e -> {
            char echo = chkShowRegPass.isSelected() ? (char) 0 : defaultRegEcho;
            txtRegPass.setEchoChar(echo);
            txtRegPassConfirm.setEchoChar(echo);
        });

        txtRegPassConfirm.addActionListener(e -> prosesRegister());

        KaiButton btnDaftar = new KaiButton("Daftar Akun Sekarang", KaiButton.Style.SECONDARY, 13, 10, 16);
        btnDaftar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDaftar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnDaftar.addActionListener(e -> prosesRegister());

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(sub);
        panel.add(Box.createVerticalStrut(14));
        panel.add(createLeftLabel("Nama Lengkap"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtRegNama);
        panel.add(Box.createVerticalStrut(10));
        panel.add(createLeftLabel("Username"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtRegUser);
        panel.add(Box.createVerticalStrut(10));
        panel.add(createLeftLabel("Password"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtRegPass);
        panel.add(Box.createVerticalStrut(10));
        panel.add(createLeftLabel("Konfirmasi Password"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtRegPassConfirm);
        panel.add(Box.createVerticalStrut(6));
        panel.add(chkShowRegPass);
        panel.add(Box.createVerticalStrut(8));
        panel.add(lblRegFeedback);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnDaftar);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private void switchMode(String mode) {
        boolean isLogin = MODE_LOGIN.equals(mode);
        formCardLayout.show(formCards, mode);
        btnTabLogin.setButtonStyle(isLogin ? KaiButton.Style.SECONDARY : KaiButton.Style.SUBTLE, 9, 12);
        btnTabRegister.setButtonStyle(!isLogin ? KaiButton.Style.SECONDARY : KaiButton.Style.SUBTLE, 9, 12);
        lblLoginFeedback.setText(" ");
        lblRegFeedback.setText(" ");
        if (chkShowRegPass != null) {
            chkShowRegPass.setSelected(false);
            txtRegPass.setEchoChar(defaultRegEcho);
            txtRegPassConfirm.setEchoChar(defaultRegEcho);
        }
    }

    private void prosesLogin() {
        String username = txtLoginUser.getText() == null ? "" : txtLoginUser.getText().trim();
        String password = new String(txtLoginPass.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblLoginFeedback.setForeground(KaiTheme.DANGER_RED);
            lblLoginFeedback.setText("Username dan password wajib diisi.");
            return;
        }

        UserNode user = (authService != null && mllPesan != null)
                ? authService.login(mllPesan, username, password)
                : null;

        if (user == null) {
            lblLoginFeedback.setForeground(KaiTheme.DANGER_RED);
            lblLoginFeedback.setText("Login gagal. Username atau password tidak cocok.");
            txtLoginPass.setText("");
            txtLoginPass.requestFocusInWindow();
            return;
        }

        dispose();
        MainDashboardFrame dashboard = new MainDashboardFrame(
            graph, mllKereta, bstJadwal, mllPesan,
            authService, scheduleService, bookingService, statistikService,
            user
        );
        dashboard.setVisible(true);
    }

    private void prosesRegister() {
        String nama = txtRegNama.getText() == null ? "" : txtRegNama.getText().trim();
        String username = txtRegUser.getText() == null ? "" : txtRegUser.getText().trim();
        String pass = new String(txtRegPass.getPassword());
        String passConfirm = new String(txtRegPassConfirm.getPassword());

        if (nama.isEmpty() || username.isEmpty() || pass.isEmpty()) {
            lblRegFeedback.setForeground(KaiTheme.DANGER_RED);
            lblRegFeedback.setText("Semua kolom wajib diisi.");
            return;
        }
        if (username.contains(" ")) {
            lblRegFeedback.setForeground(KaiTheme.DANGER_RED);
            lblRegFeedback.setText("Username tidak boleh mengandung spasi.");
            return;
        }
        if (pass.length() < 4) {
            lblRegFeedback.setForeground(KaiTheme.DANGER_RED);
            lblRegFeedback.setText("Password minimal 4 karakter.");
            return;
        }
        if (!pass.equals(passConfirm)) {
            lblRegFeedback.setForeground(KaiTheme.DANGER_RED);
            lblRegFeedback.setText("Konfirmasi password tidak cocok.");
            return;
        }

        boolean ok = (authService != null && mllPesan != null)
                && authService.register(mllPesan, username, pass, nama);

        if (!ok) {
            lblRegFeedback.setForeground(KaiTheme.DANGER_RED);
            lblRegFeedback.setText("Registrasi gagal. Username mungkin sudah digunakan.");
            return;
        }

        KaiDialog.showSuccess(
            this,
            "Registrasi Berhasil",
            "Registrasi akun '" + username + "' berhasil!\nSilakan masuk menggunakan username dan password baru Anda."
        );

        txtRegNama.setText("");
        txtRegUser.setText("");
        txtRegPass.setText("");
        txtRegPassConfirm.setText("");

        switchMode(MODE_LOGIN);
        txtLoginUser.setText(username);
        txtLoginPass.setText("");
        lblLoginFeedback.setForeground(KaiTheme.GREEN_OK);
        lblLoginFeedback.setText("Akun berhasil dibuat. Silakan login.");
        txtLoginPass.requestFocusInWindow();
    }

    private JLabel createLeftLabel(String text) {
        JLabel l = KaiTheme.createFieldLabel(text);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel createFeedbackLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(KaiTheme.FONT_LABEL);
        l.setForeground(KaiTheme.DANGER_RED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField createFullWidthInput() {
        JTextField f = KaiTheme.createInputField(320, 36);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }

    private JPasswordField createFullWidthPassword() {
        JPasswordField f = KaiTheme.createPasswordField(320, 36);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }

    private static class BrandHeroPanel extends JPanel {
        BrandHeroPanel() {
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(36, 32, 32, 32));

            JPanel content = new JPanel();
            content.setOpaque(false);
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

            JLabel lblBrand = new JLabel("<html><b style='font-size:18px;color:white;'>KAI JAWA TIMUR</b><br>"
                    + "<span style='font-size:11px;color:#B7D3F1;'>Kereta Api Ketintang</span></html>");
            lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblHeadline = new JLabel("<html>Sistem Simulasi Jadwal &amp;<br>Pemesanan Tiket Kereta Api</html>");
            lblHeadline.setFont(KaiTheme.fontBold(22));
            lblHeadline.setForeground(Color.WHITE);
            lblHeadline.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel accentLine = new JPanel();
            accentLine.setBackground(KaiTheme.KAI_ORANGE);
            accentLine.setPreferredSize(new Dimension(64, 4));
            accentLine.setMaximumSize(new Dimension(64, 4));
            accentLine.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblDesc = new JLabel("<html>Layanan pemesanan tiket Kereta Lokal Jawa Timur dan Kereta Antarkota lintas Jawa untuk perjalanan yang cepat dan terstruktur.</html>");
            lblDesc.setFont(KaiTheme.FONT_BODY);
            lblDesc.setForeground(new Color(216, 232, 249));
            lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

            content.add(lblBrand);
            content.add(Box.createVerticalStrut(28));
            content.add(lblHeadline);
            content.add(Box.createVerticalStrut(12));
            content.add(accentLine);
            content.add(Box.createVerticalStrut(16));
            content.add(lblDesc);
            content.add(Box.createVerticalStrut(24));
            content.add(createFeatureBullet("Jaringan 20 stasiun & 20 jalur rel berbobot"));
            content.add(Box.createVerticalStrut(8));
            content.add(createFeatureBullet("Jadwal otomatis terurut dari pagi hingga malam"));
            content.add(Box.createVerticalStrut(8));
            content.add(createFeatureBullet("Penahanan stok, Keranjang, E-Ticket & Statistik"));

            JLabel lblFoot = new JLabel("Telkom University Surabaya \u2022 Tubes Struktur Data");
            lblFoot.setFont(KaiTheme.fontPlain(11));
            lblFoot.setForeground(new Color(165, 198, 232));

            add(content, BorderLayout.NORTH);
            add(lblFoot, BorderLayout.SOUTH);
        }

        private JLabel createFeatureBullet(String text) {
            JLabel l = new JLabel("\u2713  " + text);
            l.setFont(KaiTheme.FONT_SMALL);
            l.setForeground(new Color(235, 244, 255));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            return l;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, KaiTheme.KAI_NAVY, getWidth(), getHeight(), KaiTheme.KAI_BLUE));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(new Color(255, 255, 255, 14));
            g.fillOval(getWidth() - 160, getHeight() - 160, 220, 220);
            g.setColor(new Color(238, 108, 46, 36));
            g.fillOval(-50, getHeight() - 120, 170, 170);
            g.dispose();
        }
    }

    public static void main(String[] args) {
        GraphStasiun graph = new GraphStasiun();
        MLLKeretaJadwal mllKereta = new MLLKeretaJadwal();
        BSTJadwal bstJadwal = new BSTJadwal();
        MLLPemesanan mllPesan = new MLLPemesanan();

        DataLoader loader = new DataLoader();
        AuthService authService = new AuthService();
        ScheduleService scheduleService = new ScheduleService();
        BookingService bookingService = new BookingService();
        StatistikService statistikService = new StatistikService();
        loader.loadAllData(graph, mllKereta, bstJadwal, mllPesan);

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan look and feel default
            }
            new LoginFrame(
                graph, mllKereta, bstJadwal, mllPesan,
                authService, scheduleService, bookingService, statistikService
            ).setVisible(true);
        });
    }
}
