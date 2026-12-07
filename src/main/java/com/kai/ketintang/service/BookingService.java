/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.service;

import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.UserNode;

/**
 *
 * @author Doni354
 */
public class BookingService {
    // I.S. Objek mllPesan, user, jadwal, tanggalBerangkat ("YYYY-MM-DD"), asal, tujuan, dan
    //      dataPenumpang (array Nx3 berisi {nama, nik, noTelp}) terdefinisi.
    // F.S. Jika stok mencukupi dan data valid, stokTiket pada jadwal langsung dikurangi (stock hold),
    //      node PesananNode berstatus "BELUM_BAYAR" beserta linked list PenumpangNode dimasukkan ke MLL-02,
    //      dan mengembalikan objek PesananNode tersebut (null jika gagal).
    public PesananNode buatPesanan(MLLPemesanan mllPesan, UserNode user, JadwalNode jadwal,
                                   String tanggalBerangkat, String asal, String tujuan,
                                   String[][] dataPenumpang) {
        PesananNode pesananBaru = null;
        if (mllPesan != null && user != null && jadwal != null && dataPenumpang != null
                && dataPenumpang.length > 0) {
            int jumlahTiket = dataPenumpang.length;
            if (jadwal.stokTiket >= jumlahTiket && validasiDataPenumpang(dataPenumpang)) {
                // 1. Tahan stok tiket agar tidak direbut pengguna lain
                jadwal.stokTiket = jadwal.stokTiket - jumlahTiket;

                // 2. Buat node pesanan (relasi MLL-02)
                String kodeBooking = generateKodeBooking(mllPesan);
                int totalHarga = jadwal.hargaTiket * jumlahTiket;
                pesananBaru = new PesananNode(kodeBooking, user, jadwal, tanggalBerangkat,
                        asal, tujuan, jumlahTiket, totalHarga);

                // 3. Masukkan seluruh data penumpang ke linked list PenumpangNode
                for (int i = 0; i < dataPenumpang.length; i++) {
                    pesananBaru.tambahPenumpang(
                            dataPenumpang[i][0].trim(),
                            dataPenumpang[i][1].trim(),
                            dataPenumpang[i][2].trim()
                    );
                }

                // 4. Simpan ke MLL-02 (insertLast)
                mllPesan.insertLastPesanan(pesananBaru);
            }
        }
        return pesananBaru;
    }

    // I.S. Array 2D dataPenumpang (Nx3) terdefinisi.
    // F.S. Mengembalikan true jika seluruh baris memiliki nama, NIK, dan noTelp tidak kosong.
    public boolean validasiDataPenumpang(String[][] dataPenumpang) {
        boolean valid = (dataPenumpang != null && dataPenumpang.length > 0);
        int i = 0;
        while (valid && i < dataPenumpang.length) {
            if (dataPenumpang[i] == null || dataPenumpang[i].length < 3
                    || dataPenumpang[i][0] == null || dataPenumpang[i][0].trim().isEmpty()
                    || dataPenumpang[i][1] == null || dataPenumpang[i][1].trim().isEmpty()
                    || dataPenumpang[i][2] == null || dataPenumpang[i][2].trim().isEmpty()) {
                valid = false;
            } else {
                i++;
            }
        }
        return valid;
    }

    // I.S. Objek mllPesan dan kodeBooking terdefinisi.
    // F.S. Jika pesanan ditemukan dan masih berstatus "BELUM_BAYAR", stok dikembalikan ke JadwalNode
    //      dan pesanan dihapus dari MLL-02. Mengembalikan true jika berhasil dibatalkan.
    public boolean cancelBooking(MLLPemesanan mllPesan, String kodeBooking) {
        boolean berhasil = false;
        if (mllPesan != null && kodeBooking != null) {
            PesananNode target = mllPesan.cariPesanan(kodeBooking.trim());
            if (target != null && target.statusBayar.equals("BELUM_BAYAR")) {
                if (target.jadwal != null) {
                    target.jadwal.stokTiket = target.jadwal.stokTiket + target.jumlahTiket;
                }
                berhasil = mllPesan.hapusPesanan(target.kodeBooking);
            }
        }
        return berhasil;
    }

    // I.S. Objek mllPesan, kodeBooking, dan uangInput terdefinisi.
    // F.S. Memproses pembayaran manual:
    //      - Mengembalikan -1 jika pesanan tidak ditemukan atau sudah berstatus LUNAS.
    //      - Mengembalikan -2 jika uangInput < totalHarga (pembayaran ditolak).
    //      - Mengembalikan nilai kembalian (>= 0) jika berhasil, serta mengubah status menjadi "LUNAS".
    public int prosesBayar(MLLPemesanan mllPesan, String kodeBooking, int uangInput) {
        int hasil = -1;
        if (mllPesan != null && kodeBooking != null) {
            PesananNode target = mllPesan.cariPesanan(kodeBooking.trim());
            if (target != null && target.statusBayar.equals("BELUM_BAYAR")) {
                if (uangInput < target.totalHarga) {
                    hasil = -2;
                } else {
                    int kembalian = uangInput - target.totalHarga;
                    target.uangDibayar = uangInput;
                    target.kembalian = kembalian;
                    target.statusBayar = "LUNAS";
                    hasil = kembalian;
                }
            }
        }
        return hasil;
    }

    // I.S. Objek mllPesan dan user terdefinisi.
    // F.S. Mengembalikan array PesananNode milik user yang masih berstatus "BELUM_BAYAR" (Keranjang).
    public PesananNode[] getPesananBelumBayar(MLLPemesanan mllPesan, UserNode user) {
        PesananNode[] semuaUser = mllPesan.getPesananByUser(user);
        PesananNode[] sementara = new PesananNode[semuaUser.length];
        int count = 0;

        for (int i = 0; i < semuaUser.length; i++) {
            if (semuaUser[i].statusBayar.equals("BELUM_BAYAR")) {
                sementara[count] = semuaUser[i];
                count++;
            }
        }

        PesananNode[] hasil = new PesananNode[count];
        for (int i = 0; i < count; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    // I.S. mllPesan, user, tglHariIni ("YYYY-MM-DD"), dan filterTipe ("Semua"/"Lokal Jatim"/"Antarkota") terdefinisi.
    // F.S. Mengembalikan array PesananNode berstatus "LUNAS" milik user yang tanggalBerangkat >= tglHariIni
    //      serta sesuai filterTipe (tiket H+1 otomatis tidak masuk sini).
    public PesananNode[] getTiketAktif(MLLPemesanan mllPesan, UserNode user,
                                       String tglHariIni, String filterTipe) {
        PesananNode[] semuaUser = mllPesan.getPesananByUser(user);
        PesananNode[] sementara = new PesananNode[semuaUser.length];
        int count = 0;

        for (int i = 0; i < semuaUser.length; i++) {
            PesananNode p = semuaUser[i];
            boolean isLunas = p.statusBayar.equals("LUNAS");
            boolean masihAktif = (p.tanggalBerangkat.compareTo(tglHariIni) >= 0);
            boolean tipeCocok = (filterTipe == null || filterTipe.isEmpty()
                    || filterTipe.equalsIgnoreCase("Semua")
                    || (p.jadwal != null && p.jadwal.parentKereta != null
                        && p.jadwal.parentKereta.tipeKereta.equalsIgnoreCase(filterTipe)));

            if (isLunas && masihAktif && tipeCocok) {
                sementara[count] = p;
                count++;
            }
        }

        PesananNode[] hasil = new PesananNode[count];
        for (int i = 0; i < count; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    // I.S. Objek mllPesan dan user terdefinisi.
    // F.S. Mengembalikan seluruh pesanan berstatus "LUNAS" milik user (termasuk yang sudah lewat H+1).
    public PesananNode[] getRiwayatTiket(MLLPemesanan mllPesan, UserNode user) {
        PesananNode[] semuaUser = mllPesan.getPesananByUser(user);
        PesananNode[] sementara = new PesananNode[semuaUser.length];
        int count = 0;

        for (int i = 0; i < semuaUser.length; i++) {
            if (semuaUser[i].statusBayar.equals("LUNAS")) {
                sementara[count] = semuaUser[i];
                count++;
            }
        }

        PesananNode[] hasil = new PesananNode[count];
        for (int i = 0; i < count; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    // I.S. Objek mllPesan terdefinisi.
    // F.S. Menghasilkan kode booking unik berformat "KAI-XXXX" tanpa menggunakan variabel global.
    private String generateKodeBooking(MLLPemesanan mllPesan) {
        int nomor = mllPesan.hitungTotalPesanan() + 1;
        String kandidat = formatKodeBooking(nomor);
        boolean unik = false;
        while (!unik) {
            if (mllPesan.cariPesanan(kandidat) == null) {
                unik = true;
            } else {
                nomor++;
                kandidat = formatKodeBooking(nomor);
            }
        }
        return kandidat;
    }

    // I.S. Parameter nomor >= 1.
    // F.S. Mengembalikan kode booking berformat "KAI-0001", "KAI-0012", dst.
    private String formatKodeBooking(int nomor) {
        String hasil;
        if (nomor < 10) {
            hasil = "KAI-000" + nomor;
        } else if (nomor < 100) {
            hasil = "KAI-00" + nomor;
        } else if (nomor < 1000) {
            hasil = "KAI-0" + nomor;
        } else {
            hasil = "KAI-" + nomor;
        }
        return hasil;
    }
}
