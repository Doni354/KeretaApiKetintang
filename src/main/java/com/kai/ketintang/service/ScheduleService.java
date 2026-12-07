/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.service;

import com.kai.ketintang.datastructure.BSTJadwal;
import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLKeretaJadwal;
import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.model.KeretaNode;
import com.kai.ketintang.model.StasiunNode;

/**
 *
 * @author Doni354
 */
public class ScheduleService {
    // I.S. Objek bst terdefinisi (mungkin kosong).
    // F.S. Mengembalikan seluruh jadwal kereta yang otomatis terurut berdasarkan jam (In-Order BST).
    public JadwalNode[] getSemuaJadwal(BSTJadwal bst) {
        JadwalNode[] hasil = new JadwalNode[0];
        if (bst != null) {
            hasil = bst.inOrderAll();
        }
        return hasil;
    }

    // I.S. Objek bst, graph, tipe ("Lokal Jatim"/"Antarkota"), asal, tujuan, dan jmlPenumpang terdefinisi.
    // F.S. Mengembalikan array JadwalNode yang sesuai tipe & melewati rute asal -> tujuan di Graph,
    //      terurut berdasarkan jam keberangkatan (via BST In-Order).
    //      Catatan: jadwal dengan stok < jmlPenumpang tetap dikembalikan agar GUI bisa menampilkan status "Habis".
    public JadwalNode[] cariJadwalByRute(BSTJadwal bst, GraphStasiun graph, String tipe,
                                         String asal, String tujuan, int jmlPenumpang) {
        JadwalNode[] hasil = new JadwalNode[0];
        if (bst != null && graph != null && asal != null && tujuan != null
                && !asal.equalsIgnoreCase(tujuan) && jmlPenumpang > 0) {
            hasil = bst.inOrderFilterRute(tipe, asal.trim(), tujuan.trim(), graph);
        }
        return hasil;
    }

    // I.S. Objek graph, jadwal, kode asal, dan kode tujuan terdefinisi.
    // F.S. Mengembalikan int[4] = {jamBerangkatDiAsalMenit, jamTibaDiTujuanMenit, durasiMenit, jarakKm}
    //      atau null jika rute tidak valid.
    public int[] hitungDetailPerjalanan(GraphStasiun graph, JadwalNode jadwal, String asal, String tujuan) {
        int[] detail = null;
        if (graph != null && jadwal != null) {
            int[] estimasi = graph.hitungEstimasiRute(jadwal.ruteStasiun, asal, tujuan);
            if (estimasi != null) {
                detail = new int[4];
                detail[0] = jadwal.jamBerangkatMenit + estimasi[0]; // Jam berangkat dari stasiun asal
                detail[1] = detail[0] + estimasi[1];                // Estimasi jam tiba di stasiun tujuan
                detail[2] = estimasi[1];                            // Durasi perjalanan (menit)
                detail[3] = estimasi[2];                            // Total jarak (km)
            }
        }
        return detail;
    }

    // I.S. Objek jadwal dan jumlahPenumpang terdefinisi.
    // F.S. Mengembalikan true jika stokTiket mencukupi jumlahPenumpang, false jika habis/kurang.
    public boolean isStokTersedia(JadwalNode jadwal, int jumlahPenumpang) {
        boolean tersedia = false;
        if (jadwal != null && jumlahPenumpang > 0 && jadwal.stokTiket >= jumlahPenumpang) {
            tersedia = true;
        }
        return tersedia;
    }

    // I.S. Parameter durasiMenit >= 0.
    // F.S. Mengembalikan teks format durasi seperti "3j 45m" atau "55m".
    public String formatDurasi(int durasiMenit) {
        int jam = durasiMenit / 60;
        int menit = durasiMenit % 60;
        String hasil;
        if (jam > 0) {
            hasil = jam + "j " + menit + "m";
        } else {
            hasil = menit + "m";
        }
        return hasil;
    }

    // I.S. Objek graph, mllKereta, dan tipeKereta ("Lokal Jatim" / "Antarkota") terdefinisi.
    // F.S. Mengembalikan array StasiunNode yang dilalui oleh kereta bertipe tersebut
    //      (berguna untuk mengisi dropdown stasiun di SearchSchedulePanel).
    public StasiunNode[] getStasiunByTipe(GraphStasiun graph, MLLKeretaJadwal mllKereta, String tipeKereta) {
        StasiunNode[] semua = graph.getSemuaStasiun();
        StasiunNode[] sementara = new StasiunNode[semua.length];
        int count = 0;

        for (int i = 0; i < semua.length; i++) {
            StasiunNode st = semua[i];
            if (isStasiunDilaluiTipe(mllKereta, st.kodeStasiun, tipeKereta)) {
                sementara[count] = st;
                count++;
            }
        }

        StasiunNode[] hasil = new StasiunNode[count];
        for (int i = 0; i < count; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    // I.S. mllKereta, kodeStasiun, dan tipeKereta terdefinisi.
    // F.S. Mengembalikan true jika ada minimal satu jadwal bertipe tipeKereta yang melewati kodeStasiun.
    private boolean isStasiunDilaluiTipe(MLLKeretaJadwal mllKereta, String kodeStasiun, String tipeKereta) {
        boolean dilalui = false;
        KeretaNode k = mllKereta.firstKereta;
        while (k != null && !dilalui) {
            boolean tipeCocok = (tipeKereta == null || tipeKereta.isEmpty()
                    || tipeKereta.equalsIgnoreCase("Semua")
                    || k.tipeKereta.equalsIgnoreCase(tipeKereta));
            if (tipeCocok) {
                JadwalNode j = k.firstJadwal;
                while (j != null && !dilalui) {
                    int idx = 0;
                    while (idx < j.ruteStasiun.length && !dilalui) {
                        if (j.ruteStasiun[idx].equalsIgnoreCase(kodeStasiun)) {
                            dilalui = true;
                        } else {
                            idx++;
                        }
                    }
                    if (!dilalui) {
                        j = j.next;
                    }
                }
            }
            if (!dilalui) {
                k = k.next;
            }
        }
        return dilalui;
    }
}
