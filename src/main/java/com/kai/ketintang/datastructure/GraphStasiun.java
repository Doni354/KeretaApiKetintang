/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.datastructure;

import com.kai.ketintang.model.EdgeNode;
import com.kai.ketintang.model.StasiunNode;

/**
 *
 * @author Doni354
 */
public class GraphStasiun {
    public StasiunNode firstStasiun;

    // I.S. Sembarang.
    // F.S. GraphStasiun kosong terbentuk dengan firstStasiun bernilai null.
    public GraphStasiun() {
        this.firstStasiun = null;
    }

    // I.S. Graph terdefinisi (mungkin kosong), parameter kode tidak kosong.
    // F.S. Mengembalikan pointer StasiunNode jika ditemukan, atau null jika tidak ada.
    public StasiunNode cariStasiun(String kode) {
        StasiunNode curr = this.firstStasiun;
        StasiunNode hasil = null;
        while (curr != null && hasil == null) {
            if (curr.kodeStasiun.equalsIgnoreCase(kode)) {
                hasil = curr;
            } else {
                curr = curr.next;
            }
        }
        return hasil;
    }

    // I.S. Graph terdefinisi (mungkin kosong), data stasiun baru siap ditambahkan.
    // F.S. Jika kode belum ada, StasiunNode baru dimasukkan di akhir vertex list.
    public void tambahStasiun(String kode, String nama, String kota) {
        if (cariStasiun(kode) == null) {
            StasiunNode baru = new StasiunNode(kode, nama, kota);
            if (this.firstStasiun == null) {
                this.firstStasiun = baru;
            } else {
                StasiunNode curr = this.firstStasiun;
                while (curr.next != null) {
                    curr = curr.next;
                }
                curr.next = baru;
            }
        }
    }

    // I.S. Node stasiun asal dan kodeTujuan terdefinisi.
    // F.S. Mengembalikan EdgeNode menuju kodeTujuan jika ada, atau null jika tidak terhubung langsung.
    public EdgeNode cariEdge(StasiunNode asal, String kodeTujuan) {
        EdgeNode hasil = null;
        if (asal != null) {
            EdgeNode curr = asal.firstEdge;
            while (curr != null && hasil == null) {
                if (curr.tujuan.kodeStasiun.equalsIgnoreCase(kodeTujuan)) {
                    hasil = curr;
                } else {
                    curr = curr.next;
                }
            }
        }
        return hasil;
    }

    // I.S. Node asal dan tujuan sudah ada di Graph.
    // F.S. Edge satu arah dari asal ke tujuan ditambahkan jika belum ada.
    private void tambahEdgeSatuArah(StasiunNode asal, StasiunNode tujuan, double jarakKm, int estimasiMenit) {
        if (cariEdge(asal, tujuan.kodeStasiun) == null) {
            EdgeNode baru = new EdgeNode(tujuan, jarakKm, estimasiMenit);
            if (asal.firstEdge == null) {
                asal.firstEdge = baru;
            } else {
                EdgeNode curr = asal.firstEdge;
                while (curr.next != null) {
                    curr = curr.next;
                }
                curr.next = baru;
            }
        }
    }

    // I.S. Graph terdefinisi, kodeAsal dan kodeTujuan sudah terdaftar sebagai vertex.
    // F.S. Menambahkan jalur rel dua arah (undirected edge) dengan bobot jarakKm dan estimasiMenit.
    public void tambahJalur(String kodeAsal, String kodeTujuan, double jarakKm, int estimasiMenit) {
        StasiunNode nodeAsal = cariStasiun(kodeAsal);
        StasiunNode nodeTujuan = cariStasiun(kodeTujuan);
        if (nodeAsal != null && nodeTujuan != null) {
            tambahEdgeSatuArah(nodeAsal, nodeTujuan, jarakKm, estimasiMenit);
            tambahEdgeSatuArah(nodeTujuan, nodeAsal, jarakKm, estimasiMenit);
        }
    }

    // I.S. Array rute kereta, kode asal, dan kode tujuan terdefinisi.
    // F.S. Mengembalikan int[3] = {offsetMenitDariAwal, durasiMenitPerjalanan, jarakKmBulat}
    //      jika asal muncul sebelum tujuan dan seluruh segmen rel valid di Graph;
    //      mengembalikan null jika rute tidak melewati asal -> tujuan secara valid.
    public int[] hitungEstimasiRute(String[] rute, String asal, String tujuan) {
        int[] hasil = null;
        if (rute != null && rute.length >= 2 && !asal.equalsIgnoreCase(tujuan)) {
            int bestAsal = -1;
            int bestTujuan = -1;
            int minHop = 999999;

            // Cari pasangan (asal -> tujuan) dengan jumlah segmen terdekat (aman untuk jalur Loop Line)
            for (int i = 0; i < rute.length; i++) {
                if (rute[i].equalsIgnoreCase(asal)) {
                    int j = i + 1;
                    boolean ketemuTujuan = false;
                    while (j < rute.length && !ketemuTujuan) {
                        if (rute[j].equalsIgnoreCase(tujuan)) {
                            ketemuTujuan = true;
                            if ((j - i) < minHop) {
                                minHop = j - i;
                                bestAsal = i;
                                bestTujuan = j;
                            }
                        } else {
                            j++;
                        }
                    }
                }
            }

            if (bestAsal != -1 && bestTujuan != -1) {
                int offsetMenit = 0;
                int durasiMenit = 0;
                double totalJarak = 0.0;
                boolean jalurValid = true;

                // 1. Hitung akumulasi waktu dari stasiun awal kereta ke stasiun naik penumpang
                int idx = 0;
                while (idx < bestAsal && jalurValid) {
                    StasiunNode sNow = cariStasiun(rute[idx]);
                    EdgeNode edge = cariEdge(sNow, rute[idx + 1]);
                    if (edge != null) {
                        offsetMenit += edge.estimasiMenit;
                        idx++;
                    } else {
                        jalurValid = false;
                    }
                }

                // 2. Hitung durasi dan jarak dari stasiun naik ke stasiun tujuan penumpang
                int idx2 = bestAsal;
                while (idx2 < bestTujuan && jalurValid) {
                    StasiunNode sNow = cariStasiun(rute[idx2]);
                    EdgeNode edge = cariEdge(sNow, rute[idx2 + 1]);
                    if (edge != null) {
                        durasiMenit += edge.estimasiMenit;
                        totalJarak += edge.jarakKm;
                        idx2++;
                    } else {
                        jalurValid = false;
                    }
                }

                if (jalurValid) {
                    hasil = new int[3];
                    hasil[0] = offsetMenit;
                    hasil[1] = durasiMenit;
                    hasil[2] = (int) Math.round(totalJarak);
                }
            }
        }
        return hasil;
    }

    // I.S. Graph terdefinisi (mungkin kosong).
    // F.S. Mengembalikan jumlah total stasiun (vertex) yang tersimpan di Graph.
    public int hitungJumlahStasiun() {
        int jumlah = 0;
        StasiunNode curr = this.firstStasiun;
        while (curr != null) {
            jumlah++;
            curr = curr.next;
        }
        return jumlah;
    }

    // I.S. Graph terdefinisi (mungkin kosong).
    // F.S. Mengembalikan array StasiunNode berisi seluruh stasiun (memudahkan dropdown JComboBox GUI).
    public StasiunNode[] getSemuaStasiun() {
        int total = hitungJumlahStasiun();
        StasiunNode[] daftar = new StasiunNode[total];
        StasiunNode curr = this.firstStasiun;
        int i = 0;
        while (curr != null) {
            daftar[i] = curr;
            curr = curr.next;
            i++;
        }
        return daftar;
    }

    // I.S. Graph terdefinisi (mungkin kosong).
    // F.S. Menampilkan seluruh stasiun beserta daftar jalur rel yang terhubung ke konsol.
    public void tampilkanGraph() {
        StasiunNode s = this.firstStasiun;
        while (s != null) {
            System.out.print("[" + s.kodeStasiun + "] " + s.namaStasiun + " (" + s.kota + ") -> ");
            EdgeNode e = s.firstEdge;
            if (e == null) {
                System.out.print("(tidak ada jalur)");
            }
            while (e != null) {
                System.out.print(e.tujuan.kodeStasiun + "(" + e.jarakKm + "km/" + e.estimasiMenit + "m)");
                if (e.next != null) {
                    System.out.print(", ");
                }
                e = e.next;
            }
            System.out.println();
            s = s.next;
        }
    }
}
