/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.kai.ketintang;

import java.time.LocalDate;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.kai.ketintang.datastructure.BSTJadwal;
import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLKeretaJadwal;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.gui.LoginFrame;
import com.kai.ketintang.loader.DataLoader;
import com.kai.ketintang.model.BSTNode;
import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.model.KeretaNode;
import com.kai.ketintang.model.PenumpangNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.StasiunNode;
import com.kai.ketintang.model.UserNode;
import com.kai.ketintang.service.AuthService;
import com.kai.ketintang.service.BookingService;
import com.kai.ketintang.service.ScheduleService;
import com.kai.ketintang.service.StatistikService;

/**
 *
 * @author Doni354
 */
public class KeretaApiKetintang {
    // I.S. Program dijalankan dengan 4 file CSV berada di folder data/.
    // F.S. Seluruh struktur data diinstansiasi secara lokal (tanpa variabel global),
    //      diisi oleh DataLoader, lalu menjalankan simulasi CLI untuk pengujian sistem.
    public static void main(String[] args) {
        // 1. Instansiasi seluruh ADT secara lokal di main() (TANPA VARIABEL GLOBAL)
        GraphStasiun graph = new GraphStasiun();
        MLLKeretaJadwal mllKereta = new MLLKeretaJadwal();
        BSTJadwal bstJadwal = new BSTJadwal();
        MLLPemesanan mllPesan = new MLLPemesanan();

        // 2. Instansiasi Loader dan seluruh Service
        DataLoader loader = new DataLoader();
        AuthService authService = new AuthService();
        ScheduleService scheduleService = new ScheduleService();
        BookingService bookingService = new BookingService();
        StatistikService statistikService = new StatistikService();

        // 3. Muat data master dari 4 file CSV + akun dummy
        loader.loadAllData(graph, mllKereta, bstJadwal, mllPesan);

        System.out.println("===================================================");
        System.out.println("   KERETA API KETINTANG - CLI TESTER (KAI JATIM)   ");
        System.out.println("===================================================");
        System.out.println("Data termuat -> Stasiun: " + graph.hitungJumlahStasiun()
                + " | Jadwal BST: " + bstJadwal.countNodes()
                + " | Tinggi BST: " + bstJadwal.getHeight()
                + " | User: " + mllPesan.hitungTotalUser());

        // 4. Jalankan mode GUI (default) atau mode CLI jika dijalankan dengan argumen --cli
        boolean modeCLI = false;
        if (args != null) {
            int i = 0;
            while (i < args.length && !modeCLI) {
                if ("--cli".equalsIgnoreCase(args[i])) {
                    modeCLI = true;
                } else {
                    i++;
                }
            }
        }

        if (modeCLI) {
            Scanner sc = new Scanner(System.in);
            jalankanModeCLI(sc, graph, mllKereta, bstJadwal, mllPesan,
                    authService, scheduleService, bookingService, statistikService);
            sc.close();
        } else {
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // Gunakan Look & Feel default jika gagal
                }
                LoginFrame loginFrame = new LoginFrame(
                        graph, mllKereta, bstJadwal, mllPesan,
                        authService, scheduleService, bookingService, statistikService
                );
                loginFrame.setVisible(true);
            });
        }
    }

    // I.S. Seluruh ADT, service, dan Scanner terdefinisi.
    // F.S. Menjalankan siklus menu autentikasi dan dashboard CLI hingga user memilih keluar.
    public static void jalankanModeCLI(Scanner sc, GraphStasiun graph, MLLKeretaJadwal mllKereta,
                                       BSTJadwal bstJadwal, MLLPemesanan mllPesan,
                                       AuthService authService, ScheduleService scheduleService,
                                       BookingService bookingService, StatistikService statistikService) {
        boolean running = true;
        UserNode currentUser = null;
        String tanggalHariIni = LocalDate.now().toString(); // Format YYYY-MM-DD

        while (running) {
            if (currentUser == null) {
                System.out.println("\n--- MENU AUTENTIKASI ---");
                System.out.println("1. Login (contoh akun dummy: doni / 12345)");
                System.out.println("2. Register Akun Baru");
                System.out.println("0. Keluar");
                System.out.print("Pilih: ");
                String pilih = sc.nextLine().trim();

                if (pilih.equals("1")) {
                    System.out.print("Username: ");
                    String u = sc.nextLine();
                    System.out.print("Password: ");
                    String p = sc.nextLine();
                    currentUser = authService.login(mllPesan, u, p);
                    if (currentUser != null) {
                        System.out.println("Login berhasil! Selamat datang, " + currentUser.namaLengkap);
                    } else {
                        System.out.println("Login gagal! Username atau password salah.");
                    }
                } else if (pilih.equals("2")) {
                    System.out.print("Username baru (tanpa spasi): ");
                    String u = sc.nextLine();
                    System.out.print("Password baru (min 4 karakter): ");
                    String p = sc.nextLine();
                    System.out.print("Nama Lengkap: ");
                    String n = sc.nextLine();
                    boolean ok = authService.register(mllPesan, u, p, n);
                    if (ok) {
                        System.out.println("Registrasi berhasil! Silakan login.");
                    } else {
                        System.out.println("Registrasi gagal (username sudah dipakai / input tidak valid).");
                    }
                } else if (pilih.equals("0")) {
                    running = false;
                } else {
                    System.out.println("Pilihan tidak valid.");
                }
            } else {
                System.out.println("\n=== DASHBOARD KAI (" + currentUser.namaLengkap + " | Hari ini: " + tanggalHariIni + ") ===");
                System.out.println("1. Semua Jadwal Kereta (BST In-Order)");
                System.out.println("2. Cari & Pesan Tiket (Alur KAI: Tipe -> Rute -> Penumpang -> Review/Bayar)");
                System.out.println("3. Keranjang / Pesanan Belum Dibayar (Bayar / Cancel Booking)");
                System.out.println("4. Tiket Saya (Aktif >= Hari Ini + Filter)");
                System.out.println("5. Riwayat Pembelian (Semua LUNAS)");
                System.out.println("6. Statistik Operasional (Kereta Terpadat & Tujuan Terpopuler)");
                System.out.println("7. Simulasi Ganti Tanggal Hari Ini (Test Tiket H+1)");
                System.out.println("8. Logout");
                System.out.print("Pilih menu: ");
                String menu = sc.nextLine().trim();

                if (menu.equals("1")) {
                    menuSemuaJadwal(bstJadwal, scheduleService);
                } else if (menu.equals("2")) {
                    menuCariDanPesan(sc, graph, mllKereta, bstJadwal, mllPesan,
                            scheduleService, bookingService, currentUser);
                } else if (menu.equals("3")) {
                    menuKeranjang(sc, mllPesan, bookingService, currentUser);
                } else if (menu.equals("4")) {
                    menuTiketSaya(sc, mllPesan, bookingService, currentUser, tanggalHariIni);
                } else if (menu.equals("5")) {
                    menuRiwayat(mllPesan, bookingService, currentUser);
                } else if (menu.equals("6")) {
                    menuStatistik(graph, mllKereta, mllPesan, statistikService);
                } else if (menu.equals("7")) {
                    System.out.print("Masukkan simulasi tanggal hari ini (YYYY-MM-DD): ");
                    String tglBaru = sc.nextLine().trim();
                    if (tglBaru.length() == 10) {
                        tanggalHariIni = tglBaru;
                        System.out.println("Tanggal simulasi diubah ke: " + tanggalHariIni);
                    }
                } else if (menu.equals("8")) {
                    currentUser = null;
                    System.out.println("Anda telah logout.");
                } else {
                    System.out.println("Menu tidak valid.");
                }
            }
        }
    }

    // I.S. bstJadwal dan scheduleService terdefinisi.
    // F.S. Menampilkan seluruh jadwal terurut In-Order beserta info min, max, dan jumlah node BST.
    private static void menuSemuaJadwal(BSTJadwal bstJadwal, ScheduleService scheduleService) {
        System.out.println("\n--- SEMUA JADWAL KERETA (TERURUT JAM VIA BST IN-ORDER) ---");
        BSTNode minNode = bstJadwal.getMin();
        BSTNode maxNode = bstJadwal.getMax();
        if (minNode != null && maxNode != null) {
            System.out.println("Jadwal Paling Pagi : " + minNode.dataJadwal.formatMenitKeJam(minNode.keyJamMenit)
                    + " (" + minNode.dataJadwal.parentKereta.namaKereta + ")");
            System.out.println("Jadwal Paling Malam: " + maxNode.dataJadwal.formatMenitKeJam(maxNode.keyJamMenit)
                    + " (" + maxNode.dataJadwal.parentKereta.namaKereta + ")");
            System.out.println("Total Jadwal Aktif : " + bstJadwal.countNodes());
        }
        JadwalNode[] semua = scheduleService.getSemuaJadwal(bstJadwal);
        for (int i = 0; i < semua.length; i++) {
            JadwalNode j = semua[i];
            String awal = j.ruteStasiun[0];
            String akhir = j.ruteStasiun[j.ruteStasiun.length - 1];
            System.out.println((i + 1) + ". [" + j.idJadwal + "] " + j.formatMenitKeJam(j.jamBerangkatMenit)
                    + " | " + j.parentKereta.namaKereta + " (" + j.parentKereta.tipeKereta + ")"
                    + " | " + awal + " -> " + akhir
                    + " | Rp" + j.hargaTiket + " | Stok: " + j.stokTiket);
        }
    }

    // I.S. Seluruh parameter terdefinisi dan currentUser sudah login.
    // F.S. Menjalankan alur pemesanan tiket ala KAI dari pemilihan tipe hingga review/pembayaran.
    private static void menuCariDanPesan(Scanner sc, GraphStasiun graph, MLLKeretaJadwal mllKereta,
                                         BSTJadwal bstJadwal, MLLPemesanan mllPesan,
                                         ScheduleService scheduleService, BookingService bookingService,
                                         UserNode currentUser) {
        System.out.println("\n--- 1. PILIH TIPE LAYANAN ---");
        System.out.println("1. Kereta Lokal Jawa Timur");
        System.out.println("2. Kereta Antarkota");
        System.out.print("Pilih (1/2): ");
        String pilihTipe = sc.nextLine().trim();
        String tipe = pilihTipe.equals("1") ? "Lokal Jatim" : "Antarkota";

        System.out.println("\nDaftar Stasiun untuk layanan " + tipe + ":");
        StasiunNode[] daftarSt = scheduleService.getStasiunByTipe(graph, mllKereta, tipe);
        for (int i = 0; i < daftarSt.length; i++) {
            System.out.print("[" + daftarSt[i].kodeStasiun + "] " + daftarSt[i].namaStasiun);
            if ((i + 1) % 3 == 0 || i == daftarSt.length - 1) {
                System.out.println();
            } else {
                System.out.print("  |  ");
            }
        }

        System.out.println("\n--- 2. DETAIL PERJALANAN ---");
        System.out.print("Kode Stasiun Keberangkatan (misal SGU): ");
        String asal = sc.nextLine().trim().toUpperCase();
        System.out.print("Kode Stasiun Tujuan (misal TA / YK): ");
        String tujuan = sc.nextLine().trim().toUpperCase();
        System.out.print("Tanggal Berangkat (YYYY-MM-DD, misal 2026-12-12): ");
        String tanggal = sc.nextLine().trim();
        System.out.print("Jumlah Penumpang: ");
        int jml = Integer.parseInt(sc.nextLine().trim());

        JadwalNode[] hasil = scheduleService.cariJadwalByRute(bstJadwal, graph, tipe, asal, tujuan, jml);
        System.out.println("\n--- 3. HASIL PENCARIAN JADWAL (" + asal + " -> " + tujuan + " | " + tanggal + ") ---");
        if (hasil.length == 0) {
            System.out.println("Tidak ditemukan jadwal kereta untuk rute tersebut.");
        } else {
            for (int i = 0; i < hasil.length; i++) {
                JadwalNode j = hasil[i];
                int[] detail = scheduleService.hitungDetailPerjalanan(graph, j, asal, tujuan);
                String status = scheduleService.isStokTersedia(j, jml) ? "Tersedia (Stok: " + j.stokTiket + ")" : "Habis";
                System.out.println((i + 1) + ". " + j.parentKereta.namaKereta + " [" + j.idJadwal + "]"
                        + " | " + j.formatMenitKeJam(detail[0]) + " -> " + j.formatMenitKeJam(detail[1])
                        + " (" + scheduleService.formatDurasi(detail[2]) + ", " + detail[3] + " km)"
                        + " | Rp" + j.hargaTiket + " | " + status);
            }

            System.out.print("\nPilih nomor jadwal untuk dipesan (0 untuk batal): ");
            int pilihIdx = Integer.parseInt(sc.nextLine().trim());
            if (pilihIdx >= 1 && pilihIdx <= hasil.length) {
                JadwalNode dipilih = hasil[pilihIdx - 1];
                if (!scheduleService.isStokTersedia(dipilih, jml)) {
                    System.out.println("Maaf, stok tiket tidak mencukupi.");
                } else {
                    System.out.println("\n--- 4. FORM DATA PENUMPANG (" + jml + " Orang) ---");
                    String[][] dataPenumpang = new String[jml][3];
                    for (int i = 0; i < jml; i++) {
                        System.out.println("Penumpang #" + (i + 1) + ":");
                        System.out.print("  Nama Lengkap : ");
                        dataPenumpang[i][0] = sc.nextLine();
                        System.out.print("  NIK          : ");
                        dataPenumpang[i][1] = sc.nextLine();
                        System.out.print("  No. Telepon  : ");
                        dataPenumpang[i][2] = sc.nextLine();
                    }

                    PesananNode pesanan = bookingService.buatPesanan(
                            mllPesan, currentUser, dipilih, tanggal, asal, tujuan, dataPenumpang);
                    if (pesanan != null) {
                        System.out.println("\n--- 5. REVIEW PEMESANAN (Stok ditahan, sisa stok: " + dipilih.stokTiket + ") ---");
                        cetakDetailPesanan(pesanan);
                        prosesReviewAksi(sc, mllPesan, bookingService, pesanan);
                    } else {
                        System.out.println("Gagal membuat pesanan. Pastikan semua data penumpang terisi.");
                    }
                }
            }
        }
    }

    // I.S. Objek pesanan baru dibuat dengan status BELUM_BAYAR.
    // F.S. Menangani aksi user pada halaman Review (Bayar Sekarang, Cancel Booking, atau Simpan di Keranjang).
    private static void prosesReviewAksi(Scanner sc, MLLPemesanan mllPesan,
                                         BookingService bookingService, PesananNode pesanan) {
        System.out.println("Aksi: [1] Bayar Sekarang  |  [2] Cancel Booking  |  [3] Bayar Nanti (Keranjang)");
        System.out.print("Pilih aksi: ");
        String aksi = sc.nextLine().trim();

        if (aksi.equals("1")) {
            boolean selesaiBayar = false;
            while (!selesaiBayar) {
                System.out.print("Masukkan nominal uang pembayaran (Total Rp" + pesanan.totalHarga + ", ketik 0 batal): Rp");
                int uang = Integer.parseInt(sc.nextLine().trim());
                if (uang == 0) {
                    selesaiBayar = true;
                    System.out.println("Pembayaran ditunda. Pesanan tersimpan di menu Keranjang.");
                } else {
                    int kembalian = bookingService.prosesBayar(mllPesan, pesanan.kodeBooking, uang);
                    if (kembalian == -2) {
                        System.out.println("Uang kurang Rp" + (pesanan.totalHarga - uang) + "! Silakan input ulang.");
                    } else if (kembalian >= 0) {
                        selesaiBayar = true;
                        System.out.println("\n=== PEMBAYARAN BERHASIL (E-TICKET TERBIT) ===");
                        System.out.println("Kembalian: Rp" + kembalian);
                        cetakDetailPesanan(pesanan);
                    } else {
                        selesaiBayar = true;
                        System.out.println("Transaksi tidak valid.");
                    }
                }
            }
        } else if (aksi.equals("2")) {
            boolean batal = bookingService.cancelBooking(mllPesan, pesanan.kodeBooking);
            if (batal) {
                System.out.println("Booking dibatalkan. Stok dikembalikan ke jadwal.");
            }
        } else {
            System.out.println("Pesanan disimpan di Keranjang (status BELUM_BAYAR).");
        }
    }

    // I.S. currentUser sudah login.
    // F.S. Menampilkan daftar pesanan BELUM_BAYAR milik user dan memproses aksi Bayar atau Cancel Booking.
    private static void menuKeranjang(Scanner sc, MLLPemesanan mllPesan,
                                      BookingService bookingService, UserNode currentUser) {
        System.out.println("\n--- KERANJANG / PESANAN BELUM DIBAYAR ---");
        PesananNode[] keranjang = bookingService.getPesananBelumBayar(mllPesan, currentUser);
        if (keranjang.length == 0) {
            System.out.println("Keranjang kosong.");
        } else {
            for (int i = 0; i < keranjang.length; i++) {
                PesananNode p = keranjang[i];
                System.out.println((i + 1) + ". [" + p.kodeBooking + "] " + p.jadwal.parentKereta.namaKereta
                        + " | " + p.stasiunNaik + " -> " + p.stasiunTurun
                        + " | Tgl: " + p.tanggalBerangkat + " | " + p.jumlahTiket + " tiket | Total: Rp" + p.totalHarga);
            }
            System.out.print("Pilih nomor pesanan untuk dibayar/dibatalkan (0 kembali): ");
            int pilih = Integer.parseInt(sc.nextLine().trim());
            if (pilih >= 1 && pilih <= keranjang.length) {
                prosesReviewAksi(sc, mllPesan, bookingService, keranjang[pilih - 1]);
            }
        }
    }

    // I.S. currentUser dan tanggalHariIni terdefinisi.
    // F.S. Menampilkan tiket aktif (LUNAS & tanggal >= hari ini) sesuai filter tipe kereta.
    private static void menuTiketSaya(Scanner sc, MLLPemesanan mllPesan, BookingService bookingService,
                                      UserNode currentUser, String tanggalHariIni) {
        System.out.println("\n--- TIKET SAYA (AKTIF >= " + tanggalHariIni + ") ---");
        System.out.println("Filter: [1] Semua  |  [2] Lokal Jatim  |  [3] Antarkota");
        System.out.print("Pilih filter: ");
        String f = sc.nextLine().trim();
        String filterTipe = "Semua";
        if (f.equals("2")) {
            filterTipe = "Lokal Jatim";
        } else if (f.equals("3")) {
            filterTipe = "Antarkota";
        }

        PesananNode[] aktif = bookingService.getTiketAktif(mllPesan, currentUser, tanggalHariIni, filterTipe);
        if (aktif.length == 0) {
            System.out.println("Tidak ada tiket aktif untuk filter '" + filterTipe + "'.");
        } else {
            for (int i = 0; i < aktif.length; i++) {
                cetakDetailPesanan(aktif[i]);
            }
        }
    }

    // I.S. currentUser terdefinisi.
    // F.S. Menampilkan seluruh riwayat pembelian tiket LUNAS milik user (termasuk yang sudah lewat).
    private static void menuRiwayat(MLLPemesanan mllPesan, BookingService bookingService, UserNode currentUser) {
        System.out.println("\n--- RIWAYAT PEMBELIAN TIKET ---");
        PesananNode[] riwayat = bookingService.getRiwayatTiket(mllPesan, currentUser);
        if (riwayat.length == 0) {
            System.out.println("Belum ada riwayat pembelian tiket.");
        } else {
            for (int i = 0; i < riwayat.length; i++) {
                cetakDetailPesanan(riwayat[i]);
            }
        }
    }

    // I.S. graph, mllKereta, mllPesan, dan statistikService terdefinisi.
    // F.S. Menampilkan kereta dengan jumlah jadwal terbanyak dan ranking stasiun tujuan terpopuler.
    private static void menuStatistik(GraphStasiun graph, MLLKeretaJadwal mllKereta,
                                      MLLPemesanan mllPesan, StatistikService statistikService) {
        System.out.println("\n--- STATISTIK OPERASIONAL KAI ---");
        KeretaNode terpadat = statistikService.keretaJadwalTerbanyak(mllKereta);
        if (terpadat != null) {
            int jmlJadwal = mllKereta.hitungJadwalPerKereta(terpadat.kodeKereta);
            System.out.println("Kereta Jadwal Terbanyak: " + terpadat.namaKereta
                    + " (" + terpadat.tipeKereta + ") - " + jmlJadwal + " jadwal/hari");
        }

        System.out.println("\nRanking Stasiun Tujuan Terpopuler (Tiket LUNAS):");
        String[][] ranking = statistikService.getRankingTujuan(mllPesan, graph);
        if (ranking.length == 0) {
            System.out.println("- Belum ada tiket terjual.");
        } else {
            for (int i = 0; i < ranking.length; i++) {
                System.out.println((i + 1) + ". [" + ranking[i][0] + "] " + ranking[i][1]
                        + " -> " + ranking[i][2] + " tiket terjual");
            }
        }
    }

    // I.S. Objek pesanan terdefinisi (tidak null).
    // F.S. Mencetak informasi lengkap tiket beserta daftar seluruh penumpang ke konsol.
    private static void cetakDetailPesanan(PesananNode p) {
        System.out.println("---------------------------------------------------");
        System.out.println("Kode Booking : " + p.kodeBooking + " [" + p.statusBayar + "]");
        System.out.println("Kereta       : " + p.jadwal.parentKereta.namaKereta
                + " (" + p.jadwal.parentKereta.tipeKereta + ")");
        System.out.println("Rute & Tgl   : " + p.stasiunNaik + " -> " + p.stasiunTurun + " | " + p.tanggalBerangkat);
        System.out.println("Total Harga  : Rp" + p.totalHarga + " (" + p.jumlahTiket + " tiket)");
        if (p.statusBayar.equals("LUNAS")) {
            System.out.println("Dibayar      : Rp" + p.uangDibayar + " | Kembalian: Rp" + p.kembalian);
        }
        System.out.println("Penumpang    :");
        PenumpangNode pen = p.firstPenumpang;
        int no = 1;
        while (pen != null) {
            System.out.println("   " + no + ". " + pen.namaPenumpang + " | NIK: " + pen.nik + " | Telp: " + pen.noTelp);
            pen = pen.next;
            no++;
        }
        System.out.println("---------------------------------------------------");
    }
}
