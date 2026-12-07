/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.model;

/**
 *
 * @author Doni354
 */
public class KeretaNode {
    public String kodeKereta;
    public String namaKereta;
    public String tipeKereta; // "Lokal Jatim" atau "Antarkota"
    public JadwalNode firstJadwal;
    public KeretaNode next;

    // I.S. Parameter kodeKereta, namaKereta, dan tipeKereta terdefinisi.
    // F.S. Objek KeretaNode terbentuk dengan firstJadwal dan next bernilai null.
    public KeretaNode(String kodeKereta, String namaKereta, String tipeKereta) {
        this.kodeKereta = kodeKereta;
        this.namaKereta = namaKereta;
        this.tipeKereta = tipeKereta;
        this.firstJadwal = null;
        this.next = null;
    }
}
