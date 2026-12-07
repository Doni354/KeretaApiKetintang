/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.service;

import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLKeretaJadwal;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.model.KeretaNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.StasiunNode;

/**
 *
 * @author Doni354
 */
public class StatistikService {
    // I.S. Objek mllKereta terdefinisi (mungkin kosong).
    // F.S. Mengembalikan pointer KeretaNode yang memiliki jumlah jadwal keberangkatan (child) terbanyak,
    //      atau null jika MLL kosong.
    public KeretaNode keretaJadwalTerbanyak(MLLKeretaJadwal mllKereta) {
        KeretaNode terbanyak = null;
        int maxJadwal = -1;
        if (mllKereta != null) {
            KeretaNode curr = mllKereta.firstKereta;
            while (curr != null) {
                int jumlah = mllKereta.hitungJadwalPerKereta(curr.kodeKereta);
                if (jumlah > maxJadwal) {
                    maxJadwal = jumlah;
                    terbanyak = curr;
                }
                curr = curr.next;
            }
        }
        return terbanyak;
    }

    // I.S. Objek mllPesan terdefinisi (mungkin kosong).
    // F.S. Mengembalikan kode stasiun tujuan dengan total tiket terjual (status LUNAS) terbanyak,
    //      atau "-" jika belum ada transaksi LUNAS.
    public String tujuanTerpopuler(MLLPemesanan mllPesan) {
        String[][] ranking = getRankingTujuan(mllPesan, null);
        String hasil = "-";
        if (ranking.length > 0) {
            hasil = ranking[0][0];
        }
        return hasil;
    }

    // I.S. Objek mllPesan terdefinisi; objek graph boleh null (jika tidak null, nama stasiun ikut diisi).
    // F.S. Mengembalikan array 2D String[N][3] berisi {kodeStasiun, namaStasiun, totalTiketTerjual}
    //      yang sudah diurutkan menurun (descending) untuk ditampilkan di tabel StatistikPanel.
    public String[][] getRankingTujuan(MLLPemesanan mllPesan, GraphStasiun graph) {
        PesananNode[] semua = mllPesan.getSemuaPesanan();
        String[] kodeUnik = new String[semua.length];
        int[] totalTiket = new int[semua.length];
        int jumlahUnik = 0;

        // 1. Agregasi total tiket per stasiun tujuan untuk pesanan berstatus LUNAS
        for (int i = 0; i < semua.length; i++) {
            PesananNode p = semua[i];
            if (p.statusBayar.equals("LUNAS")) {
                int pos = -1;
                int j = 0;
                while (j < jumlahUnik && pos == -1) {
                    if (kodeUnik[j].equalsIgnoreCase(p.stasiunTurun)) {
                        pos = j;
                    } else {
                        j++;
                    }
                }
                if (pos == -1) {
                    kodeUnik[jumlahUnik] = p.stasiunTurun;
                    totalTiket[jumlahUnik] = p.jumlahTiket;
                    jumlahUnik++;
                } else {
                    totalTiket[pos] = totalTiket[pos] + p.jumlahTiket;
                }
            }
        }

        // 2. Urutkan menurun (Selection Sort) berdasarkan totalTiket
        for (int i = 0; i < jumlahUnik - 1; i++) {
            int maxIdx = i;
            for (int j = i + 1; j < jumlahUnik; j++) {
                if (totalTiket[j] > totalTiket[maxIdx]) {
                    maxIdx = j;
                }
            }
            if (maxIdx != i) {
                int tempT = totalTiket[i];
                totalTiket[i] = totalTiket[maxIdx];
                totalTiket[maxIdx] = tempT;

                String tempK = kodeUnik[i];
                kodeUnik[i] = kodeUnik[maxIdx];
                kodeUnik[maxIdx] = tempK;
            }
        }

        // 3. Bentuk output tabel String[jumlahUnik][3]
        String[][] hasil = new String[jumlahUnik][3];
        for (int i = 0; i < jumlahUnik; i++) {
            String namaStasiun = kodeUnik[i];
            if (graph != null) {
                StasiunNode st = graph.cariStasiun(kodeUnik[i]);
                if (st != null) {
                    namaStasiun = st.namaStasiun;
                }
            }
            hasil[i][0] = kodeUnik[i];
            hasil[i][1] = namaStasiun;
            hasil[i][2] = String.valueOf(totalTiket[i]);
        }
        return hasil;
    }
}
