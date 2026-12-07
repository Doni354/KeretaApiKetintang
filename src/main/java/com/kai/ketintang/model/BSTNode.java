/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.model;

/**
 *
 * @author Doni354
 */
public class BSTNode {
    public int keyJamMenit;
    public JadwalNode dataJadwal;
    public BSTNode left;
    public BSTNode right;

    // I.S. Parameter dataJadwal terdefinisi (tidak null).
    // F.S. Objek BSTNode terbentuk dengan keyJamMenit diambil dari dataJadwal, left dan right null.
    public BSTNode(JadwalNode dataJadwal) {
        this.keyJamMenit = dataJadwal.jamBerangkatMenit;
        this.dataJadwal = dataJadwal;
        this.left = null;
        this.right = null;
    }
}
