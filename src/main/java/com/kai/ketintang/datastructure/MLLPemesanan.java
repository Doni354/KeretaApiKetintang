/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.datastructure;

import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.UserNode;

/**
 *
 * @author Doni354
 */
public class MLLPemesanan {
    public UserNode firstUser;
    public PesananNode firstPesanan;

    // I.S. Sembarang.
    // F.S. MLL-02 kosong terbentuk dengan firstUser dan firstPesanan bernilai null.
    public MLLPemesanan() {
        this.firstUser = null;
        this.firstPesanan = null;
    }

    // I.S. List user terdefinisi (mungkin kosong), objek userBaru siap ditambahkan.
    // F.S. Jika username belum terdaftar, userBaru ditambahkan di awal list (insertFirst).
    public boolean insertFirstUser(UserNode userBaru) {
        boolean berhasil = false;
        if (userBaru != null && cariUserByUsername(userBaru.username) == null) {
            userBaru.next = this.firstUser;
            this.firstUser = userBaru;
            berhasil = true;
        }
        return berhasil;
    }

    // I.S. List user terdefinisi (mungkin kosong), username terdefinisi.
    // F.S. Mengembalikan pointer UserNode jika username ditemukan, atau null jika tidak ada.
    public UserNode cariUserByUsername(String username) {
        UserNode curr = this.firstUser;
        UserNode hasil = null;
        while (curr != null && hasil == null) {
            if (curr.username.equalsIgnoreCase(username)) {
                hasil = curr;
            } else {
                curr = curr.next;
            }
        }
        return hasil;
    }

    // I.S. List user terdefinisi (mungkin kosong), username dan password terdefinisi.
    // F.S. Mengembalikan pointer UserNode jika username dan password cocok, atau null jika tidak valid.
    public UserNode cariUser(String username, String password) {
        UserNode curr = this.firstUser;
        UserNode hasil = null;
        while (curr != null && hasil == null) {
            if (curr.username.equalsIgnoreCase(username) && curr.password.equals(password)) {
                hasil = curr;
            } else {
                curr = curr.next;
            }
        }
        return hasil;
    }

    // I.S. List pesanan terdefinisi (mungkin kosong), pesananBaru terdefinisi.
    // F.S. Node relasi pesananBaru ditambahkan di akhir list firstPesanan (insertLast).
    public void insertLastPesanan(PesananNode pesananBaru) {
        if (pesananBaru != null) {
            pesananBaru.next = null;
            if (this.firstPesanan == null) {
                this.firstPesanan = pesananBaru;
            } else {
                PesananNode curr = this.firstPesanan;
                while (curr.next != null) {
                    curr = curr.next;
                }
                curr.next = pesananBaru;
            }
        }
    }

    // I.S. List pesanan terdefinisi (mungkin kosong), kodeBooking terdefinisi.
    // F.S. Mengembalikan pointer PesananNode jika ditemukan, atau null jika tidak ada.
    public PesananNode cariPesanan(String kodeBooking) {
        PesananNode curr = this.firstPesanan;
        PesananNode hasil = null;
        while (curr != null && hasil == null) {
            if (curr.kodeBooking.equalsIgnoreCase(kodeBooking)) {
                hasil = curr;
            } else {
                curr = curr.next;
            }
        }
        return hasil;
    }

    // I.S. List pesanan terdefinisi (mungkin kosong), kodeBooking terdefinisi.
    // F.S. Node relasi PesananNode dengan kodeBooking dihapus dari list. Mengembalikan true jika berhasil.
    public boolean hapusPesanan(String kodeBooking) {
        PesananNode curr = this.firstPesanan;
        PesananNode prev = null;
        boolean ketemu = false;
        while (curr != null && !ketemu) {
            if (curr.kodeBooking.equalsIgnoreCase(kodeBooking)) {
                ketemu = true;
            } else {
                prev = curr;
                curr = curr.next;
            }
        }
        if (ketemu) {
            if (prev == null) {
                this.firstPesanan = curr.next;
            } else {
                prev.next = curr.next;
            }
        }
        return ketemu;
    }

    // I.S. MLL-02 terdefinisi, idUser terdefinisi.
    // F.S. Parent UserNode dengan idUser beserta seluruh relasi PesananNode miliknya dihapus.
    public boolean hapusUser(String idUser) {
        // 1. Hapus seluruh relasi pesanan milik user terkait
        PesananNode pCurr = this.firstPesanan;
        PesananNode pPrev = null;
        while (pCurr != null) {
            if (pCurr.user != null && pCurr.user.idUser.equalsIgnoreCase(idUser)) {
                if (pPrev == null) {
                    this.firstPesanan = pCurr.next;
                    pCurr = this.firstPesanan;
                } else {
                    pPrev.next = pCurr.next;
                    pCurr = pPrev.next;
                }
            } else {
                pPrev = pCurr;
                pCurr = pCurr.next;
            }
        }

        // 2. Hapus node parent user
        UserNode uCurr = this.firstUser;
        UserNode uPrev = null;
        boolean ketemu = false;
        while (uCurr != null && !ketemu) {
            if (uCurr.idUser.equalsIgnoreCase(idUser)) {
                ketemu = true;
            } else {
                uPrev = uCurr;
                uCurr = uCurr.next;
            }
        }
        if (ketemu) {
            if (uPrev == null) {
                this.firstUser = uCurr.next;
            } else {
                uPrev.next = uCurr.next;
            }
        }
        return ketemu;
    }

    // I.S. MLL-02 terdefinisi, idJadwal terdefinisi.
    // F.S. Seluruh relasi PesananNode yang menunjuk ke child idJadwal dihapus.
    public void hapusRelasiByJadwal(String idJadwal) {
        PesananNode pCurr = this.firstPesanan;
        PesananNode pPrev = null;
        while (pCurr != null) {
            if (pCurr.jadwal != null && pCurr.jadwal.idJadwal.equalsIgnoreCase(idJadwal)) {
                if (pPrev == null) {
                    this.firstPesanan = pCurr.next;
                    pCurr = this.firstPesanan;
                } else {
                    pPrev.next = pCurr.next;
                    pCurr = pPrev.next;
                }
            } else {
                pPrev = pCurr;
                pCurr = pCurr.next;
            }
        }
    }

    // I.S. MLL-02 terdefinisi, pointer user dan jadwal terdefinisi.
    // F.S. Mengembalikan true jika terdapat relasi pesanan antara user dan jadwal tersebut.
    public boolean cekRelasi(UserNode user, JadwalNode jadwal) {
        boolean berelasi = false;
        if (user != null && jadwal != null) {
            PesananNode curr = this.firstPesanan;
            while (curr != null && !berelasi) {
                if (curr.user == user && curr.jadwal == jadwal) {
                    berelasi = true;
                } else {
                    curr = curr.next;
                }
            }
        }
        return berelasi;
    }

    // I.S. MLL-02 terdefinisi, pointer user terdefinisi.
    // F.S. Mengembalikan jumlah total pesanan (child/relasi) yang dimiliki user tersebut.
    public int hitungPesananUser(UserNode user) {
        int jumlah = 0;
        if (user != null) {
            PesananNode curr = this.firstPesanan;
            while (curr != null) {
                if (curr.user == user) {
                    jumlah++;
                }
                curr = curr.next;
            }
        }
        return jumlah;
    }

    // I.S. MLL-02 terdefinisi, idJadwal terdefinisi.
    // F.S. Mengembalikan jumlah pesanan (relasi parent) yang terhubung ke child idJadwal.
    public int hitungRelasiDariJadwal(String idJadwal) {
        int jumlah = 0;
        PesananNode curr = this.firstPesanan;
        while (curr != null) {
            if (curr.jadwal != null && curr.jadwal.idJadwal.equalsIgnoreCase(idJadwal)) {
                jumlah++;
            }
            curr = curr.next;
        }
        return jumlah;
    }

    // I.S. MLL-02 terdefinisi (mungkin kosong).
    // F.S. Mengembalikan jumlah total parent UserNode yang terdaftar.
    public int hitungTotalUser() {
        int jumlah = 0;
        UserNode curr = this.firstUser;
        while (curr != null) {
            jumlah++;
            curr = curr.next;
        }
        return jumlah;
    }

    // I.S. MLL-02 terdefinisi (mungkin kosong).
    // F.S. Mengembalikan jumlah total node relasi PesananNode di dalam MLL-02.
    public int hitungTotalPesanan() {
        int jumlah = 0;
        PesananNode curr = this.firstPesanan;
        while (curr != null) {
            jumlah++;
            curr = curr.next;
        }
        return jumlah;
    }

    // I.S. MLL-02 terdefinisi, pointer user terdefinisi.
    // F.S. Mengembalikan array PesananNode berisi seluruh pesanan milik user tersebut.
    public PesananNode[] getPesananByUser(UserNode user) {
        int total = hitungPesananUser(user);
        PesananNode[] hasil = new PesananNode[total];
        PesananNode curr = this.firstPesanan;
        int i = 0;
        while (curr != null) {
            if (curr.user == user) {
                hasil[i] = curr;
                i++;
            }
            curr = curr.next;
        }
        return hasil;
    }

    // I.S. MLL-02 terdefinisi (mungkin kosong).
    // F.S. Mengembalikan array PesananNode berisi seluruh pesanan yang ada di sistem.
    public PesananNode[] getSemuaPesanan() {
        int total = hitungTotalPesanan();
        PesananNode[] hasil = new PesananNode[total];
        PesananNode curr = this.firstPesanan;
        int i = 0;
        while (curr != null) {
            hasil[i] = curr;
            i++;
            curr = curr.next;
        }
        return hasil;
    }

    // I.S. MLL-02 terdefinisi (mungkin kosong).
    // F.S. Menampilkan seluruh parent User beserta daftar relasi pesanan & jadwalnya ke konsol.
    public void tampilkanSemuaParentDanChild() {
        UserNode u = this.firstUser;
        while (u != null) {
            System.out.println("User: [" + u.idUser + "] " + u.namaLengkap + " (@" + u.username + ")");
            PesananNode p = this.firstPesanan;
            int count = 0;
            while (p != null) {
                if (p.user == u) {
                    System.out.println("   - " + p.kodeBooking + " | " + p.jadwal.parentKereta.namaKereta
                            + " (" + p.stasiunNaik + " -> " + p.stasiunTurun + ") | Tgl: "
                            + p.tanggalBerangkat + " | Status: " + p.statusBayar);
                    count++;
                }
                p = p.next;
            }
            if (count == 0) {
                System.out.println("   - Belum ada pesanan");
            }
            u = u.next;
        }
    }

    // I.S. MLL-02 terdefinisi (mungkin kosong).
    // F.S. Menampilkan seluruh relasi pesanan/jadwal beserta parent User pemesannya ke konsol.
    public void tampilkanSemuaChildDanParent() {
        PesananNode p = this.firstPesanan;
        if (p == null) {
            System.out.println("(Belum ada data pemesanan)");
        }
        while (p != null) {
            System.out.println("Jadwal " + p.jadwal.idJadwal + " (" + p.jadwal.parentKereta.namaKereta
                    + ") | Booking: " + p.kodeBooking + " -> Pemesan: " + p.user.namaLengkap
                    + " [" + p.statusBayar + "]");
            p = p.next;
        }
    }
}
