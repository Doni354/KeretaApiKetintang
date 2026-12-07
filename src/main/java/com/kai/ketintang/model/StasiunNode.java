/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.model;

/**
 *
 * @author Doni354
 */
public class StasiunNode {
    public String kodeStasiun;
    public String namaStasiun;
    public String kota;
    public EdgeNode firstEdge;
    public StasiunNode next;

    // I.S. Parameter kodeStasiun, namaStasiun, dan kota terdefinisi.
    // F.S. Objek StasiunNode terbentuk dengan firstEdge dan next bernilai null.
    public StasiunNode(String kodeStasiun, String namaStasiun, String kota) {
        this.kodeStasiun = kodeStasiun;
        this.namaStasiun = namaStasiun;
        this.kota = kota;
        this.firstEdge = null;
        this.next = null;
    }
}
