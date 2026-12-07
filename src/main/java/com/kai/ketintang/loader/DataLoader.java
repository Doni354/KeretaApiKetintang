/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.loader;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import com.kai.ketintang.datastructure.BSTJadwal;
import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLKeretaJadwal;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.model.KeretaNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.UserNode;

/**
 *
 * @author Doni354
 */
public class DataLoader {
    // I.S. Objek graph, mllKereta, bst, dan mllPesan sudah diinstansiasi (kosong).
    // F.S. Seluruh data dari 4 file CSV di folder data/ serta akun awal dimuat ke struktur data.
    // I.S. Objek graph, mllKereta, bst, dan mllPesan sudah diinstansiasi (kosong).
    // F.S. Seluruh data master (4 CSV) dan data dummy (3 CSV) dari folder data/ dimuat ke struktur data.
    public void loadAllData(GraphStasiun graph, MLLKeretaJadwal mllKereta,
                            BSTJadwal bst, MLLPemesanan mllPesan) {
        loadStasiun("data/stasiun.csv", graph);
        loadJalur("data/jalur_rel.csv", graph);
        loadKeretaDanJadwal("data/kereta.csv", "data/jadwal.csv", mllKereta, bst);
        loadUsers("data/users.csv", mllPesan);
        loadPesanan("data/pesanan.csv", mllKereta, mllPesan);
        loadPenumpang("data/penumpang.csv", mllPesan);
    }

    // I.S. File CSV stasiun tersedia di path, objek graph terdefinisi.
    // F.S. Seluruh baris stasiun dari CSV ditambahkan sebagai vertex pada graph.
    public void loadStasiun(String path, GraphStasiun graph) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(path));
            String line = br.readLine(); // Lewati header CSV
            if (line != null) {
                line = br.readLine();
            }
            while (line != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    String[] cols = trimmed.split(",");
                    if (cols.length >= 3) {
                        graph.tambahStasiun(cols[0].trim(), cols[1].trim(), cols[2].trim());
                    }
                }
                line = br.readLine();
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca file stasiun (" + path + "): " + e.getMessage());
        } finally {
            tutupReader(br);
        }
    }

    // I.S. File CSV jalur rel tersedia di path, vertex stasiun sudah dimuat di graph.
    // F.S. Seluruh segmen rel dua arah dari CSV ditambahkan sebagai edge berbobot pada graph.
    public void loadJalur(String path, GraphStasiun graph) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(path));
            String line = br.readLine(); // Lewati header CSV
            if (line != null) {
                line = br.readLine();
            }
            while (line != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    String[] cols = trimmed.split(",");
                    if (cols.length >= 4) {
                        String asal = cols[0].trim();
                        String tujuan = cols[1].trim();
                        double jarakKm = Double.parseDouble(cols[2].trim());
                        int estimasiMenit = Integer.parseInt(cols[3].trim());
                        graph.tambahJalur(asal, tujuan, jarakKm, estimasiMenit);
                    }
                }
                line = br.readLine();
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Gagal membaca file jalur rel (" + path + "): " + e.getMessage());
        } finally {
            tutupReader(br);
        }
    }

    // I.S. File CSV kereta dan jadwal tersedia di pathK dan pathJ; mllKereta dan bst terdefinisi.
    // F.S. Seluruh kereta dimasukkan ke MLL-00 (insertFirst), dan setiap jadwal dimasukkan ke
    //      child MLL-00 (insertLast) sekaligus diindeks ke BST berdasarkan jam keberangkatan.
    public void loadKeretaDanJadwal(String pathK, String pathJ,
                                    MLLKeretaJadwal mllKereta, BSTJadwal bst) {
        BufferedReader brK = null;
        try {
            brK = new BufferedReader(new FileReader(pathK));
            String line = brK.readLine();
            if (line != null) {
                line = brK.readLine();
            }
            while (line != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    String[] cols = trimmed.split(",");
                    if (cols.length >= 3) {
                        KeretaNode k = new KeretaNode(cols[0].trim(), cols[1].trim(), cols[2].trim());
                        mllKereta.insertFirstKereta(k);
                    }
                }
                line = brK.readLine();
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca file kereta (" + pathK + "): " + e.getMessage());
        } finally {
            tutupReader(brK);
        }

        BufferedReader brJ = null;
        try {
            brJ = new BufferedReader(new FileReader(pathJ));
            String line = brJ.readLine();
            if (line != null) {
                line = brJ.readLine();
            }
            while (line != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    String[] cols = trimmed.split(",");
                    if (cols.length >= 6) {
                        String idJadwal = cols[0].trim();
                        String kodeKereta = cols[1].trim();
                        int jamMenit = konversiJamKeMenit(cols[2].trim());
                        int hargaTiket = Integer.parseInt(cols[3].trim());
                        int stokAwal = Integer.parseInt(cols[4].trim());
                        String[] ruteRaw = cols[5].trim().split(";");
                        String[] ruteBersih = new String[ruteRaw.length];
                        for (int i = 0; i < ruteRaw.length; i++) {
                            ruteBersih[i] = ruteRaw[i].trim();
                        }

                        JadwalNode jadwal = new JadwalNode(idJadwal, ruteBersih, jamMenit, hargaTiket, stokAwal);
                        boolean masukMLL = mllKereta.insertLastJadwal(kodeKereta, jadwal);
                        if (masukMLL) {
                            bst.insertNode(jadwal);
                        }
                    }
                }
                line = brJ.readLine();
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Gagal membaca file jadwal (" + pathJ + "): " + e.getMessage());
        } finally {
            tutupReader(brJ);
        }
    }

    // I.S. File CSV users tersedia di path, objek mllPesan terdefinisi.
    // F.S. Seluruh akun user dari CSV dimasukkan ke parent list MLL-02 via insertFirstUser.
    public void loadUsers(String path, MLLPemesanan mllPesan) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(path));
            String line = br.readLine(); // Lewati header
            if (line != null) {
                line = br.readLine();
            }
            while (line != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    String[] cols = trimmed.split(",");
                    if (cols.length >= 4) {
                        UserNode u = new UserNode(
                                cols[0].trim(),
                                cols[1].trim(),
                                cols[2].trim(),
                                cols[3].trim()
                        );
                        mllPesan.insertFirstUser(u);
                    }
                }
                line = br.readLine();
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca file users (" + path + "): " + e.getMessage());
        } finally {
            tutupReader(br);
        }
    }

    // I.S. File CSV pesanan tersedia di path; data jadwal di mllKereta dan user di mllPesan sudah dimuat.
    // F.S. Seluruh transaksi dummy dimasukkan ke relation list MLL-02 (insertLastPesanan) dan
    //      stokTiket pada jadwal terkait dikurangi sesuai jumlahTiket.
    public void loadPesanan(String path, MLLKeretaJadwal mllKereta, MLLPemesanan mllPesan) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(path));
            String line = br.readLine(); // Lewati header
            if (line != null) {
                line = br.readLine();
            }
            while (line != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    String[] cols = trimmed.split(",");
                    if (cols.length >= 11) {
                        String kodeBooking = cols[0].trim();
                        String idUser = cols[1].trim();
                        String idJadwal = cols[2].trim();
                        String tglBerangkat = cols[3].trim();
                        String stasiunNaik = cols[4].trim();
                        String stasiunTurun = cols[5].trim();
                        int jumlahTiket = Integer.parseInt(cols[6].trim());
                        int totalHarga = Integer.parseInt(cols[7].trim());
                        int uangDibayar = Integer.parseInt(cols[8].trim());
                        int kembalian = Integer.parseInt(cols[9].trim());
                        String statusBayar = cols[10].trim();

                        UserNode user = cariUserById(mllPesan, idUser);
                        JadwalNode jadwal = mllKereta.cariJadwal(idJadwal);

                        if (user != null && jadwal != null) {
                            PesananNode p = new PesananNode(
                                    kodeBooking, user, jadwal, tglBerangkat,
                                    stasiunNaik, stasiunTurun, jumlahTiket, totalHarga
                            );
                            p.uangDibayar = uangDibayar;
                            p.kembalian = kembalian;
                            p.statusBayar = statusBayar;

                            mllPesan.insertLastPesanan(p);

                            // Sinkronkan pengurangan stok pada jadwal terkait
                            if (jadwal.stokTiket >= jumlahTiket) {
                                jadwal.stokTiket = jadwal.stokTiket - jumlahTiket;
                            }
                        }
                    }
                }
                line = br.readLine();
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Gagal membaca file pesanan (" + path + "): " + e.getMessage());
        } finally {
            tutupReader(br);
        }
    }

    // I.S. File CSV penumpang tersedia di path; data pesanan di mllPesan sudah dimuat.
    // F.S. Seluruh data penumpang ditambahkan ke linked list firstPenumpang pada PesananNode terkait.
    public void loadPenumpang(String path, MLLPemesanan mllPesan) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new FileReader(path));
            String line = br.readLine(); // Lewati header
            if (line != null) {
                line = br.readLine();
            }
            while (line != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    String[] cols = trimmed.split(",");
                    if (cols.length >= 4) {
                        String kodeBooking = cols[0].trim();
                        String nama = cols[1].trim();
                        String nik = cols[2].trim();
                        String noTelp = cols[3].trim();

                        PesananNode pesanan = mllPesan.cariPesanan(kodeBooking);
                        if (pesanan != null) {
                            pesanan.tambahPenumpang(nama, nik, noTelp);
                        }
                    }
                }
                line = br.readLine();
            }
        } catch (IOException e) {
            System.out.println("Gagal membaca file penumpang (" + path + "): " + e.getMessage());
        } finally {
            tutupReader(br);
        }
    }

    // I.S. Objek mllPesan dan idUser terdefinisi.
    // F.S. Mengembalikan pointer UserNode dengan idUser yang cocok, atau null jika tidak ditemukan.
    private UserNode cariUserById(MLLPemesanan mllPesan, String idUser) {
        UserNode curr = mllPesan.firstUser;
        UserNode hasil = null;
        while (curr != null && hasil == null) {
            if (curr.idUser.equalsIgnoreCase(idUser)) {
                hasil = curr;
            } else {
                curr = curr.next;
            }
        }
        return hasil;
    }

    // I.S. String jamStr berformat "HH:MM".
    // F.S. Mengembalikan total menit sejak 00:00 (misal "08:10" -> 490).
    public int konversiJamKeMenit(String jamStr) {
        int hasil = 0;
        String[] parts = jamStr.split(":");
        if (parts.length == 2) {
            int jam = Integer.parseInt(parts[0].trim());
            int menit = Integer.parseInt(parts[1].trim());
            hasil = (jam * 60) + menit;
        }
        return hasil;
    }

    // I.S. Objek BufferedReader br terdefinisi (mungkin null).
    // F.S. Stream br ditutup dengan aman jika tidak null.
    private void tutupReader(BufferedReader br) {
        if (br != null) {
            try {
                br.close();
            } catch (IOException e) {
                System.out.println("Gagal menutup file: " + e.getMessage());
            }
        }
    }
}
