package com.kai.ketintang.gui.component;

import com.kai.ketintang.model.UserNode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Panel sidebar navigasi gradasi KAI Jawa Timur lengkap dengan
 * brand header, info user, daftar tombol menu berikon & badge,
 * kontrol tanggal simulasi, dan tombol logout.
 */
public class SidebarPanel extends JPanel {
    private final JPanel menuContainer;
    private final JLabel lblTanggal;
    private final SidebarMenuButton[] menuButtons;
    private final String[] menuKeys;

    public interface MenuSelectionListener {
        void onMenuSelected(String cardKey);
    }

    public SidebarPanel(UserNode user, String initialDate,
                        String[] menuTitles, String[] menuKeys,
                        MenuSelectionListener selectionListener,
                        Runnable onUbahTanggal, Runnable onLogout) {
        this.menuKeys = menuKeys;
        this.menuButtons = new SidebarMenuButton[menuTitles.length];
        this.lblTanggal = new JLabel(initialDate);

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(256, 0));
        setBackground(KaiTheme.KAI_NAVY);

        // Brand header + user info
        JPanel northStack = new JPanel();
        northStack.setOpaque(false);
        northStack.setLayout(new BoxLayout(northStack, BoxLayout.Y_AXIS));
        northStack.add(createBrandHeader());
        northStack.add(createUserCard(user));
        add(northStack, BorderLayout.NORTH);

        // Menu List
        JPanel menuWrap = new JPanel(new BorderLayout());
        menuWrap.setOpaque(false);
        menuWrap.setBorder(new EmptyBorder(8, 12, 12, 12));
        menuContainer = new JPanel();
        menuContainer.setOpaque(false);
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));

        int i = 0;
        while (i < menuTitles.length) {
            final String key = menuKeys[i];
            SidebarMenuButton btn = new SidebarMenuButton(menuTitles[i], i);
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.addActionListener(e -> {
                if (selectionListener != null) {
                    selectionListener.onMenuSelected(key);
                }
            });
            menuButtons[i] = btn;
            menuContainer.add(btn);
            menuContainer.add(Box.createVerticalStrut(5));
            i++;
        }

        menuWrap.add(menuContainer, BorderLayout.NORTH);
        add(menuWrap, BorderLayout.CENTER);

        // Footer: Simulasi Tanggal + Logout
        add(createFooter(onUbahTanggal, onLogout), BorderLayout.SOUTH);
    }

    public void setActiveMenu(String cardKey) {
        int i = 0;
        while (i < menuKeys.length) {
            menuButtons[i].setActive(menuKeys[i].equals(cardKey));
            i++;
        }
    }

    public void setBadgeCount(String cardKey, int count) {
        int i = 0;
        while (i < menuKeys.length) {
            if (menuKeys[i].equals(cardKey)) {
                menuButtons[i].setBadgeCount(count);
            }
            i++;
        }
    }

    public void setTanggalSimulasi(String tanggalBaru) {
        this.lblTanggal.setText(tanggalBaru);
    }

    private JPanel createBrandHeader() {
        JPanel brand = new JPanel(new BorderLayout(0, 10));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(22, 18, 14, 16));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("KAI JATIM");
        title.setForeground(Color.WHITE);
        title.setFont(KaiTheme.fontBold(19));
        JLabel subtitle = new JLabel("Kereta Api Ketintang");
        subtitle.setForeground(new Color(183, 211, 241));
        subtitle.setFont(KaiTheme.fontPlain(11));
        brandText.add(title);
        brandText.add(Box.createVerticalStrut(3));
        brandText.add(subtitle);
        brand.add(brandText, BorderLayout.CENTER);

        JPanel brandAccent = new JPanel();
        brandAccent.setBackground(KaiTheme.KAI_ORANGE);
        brandAccent.setPreferredSize(new Dimension(1, 2));
        brand.add(brandAccent, BorderLayout.SOUTH);
        return brand;
    }

    private JPanel createUserCard(UserNode user) {
        JPanel userWrap = new JPanel(new BorderLayout());
        userWrap.setOpaque(false);
        userWrap.setBorder(new EmptyBorder(6, 14, 6, 14));
        JPanel userCard = new JPanel(new GridLayout(2, 1, 0, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
        };
        userCard.setOpaque(false);
        userCard.setBorder(new EmptyBorder(9, 12, 9, 12));
        JLabel lblUserNama = new JLabel(user != null ? user.namaLengkap : "Pengguna");
        lblUserNama.setForeground(Color.WHITE);
        lblUserNama.setFont(KaiTheme.FONT_LABEL);
        JLabel lblUsername = new JLabel(user != null ? ("@" + user.username + "  \u2022  " + user.idUser) : "-");
        lblUsername.setForeground(new Color(183, 211, 241));
        lblUsername.setFont(KaiTheme.fontPlain(11));
        userCard.add(lblUserNama);
        userCard.add(lblUsername);
        userWrap.add(userCard, BorderLayout.CENTER);
        return userWrap;
    }

    private JPanel createFooter(Runnable onUbahTanggal, Runnable onLogout) {
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(new EmptyBorder(10, 14, 16, 14));

        JPanel dateCard = new JPanel(new BorderLayout(6, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
        };
        dateCard.setOpaque(false);
        dateCard.setBorder(new EmptyBorder(8, 12, 8, 10));
        dateCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dateInfo = new JPanel(new GridLayout(2, 1, 0, 2));
        dateInfo.setOpaque(false);
        JLabel lblDateCap = new JLabel("Tanggal Simulasi:");
        lblDateCap.setFont(KaiTheme.fontPlain(10));
        lblDateCap.setForeground(new Color(183, 211, 241));
        lblTanggal.setFont(KaiTheme.FONT_LABEL);
        lblTanggal.setForeground(Color.WHITE);
        dateInfo.add(lblDateCap);
        dateInfo.add(lblTanggal);

        KaiButton btnUbahTgl = new KaiButton("Ubah", KaiButton.Style.PRIMARY, 11, 5, 10);
        btnUbahTgl.addActionListener(e -> {
            if (onUbahTanggal != null) {
                onUbahTanggal.run();
            }
        });

        dateCard.add(dateInfo, BorderLayout.CENTER);
        dateCard.add(btnUbahTgl, BorderLayout.EAST);

        JButton btnLogout = new JButton("Logout / Ganti Akun");
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLogout.setForeground(new Color(255, 215, 215));
        btnLogout.setFont(KaiTheme.FONT_LABEL);
        btnLogout.setFocusPainted(false);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setOpaque(false);
        btnLogout.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 255, 255, 55)),
            new EmptyBorder(8, 12, 8, 12)
        ));
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });

        footer.add(dateCard);
        footer.add(Box.createVerticalStrut(10));
        footer.add(btnLogout);
        return footer;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setPaint(new GradientPaint(0, 0, KaiTheme.KAI_NAVY, 0, getHeight(), KaiTheme.KAI_BLUE));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(new Color(255, 255, 255, 24));
        g.drawLine(getWidth() - 1, 0, getWidth() - 1, getHeight());
        g.dispose();
    }

    private static class SidebarMenuButton extends JButton {
        private boolean active;
        private boolean hovered;
        private int badgeCount;

        SidebarMenuButton(String title, int iconType) {
            super(title);
            setFont(KaiTheme.FONT_BODY);
            setForeground(new Color(208, 222, 239));
            setIcon(new MenuIcon(iconType));
            setIconTextGap(13);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(new EmptyBorder(10, 16, 10, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(224, 44));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent event) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent event) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active || hovered ? Color.WHITE : new Color(208, 222, 239));
            setFont(active ? KaiTheme.FONT_BODY_BOLD : KaiTheme.FONT_BODY);
            repaint();
        }

        void setBadgeCount(int badgeCount) {
            this.badgeCount = Math.max(0, badgeCount);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g.setColor(new Color(255, 255, 255, 30));
                g.fillRoundRect(3, 1, getWidth() - 6, getHeight() - 2, 12, 12);
                g.setColor(KaiTheme.KAI_ORANGE);
                g.fillRoundRect(3, 7, 4, getHeight() - 14, 4, 4);
            } else if (hovered) {
                g.setColor(new Color(255, 255, 255, 17));
                g.fillRoundRect(3, 1, getWidth() - 6, getHeight() - 2, 12, 12);
            }
            g.dispose();
            super.paintComponent(graphics);
            if (badgeCount > 0) {
                Graphics2D badgeGraphics = (Graphics2D) graphics.create();
                badgeGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                String text = badgeCount > 99 ? "99+" : String.valueOf(badgeCount);
                badgeGraphics.setFont(KaiTheme.fontBold(10));
                FontMetrics metrics = badgeGraphics.getFontMetrics();
                int width = Math.max(22, metrics.stringWidth(text) + 12);
                int x = getWidth() - width - 12;
                int y = (getHeight() - 20) / 2;
                badgeGraphics.setColor(KaiTheme.KAI_ORANGE);
                badgeGraphics.fillRoundRect(x, y, width, 20, 10, 10);
                badgeGraphics.setColor(Color.WHITE);
                badgeGraphics.drawString(text, x + (width - metrics.stringWidth(text)) / 2,
                        y + (20 - metrics.getHeight()) / 2 + metrics.getAscent());
                badgeGraphics.dispose();
            }
        }
    }

    private static class MenuIcon implements Icon {
        private final int type;

        MenuIcon(int type) {
            this.type = type;
        }

        @Override
        public int getIconWidth() {
            return 20;
        }

        @Override
        public int getIconHeight() {
            return 20;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(222, 235, 250));
            g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (type == 0) {
                g.drawLine(x + 2, y + 10, x + 10, y + 3);
                g.drawLine(x + 10, y + 3, x + 18, y + 10);
                g.drawRect(x + 5, y + 10, 10, 7);
            } else if (type == 1) {
                g.drawOval(x + 3, y + 3, 11, 11);
                g.drawLine(x + 12, y + 12, x + 17, y + 17);
            } else if (type == 2) {
                g.drawRoundRect(x + 2, y + 3, 16, 14, 5, 5);
                g.drawLine(x + 5, y + 7, x + 15, y + 7);
                g.drawLine(x + 5, y + 11, x + 15, y + 11);
                g.fillOval(x + 5, y + 14, 2, 2);
                g.fillOval(x + 13, y + 14, 2, 2);
            } else if (type == 3) {
                g.drawRoundRect(x + 3, y + 5, 14, 12, 2, 2);
                g.drawLine(x + 2, y + 5, x + 18, y + 5);
                g.drawLine(x + 7, y + 3, x + 7, y + 7);
                g.drawLine(x + 13, y + 3, x + 13, y + 7);
            } else if (type == 4) {
                g.drawRoundRect(x + 3, y + 2, 14, 16, 2, 2);
                g.drawLine(x + 7, y + 5, x + 13, y + 5);
                g.drawLine(x + 6, y + 14, x + 14, y + 14);
            } else if (type == 5) {
                g.drawArc(x + 3, y + 2, 14, 14, 35, 300);
                g.drawLine(x + 10, y + 7, x + 10, y + 11);
                g.drawLine(x + 10, y + 11, x + 13, y + 13);
            } else {
                g.drawLine(x + 3, y + 17, x + 3, y + 10);
                g.drawLine(x + 8, y + 17, x + 8, y + 6);
                g.drawLine(x + 13, y + 17, x + 13, y + 3);
                g.drawLine(x + 2, y + 17, x + 18, y + 17);
            }
            g.dispose();
        }
    }
}

