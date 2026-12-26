package com.kai.ketintang;

import com.kai.ketintang.datastructure.BSTJadwal;
import com.kai.ketintang.datastructure.GraphStasiun;
import com.kai.ketintang.datastructure.MLLKeretaJadwal;
import com.kai.ketintang.datastructure.MLLPemesanan;
import com.kai.ketintang.model.BSTNode;
import com.kai.ketintang.model.JadwalNode;
import com.kai.ketintang.model.KeretaNode;
import com.kai.ketintang.model.PesananNode;
import com.kai.ketintang.model.StasiunNode;
import com.kai.ketintang.model.UserNode;

/**
 * Class pengujian mandiri untuk mendemonstrasikan seluruh operasi wajib ADT
 * (Graph, MLL-00, MLL-02, dan BST termasuk 3 kasus delete & traversal)
 * saat responsi Tugas Besar Struktur Data.
 */
public class DemoADTTest {

    // I.S. Program dijalankan secara mandiri melalui main().
    // F.S. Seluruh skenario demo operasi wajib Graph, MLL-00, MLL-02, dan BST
    //      dijalankan secara terisolasi (tanpa variabel global) dan hasilnya dicetak ke konsol.
    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("   DEMO PENGUJIAN OPERASI WAJIB ADT - KERETA API KETINTANG       ");
        System.out.println("=================================================================");

        GraphStasiun graph = new GraphStasiun();
        MLLKeretaJadwal mllKereta = new MLLKeretaJadwal();
        MLLPemesanan mllPesan = new MLLPemesanan();
        BSTJadwal bst = new BSTJadwal();

        demoGraph(graph);
        demoMLL00(mllKereta);
        demoMLL02(mllKereta, mllPesan);
        demoBST(bst);

        System.out.println("\n=================================================================");
        System.out.println("   SELURUH DEMO OPERASI WAJIB ADT SELESAI DENGAN SUKSES          ");
        System.out.println("=================================================================");
    }

    // I.S. Objek graph sudah diinstansiasi dalam keadaan kosong.
    // F.S. Menampilkan demo tambahStasiun, tambahJalur, cariStasiun, hitungEstimasiRute, dan tampilkanGraph.
    private static void demoGraph(GraphStasiun graph) {
        System.out.println("\n--- [1] DEMO GRAPH BERBOBOT (GraphStasiun) ---");
        graph.tambahStasiun("SGU", "Surabaya Gubeng", "Surabaya");
        graph.tambahStasiun("WO", "Wonokromo", "Surabaya");
        graph.tambahStasiun("MR", "Mojokerto", "Mojokerto");
        graph.tambahStasiun("KTS", "Kertosono", "Nganjuk");

        graph.tambahJalur("SGU", "WO", 4.5, 10);
        graph.tambahJalur("WO", "MR", 49.0, 55);
        graph.tambahJalur("MR", "KTS", 40.0, 55);

        System.out.println("Daftar Vertex & Adjacency List (" + graph.hitungJumlahStasiun() + " stasiun):");
        graph.tampilkanGraph();

        StasiunNode hasilCari = graph.cariStasiun("MR");
        System.out.println("cariStasiun(\"MR\") -> " + (hasilCari != null ? hasilCari.namaStasiun : "Tidak ditemukan"));

        String[] rute = {"SGU", "WO", "MR", "KTS"};
        int[] estimasi = graph.hitungEstimasiRute(rute, "WO", "KTS");
        if (estimasi != null) {
            System.out.println("hitungEstimasiRute(WO -> KTS) -> Offset: " + estimasi[0]
                    + "m | Durasi: " + estimasi[1] + "m | Jarak: " + estimasi[2] + " km");
        }
    }

    // I.S. Objek mllKereta sudah diinstansiasi dalam keadaan kosong.
    // F.S. Menampilkan demo seluruh 5 fungsionalitas umum MLL-00 (insertFirst/insertLast,
    //      cari, cekRelasi, tampilkan parent-child & child-parent, hitung, hapusJadwal, hapusKereta).
    private static void demoMLL00(MLLKeretaJadwal mllKereta) {
        System.out.println("\n--- [2] DEMO MLL-00 (MLLKeretaJadwal: Parent Kereta -> Child Jadwal) ---");
        mllKereta.insertFirstKereta(new KeretaNode("KA-01", "KA Sancaka", "Antarkota"));
        mllKereta.insertFirstKereta(new KeretaNode("CL-01", "CL Dhoho", "Lokal Jatim"));

        String[] ruteLokal = {"SGU", "WO", "MR", "KTS"};
        String[] ruteAntarkota = {"SGU", "MR", "KTS"};

        mllKereta.insertLastJadwal("CL-01", new JadwalNode("JDW-A", ruteLokal, 360, 15000, 40));
        mllKereta.insertLastJadwal("CL-01", new JadwalNode("JDW-B", ruteLokal, 540, 15000, 40));
        mllKereta.insertLastJadwal("KA-01", new JadwalNode("JDW-C", ruteAntarkota, 480, 250000, 30));

        System.out.println("a) tampilkanSemuaParentDanChild():");
        mllKereta.tampilkanSemuaParentDanChild();

        System.out.println("b) tampilkanSemuaChildDanParent():");
        mllKereta.tampilkanSemuaChildDanParent();

        System.out.println("c) cariKereta(\"CL-01\") -> " + (mllKereta.cariKereta("CL-01") != null ? "Ditemukan" : "Null"));
        System.out.println("   cariJadwal(\"JDW-C\") -> " + (mllKereta.cariJadwal("JDW-C") != null ? "Ditemukan" : "Null"));
        System.out.println("   cekRelasi(\"CL-01\", \"JDW-A\") -> " + mllKereta.cekRelasi("CL-01", "JDW-A"));
        System.out.println("   cekRelasi(\"KA-01\", \"JDW-A\") -> " + mllKereta.cekRelasi("KA-01", "JDW-A"));
        System.out.println("d) hitungJadwalPerKereta(\"CL-01\") -> " + mllKereta.hitungJadwalPerKereta("CL-01"));
        System.out.println("   hitungParentDariJadwal(\"JDW-A\") -> " + mllKereta.hitungParentDariJadwal("JDW-A"));

        System.out.println("e) hapusJadwal(\"JDW-B\") -> " + mllKereta.hapusJadwal("JDW-B"));
        System.out.println("   hapusKereta(\"KA-01\") beserta child-nya -> " + mllKereta.hapusKereta("KA-01"));
        System.out.println("   Kondisi MLL-00 setelah hapus:");
        mllKereta.tampilkanSemuaParentDanChild();
    }

    // I.S. Objek mllKereta memiliki minimal satu jadwal aktif; mllPesan kosong.
    // F.S. Menampilkan demo seluruh 5 fungsionalitas umum MLL-02 (insertFirstUser, insertLastPesanan,
    //      cari, cekRelasi, tampilkan parent-child & child-parent, hitung, hapusPesanan, hapusRelasiByJadwal, hapusUser).
    private static void demoMLL02(MLLKeretaJadwal mllKereta, MLLPemesanan mllPesan) {
        System.out.println("\n--- [3] DEMO MLL-02 (MLLPemesanan: Parent User <-> Relasi Pesanan -> Child Jadwal) ---");
        UserNode u1 = new UserNode("USR-01", "doni", "12345", "Aidil Fitrah");
        UserNode u2 = new UserNode("USR-02", "daffa", "12345", "Daffa Rendra");
        mllPesan.insertFirstUser(u1);
        mllPesan.insertFirstUser(u2);

        JadwalNode jA = mllKereta.cariJadwal("JDW-A");
        String[] ruteExtra = {"SGU", "WO", "MR"};
        JadwalNode jExtra = new JadwalNode("JDW-X", ruteExtra, 600, 15000, 20);
        mllKereta.insertLastJadwal("CL-01", jExtra);

        PesananNode p1 = new PesananNode("BOOK-01", u1, jA, "2026-12-27", "SGU", "KTS", 2, 30000);
        p1.tambahPenumpang("Aidil Fitrah", "350401000001", "0812000001");
        p1.tambahPenumpang("Daffa Rendra", "350401000002", "0812000002");

        PesananNode p2 = new PesananNode("BOOK-02", u1, jExtra, "2026-12-28", "SGU", "MR", 1, 15000);
        p2.tambahPenumpang("Aidil Fitrah", "350401000001", "0812000001");

        PesananNode p3 = new PesananNode("BOOK-03", u2, jA, "2026-12-27", "WO", "KTS", 1, 15000);
        p3.tambahPenumpang("Daffa Rendra", "350401000002", "0812000002");

        mllPesan.insertLastPesanan(p1);
        mllPesan.insertLastPesanan(p2);
        mllPesan.insertLastPesanan(p3);

        System.out.println("a) tampilkanSemuaParentDanChild():");
        mllPesan.tampilkanSemuaParentDanChild();

        System.out.println("b) tampilkanSemuaChildDanParent():");
        mllPesan.tampilkanSemuaChildDanParent();

        System.out.println("c) cariUser(\"doni\", \"12345\") -> " + (mllPesan.cariUser("doni", "12345") != null ? "Valid" : "Gagal"));
        System.out.println("   cekRelasi(u1, jA) -> " + mllPesan.cekRelasi(u1, jA));
        System.out.println("d) hitungPesananUser(u1) -> " + mllPesan.hitungPesananUser(u1));
        System.out.println("   hitungRelasiDariJadwal(\"JDW-A\") -> " + mllPesan.hitungRelasiDariJadwal("JDW-A"));

        System.out.println("e) hapusPesanan(\"BOOK-02\") -> " + mllPesan.hapusPesanan("BOOK-02"));
        System.out.println("   hapusUser(\"USR-02\") beserta relasinya -> " + mllPesan.hapusUser("USR-02"));
        System.out.println("   hapusRelasiByJadwal(\"JDW-A\") dijalankan.");
        mllPesan.hapusRelasiByJadwal("JDW-A");
        System.out.println("   Sisa total pesanan MLL-02: " + mllPesan.hitungTotalPesanan()
                + " | Sisa user: " + mllPesan.hitungTotalUser());
    }

    // I.S. Objek bst sudah diinstansiasi dalam keadaan kosong.
    // F.S. Menampilkan demo seluruh 5 fungsionalitas umum BST: insert, search, min/max/height/count,
    //      traversal In-Order/Pre-Order/Post-Order, serta deleteNode untuk 3 kasus (daun, 1 anak, 2 anak).
    private static void demoBST(BSTJadwal bst) {
        System.out.println("\n--- [4] DEMO BINARY SEARCH TREE (BSTJadwal: Key = jamBerangkatMenit) ---");
        String[] rute = {"SGU", "WO", "MR"};

        // Susun pohon deterministik agar mencakup kasus daun, 1 anak, dan 2 anak
        bst.insertNode(new JadwalNode("JDW-01", rute, 480, 15000, 20)); // 08:00 (Root -> 2 anak)
        bst.insertNode(new JadwalNode("JDW-02", rute, 360, 15000, 20)); // 06:00
        bst.insertNode(new JadwalNode("JDW-03", rute, 600, 15000, 20)); // 10:00
        bst.insertNode(new JadwalNode("JDW-04", rute, 300, 15000, 20)); // 05:00 (Daun / 0 anak)
        bst.insertNode(new JadwalNode("JDW-05", rute, 420, 15000, 20)); // 07:00 (1 anak kanan: 450)
        bst.insertNode(new JadwalNode("JDW-06", rute, 450, 15000, 20)); // 07:30
        bst.insertNode(new JadwalNode("JDW-07", rute, 540, 15000, 20)); // 09:00 (In-Order Successor dari 480)
        bst.insertNode(new JadwalNode("JDW-08", rute, 720, 15000, 20)); // 12:00

        BSTNode minNode = bst.getMin();
        BSTNode maxNode = bst.getMax();
        System.out.println("a) Statistik Pohon BST:");
        System.out.println("   countNodes() : " + bst.countNodes());
        System.out.println("   getHeight()  : " + bst.getHeight());
        System.out.println("   getMin()     : " + (minNode != null ? minNode.keyJamMenit + " (" + minNode.dataJadwal.formatMenitKeJam(minNode.keyJamMenit) + ")" : "-"));
        System.out.println("   getMax()     : " + (maxNode != null ? maxNode.keyJamMenit + " (" + maxNode.dataJadwal.formatMenitKeJam(maxNode.keyJamMenit) + ")" : "-"));

        BSTNode found = bst.searchNode(540, "JDW-07");
        System.out.println("b) searchNode(540, \"JDW-07\") -> " + (found != null ? "Ditemukan (" + found.dataJadwal.idJadwal + ")" : "Tidak ditemukan"));

        System.out.println("c) Traversal Sebelum Delete:");
        cetakUrutan("   In-Order   : ", bst.inOrderAll());
        cetakUrutan("   Pre-Order  : ", bst.preOrder());
        cetakUrutan("   Post-Order : ", bst.postOrder());

        System.out.println("d) Pengujian deleteNode() untuk 3 Kasus:");
        bst.deleteNode(300, "JDW-04");
        cetakUrutan("   Setelah Kasus 1 (Hapus Daun 300/05:00)        -> In-Order: ", bst.inOrderAll());

        bst.deleteNode(420, "JDW-05");
        cetakUrutan("   Setelah Kasus 2 (Hapus 1 Anak 420/07:00)      -> In-Order: ", bst.inOrderAll());

        bst.deleteNode(480, "JDW-01");
        cetakUrutan("   Setelah Kasus 3 (Hapus 2 Anak Root 480/08:00) -> In-Order: ", bst.inOrderAll());
        cetakUrutan("   Pre-Order setelah 3 kali delete               -> Pre-Order: ", bst.preOrder());
        System.out.println("   countNodes() akhir: " + bst.countNodes() + " | getHeight() akhir: " + bst.getHeight());
    }

    // I.S. Label dan array daftar JadwalNode terdefinisi.
    // F.S. Mencetak urutan key jamBerangkatMenit (dan format HH:MM) dari array dalam satu baris.
    private static void cetakUrutan(String label, JadwalNode[] daftar) {
        System.out.print(label);
        int i = 0;
        while (i < daftar.length) {
            JadwalNode j = daftar[i];
            System.out.print(j.formatMenitKeJam(j.jamBerangkatMenit) + "(" + j.jamBerangkatMenit + ")");
            if (i < daftar.length - 1) {
                System.out.print(" -> ");
            }
            i++;
        }
        System.out.println();
    }
}
