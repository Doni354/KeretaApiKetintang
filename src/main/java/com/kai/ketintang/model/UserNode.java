/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.model;

/**
 *
 * @author Doni354
 */
public class UserNode {
    public String idUser;
    public String username;
    public String password;
    public String namaLengkap;
    public UserNode next;

    // I.S. Parameter idUser, username, password, dan namaLengkap terdefinisi.
    // F.S. Objek UserNode terbentuk dengan pointer next bernilai null.
    public UserNode(String idUser, String username, String password, String namaLengkap) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.next = null;
    }
}
