package com.kai.ketintang.gui.component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Komponen pemilih tanggal (Calendar Date Picker) murni Java Swing bertema KAI Jawa Timur.
 * Mendukung pembatasan rentang tanggal [minDate .. maxDate] dengan penonaktifan visual
 * untuk tanggal di luar rentang (misalnya sebelum hari ini dan > H+7).
 */
public class KaiDatePicker extends JPanel {
    private static final String[] NAMA_BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    private static final String[] HARI_SINGKAT = {
        "Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"
    };

    private LocalDate selectedDate;
    private LocalDate minDate;
    private LocalDate maxDate;
    private LocalDate referenceToday;
    private YearMonth displayedMonth;

    private final JLabel lblDateText;
    private final JPopupMenu popup;
    private final JLabel lblMonthYear;
    private final JButton btnPrevMonth;
    private final JButton btnNextMonth;
    private final JPanel gridDays;
    private final JLabel lblRangeInfo;
    private Runnable onDateChanged;

    public KaiDatePicker(LocalDate initialDate) {
        this.referenceToday = (initialDate != null) ? initialDate : LocalDate.now();
        this.selectedDate = this.referenceToday;
        this.displayedMonth = YearMonth.from(this.selectedDate);

        setLayout(new BorderLayout(0, 0));
        setBackground(KaiTheme.SURFACE_WHITE);
        setPreferredSize(new Dimension(165, 34));
        setBorder(BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        lblDateText = new JLabel(this.selectedDate.toString());
        lblDateText.setFont(KaiTheme.FONT_BODY_BOLD);
        lblDateText.setForeground(KaiTheme.TEXT_DARK);
        lblDateText.setBorder(new EmptyBorder(0, 10, 0, 6));

        JPanel iconBtn = new CalendarIconButton();
        iconBtn.setPreferredSize(new Dimension(34, 32));

        add(lblDateText, BorderLayout.CENTER);
        add(iconBtn, BorderLayout.EAST);

        // --- Popup Kalender ---
        popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(KaiTheme.BORDER_SOFT));
        popup.setBackground(KaiTheme.SURFACE_WHITE);

        JPanel calRoot = new JPanel(new BorderLayout(0, 0));
        calRoot.setBackground(KaiTheme.SURFACE_WHITE);
        calRoot.setPreferredSize(new Dimension(286, 294));

        // Header Bulan & Navigasi
        JPanel header = new JPanel(new BorderLayout(4, 0));
        header.setBackground(KaiTheme.KAI_BLUE);
        header.setBorder(new EmptyBorder(8, 10, 8, 10));

        btnPrevMonth = createNavButton("\u2039");
        btnPrevMonth.addActionListener(e -> {
            displayedMonth = displayedMonth.minusMonths(1);
            rebuildCalendarGrid();
        });

        lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setFont(KaiTheme.fontBold(13));
        lblMonthYear.setForeground(Color.WHITE);

        btnNextMonth = createNavButton("\u203A");
        btnNextMonth.addActionListener(e -> {
            displayedMonth = displayedMonth.plusMonths(1);
            rebuildCalendarGrid();
        });

        header.add(btnPrevMonth, BorderLayout.WEST);
        header.add(lblMonthYear, BorderLayout.CENTER);
        header.add(btnNextMonth, BorderLayout.EAST);

        JPanel accentLine = new JPanel();
        accentLine.setBackground(KaiTheme.KAI_ORANGE);
        accentLine.setPreferredSize(new Dimension(0, 3));

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.add(header, BorderLayout.CENTER);
        northWrap.add(accentLine, BorderLayout.SOUTH);

        // Baris nama hari + grid 6x7 tanggal
        JPanel centerWrap = new JPanel(new BorderLayout(0, 4));
        centerWrap.setBackground(KaiTheme.SURFACE_WHITE);
        centerWrap.setBorder(new EmptyBorder(8, 10, 6, 10));

        JPanel weekHeader = new JPanel(new GridLayout(1, 7, 2, 0));
        weekHeader.setBackground(KaiTheme.SURFACE_WHITE);
        int d = 0;
        while (d < HARI_SINGKAT.length) {
            JLabel lblHari = new JLabel(HARI_SINGKAT[d], SwingConstants.CENTER);
            lblHari.setFont(KaiTheme.FONT_BADGE);
            lblHari.setForeground(d == 0 ? KaiTheme.DANGER_RED : KaiTheme.TEXT_MUTED);
            weekHeader.add(lblHari);
            d++;
        }

        gridDays = new JPanel(new GridLayout(6, 7, 3, 3));
        gridDays.setBackground(KaiTheme.SURFACE_WHITE);

        centerWrap.add(weekHeader, BorderLayout.NORTH);
        centerWrap.add(gridDays, BorderLayout.CENTER);

        // Footer info rentang tanggal
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(KaiTheme.SURFACE_SOFT);
        footer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, KaiTheme.BORDER_SOFT),
            new EmptyBorder(6, 10, 6, 10)
        ));
        lblRangeInfo = new JLabel("Pilih tanggal perjalanan", SwingConstants.CENTER);
        lblRangeInfo.setFont(KaiTheme.fontPlain(10));
        lblRangeInfo.setForeground(KaiTheme.TEXT_MUTED);
        footer.add(lblRangeInfo, BorderLayout.CENTER);

        calRoot.add(northWrap, BorderLayout.NORTH);
        calRoot.add(centerWrap, BorderLayout.CENTER);
        calRoot.add(footer, BorderLayout.SOUTH);
        popup.add(calRoot);

        MouseAdapter togglePopup = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    if (popup.isVisible()) {
                        popup.setVisible(false);
                    } else {
                        displayedMonth = YearMonth.from(selectedDate);
                        rebuildCalendarGrid();
                        popup.show(KaiDatePicker.this, 0, getHeight() + 2);
                    }
                }
            }
        };
        addMouseListener(togglePopup);
        lblDateText.addMouseListener(togglePopup);
        iconBtn.addMouseListener(togglePopup);

        rebuildCalendarGrid();
    }

    public void setDateRange(LocalDate minDate, LocalDate maxDate) {
        this.minDate = minDate;
        this.maxDate = maxDate;
        if (this.selectedDate != null) {
            this.selectedDate = clampDate(this.selectedDate);
            lblDateText.setText(this.selectedDate.toString());
            displayedMonth = YearMonth.from(this.selectedDate);
        }
        updateRangeInfoText();
        rebuildCalendarGrid();
    }

    public void setReferenceToday(LocalDate referenceToday) {
        this.referenceToday = (referenceToday != null) ? referenceToday : LocalDate.now();
        rebuildCalendarGrid();
    }

    public void setSelectedDate(LocalDate date) {
        if (date != null) {
            this.selectedDate = clampDate(date);
            this.displayedMonth = YearMonth.from(this.selectedDate);
            lblDateText.setText(this.selectedDate.toString());
            rebuildCalendarGrid();
            if (onDateChanged != null) {
                onDateChanged.run();
            }
        }
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

    public String getSelectedDateString() {
        return selectedDate != null ? selectedDate.toString() : "";
    }

    public void setOnDateChanged(Runnable onDateChanged) {
        this.onDateChanged = onDateChanged;
    }

    private LocalDate clampDate(LocalDate date) {
        LocalDate result = date;
        if (minDate != null && result.isBefore(minDate)) {
            result = minDate;
        }
        if (maxDate != null && result.isAfter(maxDate)) {
            result = maxDate;
        }
        return result;
    }

    private boolean isDateEnabled(LocalDate date) {
        boolean ok = true;
        if (minDate != null && date.isBefore(minDate)) {
            ok = false;
        }
        if (maxDate != null && date.isAfter(maxDate)) {
            ok = false;
        }
        return ok;
    }

    private void updateRangeInfoText() {
        if (minDate != null && maxDate != null) {
            lblRangeInfo.setText("Aktif: " + minDate + " s.d. " + maxDate + " (Maks. H+7)");
        } else if (minDate != null) {
            lblRangeInfo.setText("Mulai dari: " + minDate);
        } else {
            lblRangeInfo.setText("Bebas pilih tanggal simulasi");
        }
    }

    private void rebuildCalendarGrid() {
        lblMonthYear.setText(NAMA_BULAN[displayedMonth.getMonthValue() - 1] + " " + displayedMonth.getYear());

        // Nonaktifkan tombol navigasi bulan bila bulan sebelumnya/berikutnya di luar rentang
        boolean canPrev = (minDate == null) || !displayedMonth.minusMonths(1).atEndOfMonth().isBefore(minDate);
        boolean canNext = (maxDate == null) || !displayedMonth.plusMonths(1).atDay(1).isAfter(maxDate);
        btnPrevMonth.setEnabled(canPrev);
        btnPrevMonth.setForeground(canPrev ? Color.WHITE : new Color(130, 165, 200));
        btnNextMonth.setEnabled(canNext);
        btnNextMonth.setForeground(canNext ? Color.WHITE : new Color(130, 165, 200));

        gridDays.removeAll();

        LocalDate firstOfMonth = displayedMonth.atDay(1);
        // DayOfWeek: MONDAY=1..SUNDAY=7 -> ubah agar Minggu=0, Senin=1, ..., Sabtu=6
        int startCol = firstOfMonth.getDayOfWeek().getValue() % 7;
        int daysInMonth = displayedMonth.lengthOfMonth();

        int cell = 0;
        while (cell < 42) {
            int dayNum = cell - startCol + 1;
            if (dayNum < 1 || dayNum > daysInMonth) {
                JPanel empty = new JPanel();
                empty.setOpaque(false);
                gridDays.add(empty);
            } else {
                LocalDate cellDate = displayedMonth.atDay(dayNum);
                boolean enabled = isDateEnabled(cellDate);
                boolean selected = cellDate.equals(selectedDate);
                boolean isToday = cellDate.equals(referenceToday);
                boolean isSunday = (cell % 7 == 0);
                DayCell cellBtn = new DayCell(dayNum, enabled, selected, isToday, isSunday);
                if (enabled) {
                    cellBtn.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mousePressed(MouseEvent e) {
                            selectedDate = cellDate;
                            lblDateText.setText(selectedDate.toString());
                            popup.setVisible(false);
                            rebuildCalendarGrid();
                            if (onDateChanged != null) {
                                onDateChanged.run();
                            }
                        }
                    });
                } else if (minDate != null && maxDate != null) {
                    cellBtn.setToolTipText("Hanya tersedia tanggal " + minDate + " s.d. " + maxDate);
                }
                gridDays.add(cellBtn);
            }
            cell++;
        }

        gridDays.revalidate();
        gridDays.repaint();
    }

    private JButton createNavButton(String symbol) {
        JButton btn = new JButton(symbol);
        btn.setFont(KaiTheme.fontBold(16));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(0, 8, 0, 8));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static class DayCell extends JPanel {
        private final String label;
        private final boolean enabled;
        private final boolean selected;
        private final boolean today;
        private final boolean sunday;
        private boolean hovered;

        DayCell(int dayNum, boolean enabled, boolean selected, boolean today, boolean sunday) {
            this.label = String.valueOf(dayNum);
            this.enabled = enabled;
            this.selected = selected;
            this.today = today;
            this.sunday = sunday;
            setOpaque(false);
            if (enabled) {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (!enabled) {
                g2.setColor(KaiTheme.SURFACE_SOFT);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 7, 7);
                g2.setColor(new Color(196, 204, 214));
                g2.setFont(KaiTheme.fontPlain(12));
            } else if (selected) {
                g2.setColor(KaiTheme.KAI_ORANGE);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(KaiTheme.fontBold(12));
            } else if (today) {
                g2.setColor(hovered ? KaiTheme.SELECTION_BG : KaiTheme.SURFACE_TINT_BLUE);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 8, 8);
                g2.setColor(KaiTheme.KAI_BLUE);
                g2.setStroke(new BasicStroke(1.3f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 8, 8);
                g2.setFont(KaiTheme.fontBold(12));
            } else {
                if (hovered) {
                    g2.setColor(KaiTheme.SURFACE_TINT_BLUE);
                    g2.fillRoundRect(1, 1, w - 2, h - 2, 8, 8);
                }
                g2.setColor(sunday ? KaiTheme.DANGER_RED : KaiTheme.TEXT_DARK);
                g2.setFont(KaiTheme.FONT_SMALL);
            }

            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(label)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(label, x, y);
            g2.dispose();
        }
    }

    private static class CalendarIconButton extends JPanel {
        CalendarIconButton() {
            setBackground(KaiTheme.SURFACE_TINT_BLUE);
            setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, KaiTheme.BORDER_SOFT));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(KaiTheme.KAI_BLUE);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int cx = (getWidth() - 16) / 2;
            int cy = (getHeight() - 15) / 2;
            g2.drawRoundRect(cx, cy + 2, 16, 13, 3, 3);
            g2.drawLine(cx, cy + 6, cx + 16, cy + 6);
            g2.drawLine(cx + 4, cy, cx + 4, cy + 3);
            g2.drawLine(cx + 12, cy, cx + 12, cy + 3);
            g2.fillRect(cx + 3, cy + 9, 3, 3);
            g2.fillRect(cx + 8, cy + 9, 3, 3);
            g2.dispose();
        }
    }
}

