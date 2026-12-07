/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.datastructure;

import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.model.KeretaNode;

/**
 *
 * @author Doni354
 */
public class MLLKeretaJadwal {
    public KeretaNode firstKereta;

    // I.S. Sembarang.
    // F.S. List MLL-00 kosong terbentuk dengan firstKereta bernilai null.
    public MLLKeretaJadwal() {
        this.firstKereta = null;
    }

    // I.S. MLL terdefinisi (mungkin kosong), node keretaBaru siap ditambahkan.
    // F.S. keretaBaru ditambahkan di awal parent list (insertFirst) jika kodeKereta belum ada.
    public void insertFirstKereta(KeretaNode keretaBaru) {
        if (keretaBaru != null && cariKereta(keretaBaru.kodeKereta) == null) {
            keretaBaru.next = this.firstKereta;
            this.firstKereta = keretaBaru;
        }
    }

    // I.S. MLL terdefinisi, kodeKereta dan jadwalBaru terdefinisi.
    // F.S. Jika parent kereta ditemukan, jadwalBaru ditambahkan di akhir child list (insertLast)
    //      dan parentKereta pada jadwalBaru diarahkan ke parent terkait.
    public boolean insertLastJadwal(String kodeKereta, JadwalNode jadwalBaru) {
        boolean berhasil = false;
        KeretaNode parent = cariKereta(kodeKereta);
        if (parent != null && jadwalBaru != null && cariJadwal(jadwalBaru.idJadwal) == null) {
            jadwalBaru.parentKereta = parent;
            jadwalBaru.next = null;
            if (parent.firstJadwal == null) {
                parent.firstJadwal = jadwalBaru;
            } else {
                JadwalNode curr = parent.firstJadwal;
                while (curr.next != null) {
                    curr = curr.next;
                }
                curr.next = jadwalBaru;
            }
            berhasil = true;
        }
        return berhasil;
    }

    // I.S. MLL terdefinisi (mungkin kosong), kodeKereta terdefinisi.
    // F.S. Mengembalikan pointer KeretaNode jika ditemukan, atau null jika tidak ada.
    public KeretaNode cariKereta(String kodeKereta) {
        KeretaNode curr = this.firstKereta;
        KeretaNode hasil = null;
        while (curr != null && hasil == null) {
            if (curr.kodeKereta.equalsIgnoreCase(kodeKereta)) {
                hasil = curr;
            } else {
                curr = curr.next;
            }
        }
        return hasil;
    }

    // I.S. MLL terdefinisi (mungkin kosong), idJadwal terdefinisi.
    // F.S. Mengembalikan pointer JadwalNode jika ditemukan di salah satu kereta, atau null jika tidak ada.
    public JadwalNode cariJadwal(String idJadwal) {
        KeretaNode k = this.firstKereta;
        JadwalNode hasil = null;
        while (k != null && hasil == null) {
            JadwalNode j = k.firstJadwal;
            while (j != null && hasil == null) {
                if (j.idJadwal.equalsIgnoreCase(idJadwal)) {
                    hasil = j;
                } else {
                    j = j.next;
                }
            }
            if (hasil == null) {
                k = k.next;
            }
        }
        return hasil;
    }

    // I.S. MLL terdefinisi, kodeKereta dan idJadwal terdefinisi.
    // F.S. Mengembalikan true jika jadwal dengan idJadwal merupakan child dari kereta kodeKereta.
    public boolean cekRelasi(String kodeKereta, String idJadwal) {
        boolean berelasi = false;
        KeretaNode parent = cariKereta(kodeKereta);
        if (parent != null) {
            JadwalNode j = parent.firstJadwal;
            while (j != null && !berelasi) {
                if (j.idJadwal.equalsIgnoreCase(idJadwal)) {
                    berelasi = true;
                } else {
                    j = j.next;
                }
            }
        }
        return berelasi;
    }

    // I.S. MLL terdefinisi (mungkin kosong), kodeKereta terdefinisi.
    // F.S. Parent KeretaNode beserta seluruh child JadwalNode-nya dihapus dari MLL.
    //      Mengembalikan true jika berhasil dihapus, false jika tidak ditemukan.
    public boolean hapusKereta(String kodeKereta) {
        KeretaNode curr = this.firstKereta;
        KeretaNode prev = null;
        boolean ketemu = false;
        while (curr != null && !ketemu) {
            if (curr.kodeKereta.equalsIgnoreCase(kodeKereta)) {
                ketemu = true;
            } else {
                prev = curr;
                curr = curr.next;
            }
        }
        if (ketemu) {
            curr.firstJadwal = null; // Lepas seluruh child jadwal
            if (prev == null) {
                this.firstKereta = curr.next;
            } else {
                prev.next = curr.next;
            }
        }
        return ketemu;
    }

    // I.S. MLL terdefinisi (mungkin kosong), idJadwal terdefinisi.
    // F.S. Child JadwalNode dengan idJadwal dihapus dari parent-nya. Mengembalikan true jika berhasil.
    public boolean hapusJadwal(String idJadwal) {
        KeretaNode k = this.firstKereta;
        boolean ketemu = false;
        while (k != null && !ketemu) {
            JadwalNode curr = k.firstJadwal;
            JadwalNode prev = null;
            while (curr != null && !ketemu) {
                if (curr.idJadwal.equalsIgnoreCase(idJadwal)) {
                    ketemu = true;
                    if (prev == null) {
                        k.firstJadwal = curr.next;
                    } else {
                        prev.next = curr.next;
                    }
                    curr.parentKereta = null;
                } else {
                    prev = curr;
                    curr = curr.next;
                }
            }
            if (!ketemu) {
                k = k.next;
            }
        }
        return ketemu;
    }

    // I.S. MLL terdefinisi, kodeKereta terdefinisi.
    // F.S. Mengembalikan jumlah child JadwalNode milik kereta dengan kodeKereta.
    public int hitungJadwalPerKereta(String kodeKereta) {
        int jumlah = 0;
        KeretaNode parent = cariKereta(kodeKereta);
        if (parent != null) {
            JadwalNode j = parent.firstJadwal;
            while (j != null) {
                jumlah++;
                j = j.next;
            }
        }
        return jumlah;
    }

    // I.S. MLL terdefinisi, idJadwal terdefinisi.
    // F.S. Mengembalikan jumlah parent dari child jadwal (1 jika ada di MLL-00, 0 jika tidak ditemukan).
    public int hitungParentDariJadwal(String idJadwal) {
        JadwalNode j = cariJadwal(idJadwal);
        int jumlah = 0;
        if (j != null && j.parentKereta != null) {
            jumlah = 1;
        }
        return jumlah;
    }

    // I.S. MLL terdefinisi (mungkin kosong).
    // F.S. Menampilkan seluruh parent Kereta beserta seluruh child Jadwal-nya ke konsol.
    public void tampilkanSemuaParentDanChild() {
        KeretaNode k = this.firstKereta;
        while (k != null) {
            System.out.println("Kereta: [" + k.kodeKereta + "] " + k.namaKereta + " (" + k.tipeKereta + ")");
            JadwalNode j = k.firstJadwal;
            if (j == null) {
                System.out.println("   - Belum ada jadwal");
            }
            while (j != null) {
                System.out.println("   - " + j.idJadwal + " | Jam: " + j.formatMenitKeJam(j.jamBerangkatMenit)
                        + " | Harga: Rp" + j.hargaTiket + " | Stok: " + j.stokTiket);
                j = j.next;
            }
            k = k.next;
        }
    }

    // I.S. MLL terdefinisi (mungkin kosong).
    // F.S. Menampilkan seluruh child Jadwal beserta info parent Kereta-nya ke konsol.
    public void tampilkanSemuaChildDanParent() {
        KeretaNode k = this.firstKereta;
        while (k != null) {
            JadwalNode j = k.firstJadwal;
            while (j != null) {
                System.out.println(j.idJadwal + " (" + j.formatMenitKeJam(j.jamBerangkatMenit) + ") -> Milik: "
                        + j.parentKereta.namaKereta + " [" + j.parentKereta.tipeKereta + "]");
                j = j.next;
            }
            k = k.next;
        }
    }
}
