package com.kai.ketintang.gui;

import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.component.BaseKaiPanel;
import com.kai.ketintang.gui.component.ETicketDialog;
import com.kai.ketintang.gui.component.KaiButton;
import com.kai.ketintang.gui.component.KaiTheme;
import com.kai.ketintang.gui.component.RoundedCardPanel;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.UserNode;
import com.kai.ketintang.service.BookingService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

public class MyTicketsPanel extends BaseKaiPanel {
    private final MLLPemesanan mllPesan;
    private final BookingService bookingService;
    private final UserNode currentUser;
    private final JComboBox<String> cbFilterTipe;
    private final JTextField txtCariKode;
    private final JPanel ticketListPanel;
    private final JLabel lblSubtitle;
    private String tanggalHariIniCustom;

    public MyTicketsPanel(MLLPemesanan mllPesan, BookingService bookingService, UserNode currentUser) {
        super(16, 24, 28);
        this.mllPesan = mllPesan;
        this.bookingService = bookingService;
        this.currentUser = currentUser;
        this.tanggalHariIniCustom = null;

        // --- Header ---
        JPanel topWrapper = new JPanel(new BorderLayout(0, 12));
        topWrapper.setBackground(KaiTheme.BG_LIGHT);

        lblSubtitle = new JLabel("Tiket berstatus LUNAS untuk perjalanan mendatang mulai " + LocalDate.now());
        JPanel titleBlock = createTitleBlock("Tiket Saya - Tiket Aktif", lblSubtitle, 24);

        // Bar Filter Tipe Kereta & Pencarian
        RoundedCardPanel filterBar = new RoundedCardPanel(new BorderLayout(12, 0), new EmptyBorder(12, 16, 12, 16));
        JPanel filterInputs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterInputs.setOpaque(false);

        cbFilterTipe = new JComboBox<>(new String[]{"Semua", "Lokal Jatim", "Antarkota"});
        cbFilterTipe.setPreferredSize(new Dimension(140, 32));
        cbFilterTipe.addActionListener(e -> refreshData());

        txtCariKode = new JTextField(18);
        txtCariKode.setPreferredSize(new Dimension(190, 32));
        txtCariKode.addActionListener(e -> refreshData());

        filterInputs.add(KaiTheme.createFieldLabel("Filter Tipe Kereta:"));
        filterInputs.add(cbFilterTipe);
        filterInputs.add(KaiTheme.createFieldLabel("Cari Kode / Kereta:"));
        filterInputs.add(txtCariKode);

        KaiButton btnRefresh = new KaiButton("Terapkan", KaiButton.Style.SECONDARY);
        btnRefresh.addActionListener(e -> refreshData());

        filterBar.add(filterInputs, BorderLayout.CENTER);
        filterBar.add(btnRefresh, BorderLayout.EAST);

        topWrapper.add(titleBlock, BorderLayout.NORTH);
        topWrapper.add(filterBar, BorderLayout.CENTER);

        // --- Daftar Kartu Tiket ---
        ticketListPanel = new JPanel();
        ticketListPanel.setLayout(new BoxLayout(ticketListPanel, BoxLayout.Y_AXIS));
        ticketListPanel.setBackground(KaiTheme.BG_LIGHT);

        add(topWrapper, BorderLayout.NORTH);
        add(createCleanScrollPane(ticketListPanel), BorderLayout.CENTER);

        refreshData();
    }

    public void setTanggalHariIni(String tanggalHariIni) {
        if (tanggalHariIni != null && !tanggalHariIni.trim().isEmpty()) {
            this.tanggalHariIniCustom = tanggalHariIni.trim();
        } else {
            this.tanggalHariIniCustom = null;
        }
        refreshData();
    }

    @Override
    public void refreshData() {
        ticketListPanel.removeAll();
        String hariIni = (tanggalHariIniCustom != null) ? tanggalHariIniCustom : LocalDate.now().toString();
        String filter = cbFilterTipe.getSelectedItem() == null ? "Semua" : cbFilterTipe.getSelectedItem().toString();
        String keyword = txtCariKode.getText() == null ? "" : txtCariKode.getText().trim().toLowerCase();

        lblSubtitle.setText("Tiket berstatus LUNAS untuk perjalanan mendatang mulai " + hariIni);

        PesananNode[] tiketAktif = (bookingService != null && mllPesan != null && currentUser != null)
                ? bookingService.getTiketAktif(mllPesan, currentUser, hariIni, filter)
                : null;
        int tampil = 0;

        if (tiketAktif != null) {
            int i = 0;
            while (i < tiketAktif.length) {
                PesananNode p = tiketAktif[i];
                if (p != null) {
                    String namaKereta = (p.jadwal != null && p.jadwal.parentKereta != null && p.jadwal.parentKereta.namaKereta != null)
                            ? p.jadwal.parentKereta.namaKereta : "-";
                    String kode = p.kodeBooking == null ? "" : p.kodeBooking;

                    boolean cocok = keyword.isEmpty()
                            || kode.toLowerCase().contains(keyword)
                            || namaKereta.toLowerCase().contains(keyword);

                    if (cocok) {
                        ticketListPanel.add(createTicketCard(p));
                        ticketListPanel.add(Box.createVerticalStrut(12));
                        tampil++;
                    }
                }
                i++;
            }
        }

        if (tampil == 0) {
            ticketListPanel.add(KaiTheme.createEmptyStateCard("Belum ada tiket aktif untuk filter yang dipilih."));
        }

        ticketListPanel.revalidate();
        ticketListPanel.repaint();
    }

    private JPanel createTicketCard(PesananNode p) {
        RoundedCardPanel card = new RoundedCardPanel(new BorderLayout(18, 8), new EmptyBorder(16, 20, 16, 20));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));

        String namaKereta = (p.jadwal != null && p.jadwal.parentKereta != null) ? p.jadwal.parentKereta.namaKereta : "-";
        String tipeKereta = (p.jadwal != null && p.jadwal.parentKereta != null) ? p.jadwal.parentKereta.tipeKereta : "-";
        String jamBerangkat = p.jadwal != null ? KaiTheme.formatJam(p.jadwal.jamBerangkatMenit) : "-";

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 5));
        info.setOpaque(false);

        JPanel rowTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rowTop.setOpaque(false);
        JLabel lblKode = new JLabel("Booking: " + p.kodeBooking);
        lblKode.setFont(KaiTheme.FONT_BODY_BOLD);
        lblKode.setForeground(KaiTheme.TEXT_MUTED);
        rowTop.add(lblKode);
        rowTop.add(KaiTheme.createTypeBadge(tipeKereta));

        JLabel lblKeretaRute = new JLabel(namaKereta + "  |  " + p.stasiunNaik + " \u2192 " + p.stasiunTurun);
        lblKeretaRute.setFont(KaiTheme.FONT_CARD_TITLE);
        lblKeretaRute.setForeground(KaiTheme.KAI_BLUE);

        JLabel lblJadwal = new JLabel("Tanggal: " + p.tanggalBerangkat + "  |  Berangkat: " + jamBerangkat
                + "  |  " + p.jumlahTiket + " Penumpang  |  " + KaiTheme.formatRupiah(p.totalHarga));
        lblJadwal.setFont(KaiTheme.FONT_BODY);
        lblJadwal.setForeground(KaiTheme.TEXT_BODY);

        info.add(rowTop);
        info.add(lblKeretaRute);
        info.add(lblJadwal);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setOpaque(false);
        KaiButton btnETicket = new KaiButton("Lihat E-Ticket", KaiButton.Style.PRIMARY);
        btnETicket.setPreferredSize(new Dimension(145, 38));
        btnETicket.addActionListener(e -> showETicketModal(p));
        rightPanel.add(btnETicket);

        card.add(info, BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);
        return card;
    }

    private void showETicketModal(PesananNode p) {
        String jamBerangkat = p.jadwal != null ? KaiTheme.formatJam(p.jadwal.jamBerangkatMenit) : "-";
        ETicketDialog dialog = new ETicketDialog(
            this, p,
            "E-Ticket Detail Elektronik",
            "E-TICKET RESMI KKK JAWA TIMUR",
            "Jam Berangkat", jamBerangkat,
            "KKK000", "Tutup",
            490, 500
        );
        dialog.setVisible(true);
    }
}
