/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.model;

/**
 *
 * @author Doni354
 */
public class EdgeNode {
    public StasiunNode tujuan;
    public double jarakKm;
    public int estimasiMenit;
    public EdgeNode next;

    // I.S. Parameter tujuan, jarakKm, dan estimasiMenit terdefinisi.
    // F.S. Objek EdgeNode terbentuk dengan pointer next bernilai null.
    public EdgeNode(StasiunNode tujuan, double jarakKm, int estimasiMenit) {
        this.tujuan = tujuan;
        this.jarakKm = jarakKm;
        this.estimasiMenit = estimasiMenit;
        this.next = null;
    }
}
