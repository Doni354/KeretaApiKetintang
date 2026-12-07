/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.model;

/**
 *
 * @author Doni354
 */
public class PesananNode {
    public String kodeBooking;
    public UserNode user;
    public JadwalNode jadwal;
    public String tanggalBerangkat; // Format YYYY-MM-DD (memudahkan perbandingan tanggal)
    public String stasiunNaik;
    public String stasiunTurun;
    public int jumlahTiket;
    public PenumpangNode firstPenumpang;
    public int totalHarga;
    public int uangDibayar;
    public int kembalian;
    public String statusBayar; // "BELUM_BAYAR" atau "LUNAS"
    public PesananNode next;

    // I.S. Seluruh parameter data pesanan awal terdefinisi.
    // F.S. Objek PesananNode terbentuk dengan statusBayar "BELUM_BAYAR", uangDibayar 0, dan firstPenumpang null.
    public PesananNode(String kodeBooking, UserNode user, JadwalNode jadwal,
                       String tanggalBerangkat, String stasiunNaik, String stasiunTurun,
                       int jumlahTiket, int totalHarga) {
        this.kodeBooking = kodeBooking;
        this.user = user;
        this.jadwal = jadwal;
        this.tanggalBerangkat = tanggalBerangkat;
        this.stasiunNaik = stasiunNaik;
        this.stasiunTurun = stasiunTurun;
        this.jumlahTiket = jumlahTiket;
        this.firstPenumpang = null;
        this.totalHarga = totalHarga;
        this.uangDibayar = 0;
        this.kembalian = 0;
        this.statusBayar = "BELUM_BAYAR";
        this.next = null;
    }

    // I.S. firstPenumpang terdefinisi (mungkin kosong), data penumpang baru siap ditambahkan.
    // F.S. Node PenumpangNode baru ditambahkan di akhir list firstPenumpang (insertLast).
    public void tambahPenumpang(String nama, String nik, String noTelp) {
        PenumpangNode baru = new PenumpangNode(nama, nik, noTelp);
        if (this.firstPenumpang == null) {
            this.firstPenumpang = baru;
        } else {
            PenumpangNode curr = this.firstPenumpang;
            while (curr.next != null) {
                curr = curr.next;
            }
            curr.next = baru;
        }
    }
}
