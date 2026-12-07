/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.service;

import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.model.UserNode;

/**
 *
 * @author Doni354
 */
public class AuthService {
    // I.S. Objek mllPesan terdefinisi; username dan password hasil input pengguna terdefinisi.
    // F.S. Mengembalikan pointer UserNode jika kredensial cocok, atau null jika login gagal.
    public UserNode login(MLLPemesanan mllPesan, String username, String password) {
        UserNode hasil = null;
        if (mllPesan != null && username != null && password != null) {
            hasil = mllPesan.cariUser(username.trim(), password);
        }
        return hasil;
    }

    // I.S. Objek mllPesan terdefinisi; username, password, dan namaLengkap baru terdefinisi.
    // F.S. Jika valid (tidak kosong, username tanpa spasi, belum terdaftar), user baru
    //      dimasukkan ke MLL-02 via insertFirstUser dan mengembalikan true; false jika gagal.
    public boolean register(MLLPemesanan mllPesan, String username, String password, String namaLengkap) {
        boolean berhasil = false;
        if (mllPesan != null && username != null && password != null && namaLengkap != null) {
            String uTrim = username.trim();
            String nTrim = namaLengkap.trim();
            boolean validInput = !uTrim.isEmpty() && !uTrim.contains(" ")
                    && password.length() >= 4 && !nTrim.isEmpty();

            if (validInput && mllPesan.cariUserByUsername(uTrim) == null) {
                String idBaru = generateIdUser(mllPesan);
                UserNode userBaru = new UserNode(idBaru, uTrim, password, nTrim);
                berhasil = mllPesan.insertFirstUser(userBaru);
            }
        }
        return berhasil;
    }

    // I.S. Objek mllPesan terdefinisi.
    // F.S. Menghasilkan ID user unik berformat "USR-XXX" tanpa menggunakan variabel global.
    private String generateIdUser(MLLPemesanan mllPesan) {
        int nomor = mllPesan.hitungTotalUser() + 1;
        String kandidat = formatIdUser(nomor);
        boolean unik = false;
        while (!unik) {
            if (!cekIdUserAda(mllPesan, kandidat)) {
                unik = true;
            } else {
                nomor++;
                kandidat = formatIdUser(nomor);
            }
        }
        return kandidat;
    }

    // I.S. Parameter nomor >= 1.
    // F.S. Mengembalikan string berformat "USR-001", "USR-010", dst.
    private String formatIdUser(int nomor) {
        String hasil;
        if (nomor < 10) {
            hasil = "USR-00" + nomor;
        } else if (nomor < 100) {
            hasil = "USR-0" + nomor;
        } else {
            hasil = "USR-" + nomor;
        }
        return hasil;
    }

    // I.S. Objek mllPesan dan idUser terdefinisi.
    // F.S. Mengembalikan true jika idUser sudah dipakai di list user, false jika belum.
    private boolean cekIdUserAda(MLLPemesanan mllPesan, String idUser) {
        UserNode curr = mllPesan.firstUser;
        boolean ketemu = false;
        while (curr != null && !ketemu) {
            if (curr.idUser.equalsIgnoreCase(idUser)) {
                ketemu = true;
            } else {
                curr = curr.next;
            }
        }
        return ketemu;
    }
}
