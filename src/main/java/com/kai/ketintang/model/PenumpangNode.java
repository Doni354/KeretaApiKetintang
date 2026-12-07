/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.model;

/**
 *
 * @author Doni354
 */
public class PenumpangNode {
    public String namaPenumpang;
    public String nik;
    public String noTelp;
    public PenumpangNode next;

    // I.S. Parameter namaPenumpang, nik, dan noTelp terdefinisi.
    // F.S. Objek PenumpangNode terbentuk dengan pointer next bernilai null.
    public PenumpangNode(String namaPenumpang, String nik, String noTelp) {
        this.namaPenumpang = namaPenumpang;
        this.nik = nik;
        this.noTelp = noTelp;
        this.next = null;
    }
}
