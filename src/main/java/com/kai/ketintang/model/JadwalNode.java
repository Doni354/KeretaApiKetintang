/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.model;

/**
 *
 * @author Doni354
 */
public class JadwalNode {
    public String idJadwal;
    public KeretaNode parentKereta;
    public String[] ruteStasiun;
    public int jamBerangkatMenit; // Format menit sejak 00:00 (misal 08:10 = 490)
    public int hargaTiket;
    public int stokTiket;
    public JadwalNode next;

    // I.S. Seluruh parameter jadwal terdefinisi dengan jamBerangkatMenit valid.
    // F.S. Objek JadwalNode terbentuk dengan parentKereta dan next bernilai null.
    public JadwalNode(String idJadwal, String[] ruteStasiun, int jamBerangkatMenit, int hargaTiket, int stokTiket) {
        this.idJadwal = idJadwal;
        this.parentKereta = null;
        this.ruteStasiun = ruteStasiun;
        this.jamBerangkatMenit = jamBerangkatMenit;
        this.hargaTiket = hargaTiket;
        this.stokTiket = stokTiket;
        this.next = null;
    }

    // I.S. Parameter totalMenit bernilai >= 0.
    // F.S. Mengembalikan string format jam "HH:MM" (modulo 24 jam).
    public String formatMenitKeJam(int totalMenit) {
        int menitNormal = totalMenit % 1440;
        int jam = menitNormal / 60;
        int menit = menitNormal % 60;
        String strJam = (jam < 10) ? ("0" + jam) : String.valueOf(jam);
        String strMenit = (menit < 10) ? ("0" + menit) : String.valueOf(menit);
        return strJam + ":" + strMenit;
    }
}
