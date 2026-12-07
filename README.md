# Tubes StrukDat - Kelompok 4 kurang 1

## APLIKASI SIMULASI JADWAL DAN PEMESANAN TIKET KERETA API (KAI) JAWA TIMUR

Universitas: Telkom University Surabaya
Program Studi: S1 Rekayasa Perangkat Lunak
Mata Kuliah: Struktur Data
Bahasa Pemrograman & GUI: Java (Java Swing)
Basis Adaptasi Topik: Gabungan Topik 3 (Jadwal Penerbangan Bandara) dan Topik 13 (Pemesanan Menu Restoran) dengan perluasan Struktur Data Graph

ANGGOTA KELOMPOK:
Aidil Fitrah Romadhoni - 108082500018
Daffa Rendra Anggara Putra Basuki - 108082500025
Muhammad Nusyaa Alfindy - 108082500019

---

Aplikasi ini merupakan sistem simulasi jadwal dan pemesanan tiket Kereta Api Indonesia (KAI) berbasis GUI menggunakan bahasa pemrograman Java (Java Swing), dengan fokus layanan pada wilayah Jawa Timur (Daop 8 Surabaya dan Daop 7 Madiun) serta rute antarkota lintas Jawa yang berangkat atau melintas di Jawa Timur.

Alur pemesanan tiket pada aplikasi diadaptasi langsung dari mekanisme aplikasi resmi KAI (Access by KAI), meliputi pemilihan tipe layanan (Kereta Lokal Jawa Timur atau Kereta Antarkota), pengisian detail perjalanan satu arah (stasiun keberangkatan, stasiun tujuan, tanggal berangkat, dan jumlah penumpang), penayangan jadwal kereta yang tersedia secara terurut berdasarkan jam beserta estimasi waktu tempuh, pengisian data masing-masing penumpang (nama, NIK, nomor telepon), peninjauan pesanan (review & stok ditahan sementara), hingga proses pembayaran dengan input nominal uang dan validasi kembalian.

Untuk memenuhi kriteria Tugas Besar Struktur Data, sistem mengintegrasikan tiga struktur data utama yang dibangun secara manual (tanpa memodifikasi ADT dasar dan tanpa variabel global):
Graph (Berbobot / Adjacency List): Merepresentasikan jaringan stasiun kereta api dan segmen jalur rel beserta bobot jarak (km) dan estimasi waktu tempuh (menit).
Multi Linked-List (MLL-00 dan MLL-02): MLL-00 mengelola relasi 1-to-Many antara Kereta dan Jadwal Keberangkatan, sedangkan MLL-02 mengelola relasi Many-to-Many terpisah antara User dan Jadwal Kereta melalui node PesananTiket (keranjang/transaksi).
Binary Search Tree (BST): Mengindeks seluruh jadwal keberangkatan berdasarkan jam keberangkatan (format menit sejak 00:00) agar penayangan semua jadwal maupun hasil pencarian rute otomatis terurut dari pagi hingga malam.

Seluruh data master bersifat tetap (stasiun, jalur rel, daftar kereta, dan jadwal operasional) disimpan pada 4 file eksternal berformat CSV (stasiun.csv, jalur_rel.csv, kereta.csv, dan jadwal.csv) sehingga tidak ditulis secara hardcode di dalam kode program.
