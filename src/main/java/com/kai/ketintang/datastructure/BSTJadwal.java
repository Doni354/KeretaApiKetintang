/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.kai.ketintang.datastructure;

import com.kai.ketintang.model.BSTNode;
import com.kai.ketintang.model.JadwalNode;

/**
 *
 * @author Doni354
 */
public class BSTJadwal {
    public BSTNode root;

    // I.S. Sembarang.
    // F.S. Pohon BST kosong terbentuk dengan root bernilai null.
    public BSTJadwal() {
        this.root = null;
    }

    // I.S. Dua pasang key (jamA, idA) dan (jamB, idB) terdefinisi.
    // F.S. Mengembalikan < 0 jika A < B, > 0 jika A > B, dan 0 jika sama persis.
    private int compareKey(int jamA, String idA, int jamB, String idB) {
        int hasil;
        if (jamA < jamB) {
            hasil = -1;
        } else if (jamA > jamB) {
            hasil = 1;
        } else {
            hasil = idA.compareToIgnoreCase(idB);
        }
        return hasil;
    }

    // I.S. BST terdefinisi (mungkin kosong), objek jadwal terdefinisi (tidak null).
    // F.S. Node baru berisi referensi jadwal disisipkan ke BST sesuai urutan key jamBerangkatMenit.
    public void insertNode(JadwalNode jadwal) {
        if (jadwal != null) {
            this.root = insertRec(this.root, jadwal);
        }
    }

    // I.S. Subtree current terdefinisi (mungkin null), objek jadwal siap disisipkan.
    // F.S. Mengembalikan root subtree baru setelah jadwal disisipkan pada posisi yang tepat.
    private BSTNode insertRec(BSTNode current, JadwalNode jadwal) {
        BSTNode hasil = current;
        if (current == null) {
            hasil = new BSTNode(jadwal);
        } else {
            int cmp = compareKey(jadwal.jamBerangkatMenit, jadwal.idJadwal,
                    current.keyJamMenit, current.dataJadwal.idJadwal);
            if (cmp < 0) {
                current.left = insertRec(current.left, jadwal);
            } else if (cmp > 0) {
                current.right = insertRec(current.right, jadwal);
            }
        }
        return hasil;
    }

    // I.S. BST terdefinisi (mungkin kosong), jamMenit dan idJadwal terdefinisi.
    // F.S. Mengembalikan pointer BSTNode jika ditemukan, atau null jika tidak ada.
    public BSTNode searchNode(int jamMenit, String idJadwal) {
        return searchRec(this.root, jamMenit, idJadwal);
    }

    // I.S. Subtree current, jamMenit, dan idJadwal terdefinisi.
    // F.S. Mengembalikan BSTNode yang cocok pada subtree, atau null jika tidak ditemukan.
    private BSTNode searchRec(BSTNode current, int jamMenit, String idJadwal) {
        BSTNode hasil = null;
        if (current != null) {
            int cmp = compareKey(jamMenit, idJadwal,
                    current.keyJamMenit, current.dataJadwal.idJadwal);
            if (cmp == 0) {
                hasil = current;
            } else if (cmp < 0) {
                hasil = searchRec(current.left, jamMenit, idJadwal);
            } else {
                hasil = searchRec(current.right, jamMenit, idJadwal);
            }
        }
        return hasil;
    }

    // I.S. BST terdefinisi (mungkin kosong), jamMenit dan idJadwal terdefinisi.
    // F.S. Node dengan key tersebut dihapus (menangani kasus daun, satu anak, dan dua anak).
    public void deleteNode(int jamMenit, String idJadwal) {
        this.root = deleteRec(this.root, jamMenit, idJadwal);
    }

    // I.S. Subtree current, jamMenit, dan idJadwal terdefinisi.
    // F.S. Mengembalikan root subtree setelah node target dihapus dengan mempertahankan sifat BST.
    private BSTNode deleteRec(BSTNode current, int jamMenit, String idJadwal) {
        BSTNode hasil = current;
        if (current != null) {
            int cmp = compareKey(jamMenit, idJadwal,
                    current.keyJamMenit, current.dataJadwal.idJadwal);
            if (cmp < 0) {
                current.left = deleteRec(current.left, jamMenit, idJadwal);
            } else if (cmp > 0) {
                current.right = deleteRec(current.right, jamMenit, idJadwal);
            } else {
                // Kasus 1: Daun (tidak punya anak) atau Kasus 2: Satu anak
                if (current.left == null) {
                    hasil = current.right;
                } else if (current.right == null) {
                    hasil = current.left;
                } else {
                    // Kasus 3: Dua anak -> ganti dengan in-order successor (nilai minimum di subtree kanan)
                    BSTNode successor = findMinNode(current.right);
                    current.keyJamMenit = successor.keyJamMenit;
                    current.dataJadwal = successor.dataJadwal;
                    current.right = deleteRec(current.right,
                            successor.keyJamMenit, successor.dataJadwal.idJadwal);
                }
            }
        }
        return hasil;
    }

    // I.S. Node awal terdefinisi (mungkin null).
    // F.S. Mengembalikan node dengan nilai key terkecil pada subtree tersebut.
    private BSTNode findMinNode(BSTNode node) {
        BSTNode curr = node;
        while (curr != null && curr.left != null) {
            curr = curr.left;
        }
        return curr;
    }

    // I.S. BST terdefinisi (mungkin kosong).
    // F.S. Mengembalikan BSTNode dengan jam keberangkatan paling awal (minimum), atau null jika kosong.
    public BSTNode getMin() {
        return findMinNode(this.root);
    }

    // I.S. BST terdefinisi (mungkin kosong).
    // F.S. Mengembalikan BSTNode dengan jam keberangkatan paling malam (maksimum), atau null jika kosong.
    public BSTNode getMax() {
        BSTNode curr = this.root;
        while (curr != null && curr.right != null) {
            curr = curr.right;
        }
        return curr;
    }

    // I.S. BST terdefinisi (mungkin kosong).
    // F.S. Mengembalikan tinggi pohon BST (0 jika kosong, 1 jika hanya root).
    public int getHeight() {
        return getHeightRec(this.root);
    }

    // I.S. Subtree node terdefinisi (mungkin null).
    // F.S. Mengembalikan tinggi subtree node secara rekursif.
    private int getHeightRec(BSTNode node) {
        int tinggi = 0;
        if (node != null) {
            int kiri = getHeightRec(node.left);
            int kanan = getHeightRec(node.right);
            tinggi = 1 + ((kiri > kanan) ? kiri : kanan);
        }
        return tinggi;
    }

    // I.S. BST terdefinisi (mungkin kosong).
    // F.S. Mengembalikan jumlah total node di dalam BST.
    public int countNodes() {
        return countNodesRec(this.root);
    }

    // I.S. Subtree node terdefinisi (mungkin null).
    // F.S. Mengembalikan jumlah node pada subtree secara rekursif.
    private int countNodesRec(BSTNode node) {
        int total = 0;
        if (node != null) {
            total = 1 + countNodesRec(node.left) + countNodesRec(node.right);
        }
        return total;
    }

    // I.S. BST terdefinisi (mungkin kosong).
    // F.S. Mengembalikan array JadwalNode seluruh jadwal secara terurut (In-Order Traversal).
    public JadwalNode[] inOrderAll() {
        int total = countNodes();
        JadwalNode[] hasil = new JadwalNode[total];
        int[] index = {0};
        inOrderAllRec(this.root, hasil, index);
        return hasil;
    }

    // I.S. Subtree node, array penampung hasil, dan pointer index terdefinisi.
    // F.S. Mengisi array hasil dengan dataJadwal secara In-Order (Left - Root - Right).
    private void inOrderAllRec(BSTNode node, JadwalNode[] hasil, int[] index) {
        if (node != null) {
            inOrderAllRec(node.left, hasil, index);
            hasil[index[0]] = node.dataJadwal;
            index[0]++;
            inOrderAllRec(node.right, hasil, index);
        }
    }

    // I.S. BST terdefinisi, parameter tipeKereta ("Lokal Jatim"/"Antarkota"), asal, tujuan, dan graph terdefinisi.
    // F.S. Mengembalikan array JadwalNode yang cocok dengan tipe dan rute valid di Graph, terurut In-Order.
    public JadwalNode[] inOrderFilterRute(String tipeKereta, String asal, String tujuan, GraphStasiun graph) {
        int max = countNodes();
        JadwalNode[] sementara = new JadwalNode[max];
        int[] count = {0};
        inOrderFilterRec(this.root, tipeKereta, asal, tujuan, graph, sementara, count);

        JadwalNode[] hasil = new JadwalNode[count[0]];
        for (int i = 0; i < count[0]; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    // I.S. Subtree node, filter kriteria rute, graph, array sementara, dan counter count terdefinisi.
    // F.S. Mengisi array sementara dengan jadwal yang lolos filter secara In-Order.
    private void inOrderFilterRec(BSTNode node, String tipeKereta, String asal, String tujuan,
                                  GraphStasiun graph, JadwalNode[] sementara, int[] count) {
        if (node != null) {
            inOrderFilterRec(node.left, tipeKereta, asal, tujuan, graph, sementara, count);

            JadwalNode j = node.dataJadwal;
            if (j != null && j.parentKereta != null) {
                boolean tipeCocok = (tipeKereta == null || tipeKereta.isEmpty()
                        || tipeKereta.equalsIgnoreCase("Semua")
                        || j.parentKereta.tipeKereta.equalsIgnoreCase(tipeKereta));
                if (tipeCocok) {
                    int[] estimasi = graph.hitungEstimasiRute(j.ruteStasiun, asal, tujuan);
                    if (estimasi != null) {
                        sementara[count[0]] = j;
                        count[0]++;
                    }
                }
            }

            inOrderFilterRec(node.right, tipeKereta, asal, tujuan, graph, sementara, count);
        }
    }

    // I.S. BST terdefinisi (mungkin kosong).
    // F.S. Mengembalikan array JadwalNode hasil Pre-Order Traversal (Root - Left - Right).
    public JadwalNode[] preOrder() {
        int total = countNodes();
        JadwalNode[] hasil = new JadwalNode[total];
        int[] index = {0};
        preOrderRec(this.root, hasil, index);
        return hasil;
    }

    // I.S. Subtree node, array hasil, dan pointer index terdefinisi.
    // F.S. Mengisi array hasil secara Pre-Order.
    private void preOrderRec(BSTNode node, JadwalNode[] hasil, int[] index) {
        if (node != null) {
            hasil[index[0]] = node.dataJadwal;
            index[0]++;
            preOrderRec(node.left, hasil, index);
            preOrderRec(node.right, hasil, index);
        }
    }

    // I.S. BST terdefinisi (mungkin kosong).
    // F.S. Mengembalikan array JadwalNode hasil Post-Order Traversal (Left - Right - Root).
    public JadwalNode[] postOrder() {
        int total = countNodes();
        JadwalNode[] hasil = new JadwalNode[total];
        int[] index = {0};
        postOrderRec(this.root, hasil, index);
        return hasil;
    }

    // I.S. Subtree node, array hasil, dan pointer index terdefinisi.
    // F.S. Mengisi array hasil secara Post-Order.
    private void postOrderRec(BSTNode node, JadwalNode[] hasil, int[] index) {
        if (node != null) {
            postOrderRec(node.left, hasil, index);
            postOrderRec(node.right, hasil, index);
            hasil[index[0]] = node.dataJadwal;
            index[0]++;
        }
    }
}
