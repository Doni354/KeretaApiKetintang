# PROPOSAL PERANCANGAN & LAPORAN TUGAS BESAR STRUKTUR DATA

## APLIKASI SIMULASI JADWAL DAN PEMESANAN TIKET KERETA API (KAI) JAWA TIMUR

- **Universitas:** Telkom University Surabaya
- **Program Studi:** S1 Rekayasa Perangkat Lunak
- **Mata Kuliah:** Struktur Data
- **Bahasa Pemrograman & GUI:** Java (Java Swing) + Mode Pengujian CLI (`--cli`)
- **Basis Adaptasi Topik:** Gabungan **Topik 3 (Jadwal Penerbangan Bandara — MLL-00)** dan **Topik 13 (Pemesanan Menu Restoran — MLL-02)** dengan perluasan Struktur Data **Graph**

### ANGGOTA KELOMPOK
- **Aidil Fitrah Romadhoni** — `108082500018`
- **Daffa Rendra Anggara Putra Basuki** — `108082500025`
- **Muhammad Nusyaa Alfindy** — `108082500019`

---

## 1. Gambaran Umum Aplikasi

Aplikasi **Kereta Api Ketintang (KAI Jawa Timur)** merupakan sistem simulasi jadwal dan pemesanan tiket Kereta Api Indonesia (KAI) berbasis GUI menggunakan **Java Swing** (dengan dukungan mode CLI melalui argumen `--cli` untuk pengujian), yang berfokus pada layanan wilayah Jawa Timur (**Daop 8 Surabaya** dan **Daop 7 Madiun**) serta rute antarkota lintas Jawa yang berangkat dari atau melintas di Jawa Timur.

Alur pemesanan tiket diadaptasi langsung dari mekanisme aplikasi resmi KAI (*Access by KAI*), meliputi:
1. Autentikasi pengguna (*Login* & *Register* akun baru).
2. Halaman Beranda (*Dashboard*) dengan ringkasan KPI dan pemilihan langsung tipe layanan (**Kereta Lokal Jawa Timur** atau **Kereta Antarkota**).
3. Pencarian jadwal satu arah (*one-way*) berdasarkan stasiun asal, stasiun tujuan, tanggal berangkat, dan jumlah penumpang, dengan hasil jadwal otomatis terurut dari pagi hingga malam lengkap beserta jam berangkat-tiba, durasi, jarak, harga, dan status stok.
4. Pengisian form dinamis data masing-masing penumpang (Nama Lengkap, NIK, No. Telepon).
5. Peninjauan pesanan (*Review Pemesanan*) dengan mekanisme penahanan stok sementara (*stock hold* berstatus `BELUM_BAYAR`), pilihan **Bayar Sekarang**, **Bayar Nanti (Keranjang)**, atau **Cancel Booking** (pengembalian stok).
6. Proses pembayaran manual dengan validasi nominal uang, perhitungan kembalian, penerbitan **E-Ticket**, pengelolaan **Tiket Saya** (aktif sesuai tanggal simulasi `H+1`), **Riwayat Pembelian**, dan **Statistik Operasional**.

Untuk memenuhi kriteria Tugas Besar Struktur Data, sistem mengintegrasikan tiga struktur data utama yang dibangun secara manual dari nol (tanpa memodifikasi ADT dasar dan tanpa variabel global):
- **Graph Berbobot (*Adjacency List* — `GraphStasiun`):** Merepresentasikan jaringan stasiun kereta api dan segmen jalur rel dua arah beserta bobot jarak (km) dan estimasi waktu tempuh (menit).
- **Multi Linked-List (`MLL-00` & `MLL-02`):**
  - `MLL-00` (`MLLKeretaJadwal`) mengelola relasi **1-to-Many** antara Kereta (Parent) dan Jadwal Keberangkatan (Child).
  - `MLL-02` (`MLLPemesanan`) mengelola relasi **Many-to-Many terpisah** antara User (Parent) dan Jadwal Kereta (Child) melalui node relasi `PesananNode` (yang di dalamnya juga memiliki singly linked list `PenumpangNode`).
- **Binary Search Tree (`BSTJadwal`):** Mengindeks seluruh jadwal keberangkatan berdasarkan key jam keberangkatan (`jamBerangkatMenit`, format menit sejak `00:00`) sehingga penayangan semua jadwal maupun hasil pencarian rute otomatis terurut secara *In-Order* dari pagi hingga malam.

Seluruh data master dan data dummy awal disimpan secara eksternal dalam **7 file CSV** pada folder `data/` (`stasiun.csv`, `jalur_rel.csv`, `kereta.csv`, `jadwal.csv`, `users.csv`, `pesanan.csv`, dan `penumpang.csv`) dan dimuat oleh `DataLoader`.

---

## 2. Daftar Fungsionalitas Aplikasi & Kepatuhan Ketentuan Tugas Besar

### 2.1 Audit Kepatuhan terhadap Panduan Topik Tugas Besar

Tabel berikut memetakan kesesuaian kode aktual dengan seluruh ketentuan pada dokumen *Daftar Topik Tugas Besar Struktur Data*:

| Kategori Ketentuan | Poin Ketentuan Tugas Besar | Implementasi Aktual di Kode | Status |
| :--- | :--- | :--- | :---: |
| **Fungsionalitas Umum MLL** | 1. Menambah parent, child, dan relasi dengan metode insert berbeda antar-list (`insertFirst` vs `insertLast`) | `MLLKeretaJadwal`: `insertFirstKereta()` (parent) & `insertLastJadwal()` (child). `MLLPemesanan`: `insertFirstUser()` (parent) & `insertLastPesanan()` (relasi). | Sesuai |
| | 2. Menghapus parent beserta relasinya, child beserta relasinya, dan relasi tertentu | `MLLKeretaJadwal`: `hapusKereta()`, `hapusJadwal()`. `MLLPemesanan`: `hapusUser()`, `hapusRelasiByJadwal()`, `hapusPesanan()`. | Sesuai |
| | 3. Mencari parent, child, dan mengecek apakah dua elemen saling berelasi | `MLLKeretaJadwal`: `cariKereta()`, `cariJadwal()`, `cekRelasi()`. `MLLPemesanan`: `cariUser()`, `cariUserByUsername()`, `cariPesanan()`, `cekRelasi()`. | Sesuai |
| | 4. Menampilkan seluruh parent beserta child-nya, dan seluruh child beserta parent-nya | `tampilkanSemuaParentDanChild()` dan `tampilkanSemuaChildDanParent()` pada `MLLKeretaJadwal` maupun `MLLPemesanan`. | Sesuai |
| | 5. Menghitung jumlah child dari parent tertentu dan jumlah parent dari child tertentu | `MLLKeretaJadwal`: `hitungJadwalPerKereta()`, `hitungParentDariJadwal()`. `MLLPemesanan`: `hitungPesananUser()`, `hitungRelasiDariJadwal()`. | Sesuai |
| **Fungsionalitas Umum BST** | 1. Insert node berdasarkan key topik (`jamBerangkatMenit`) | `BSTJadwal.insertNode(JadwalNode)` dengan key `jamBerangkatMenit` (tie-breaker `idJadwal`). | Sesuai |
| | 2. Mencari node berdasarkan key | `BSTJadwal.searchNode(int jamMenit, String idJadwal)`. | Sesuai |
| | 3. Menghapus node (kasus daun, satu anak, dua anak) | `BSTJadwal.deleteNode()` / `deleteRec()` menangani 3 kasus lengkap (*in-order successor*). | Sesuai |
| | 4. Traversal *In-Order*, *Pre-Order*, dan *Post-Order* | `BSTJadwal.inOrderAll()`, `inOrderFilterRute()`, `preOrder()`, `postOrder()`. | Sesuai |
| | 5. Nilai minimum, maksimum, tinggi pohon, dan jumlah node | `BSTJadwal.getMin()`, `getMax()`, `getHeight()`, `countNodes()`. | Sesuai |
| **Adaptasi Topik 3 & Topik 13** | Jadwal terurut In-Order BST, pembatalan, kereta terpadat & tujuan terpopuler, pemesanan dengan penahanan/pengurangan stok, struk/E-Ticket | Terimplementasi lengkap di `ScheduleService`, `BookingService`, `StatistikService`, dan seluruh panel GUI. | Sesuai |
| **Batasan Teknis** | Tanpa variabel global, komentar I.S./F.S., tanpa `break`/`return` di dalam perulangan, ADT dasar tidak dimodifikasi | Seluruh ADT diinstansiasi lokal di `KeretaApiKetintang.main()` dan diteruskan lewat parameter/konstruktor. Semua ADT & Service memiliki I.S./F.S. dan loop memakai flag boolean. | Sesuai |
| **Ruang Eksplorasi & Demo Live** | UI Grafis (Java Swing), perluasan Graph, & demo operasi wajib ADT saat responsi | Panduan mengizinkan eksplorasi UI grafis dan fitur tambahan selama fungsionalitas umum & khusus terpenuhi *(pastikan penggunaan Java & Java Swing telah dikonsultasikan dengan dosen pengampu)*. Untuk operasi wajib ADT yang tidak diekspos di GUI user (seperti `BST.deleteNode()` 3 kasus, `preOrder()`, `postOrder()`, `getHeight()`, `hapusKereta()`, `hapusUser()`, dan `tampilkanSemuaParentDanChild()`), disediakan class pengujian mandiri **`DemoADTTest.java`** yang dapat langsung dijalankan saat responsi (`java -cp target/classes com.kai.ketintang.DemoADTTest`). | Sesuai |

### 2.2 Fungsionalitas Khusus Aplikasi

1. **Autentikasi User (Login & Register):** Pengguna membuat akun baru atau masuk menggunakan username dan password yang dikelola pada parent list `MLL-02` (`LoginFrame` + `AuthService`).
2. **Beranda & Navigasi Terpadu + Simulasi Tanggal:** `HomePanel` menampilkan 4 KPI ringkas, 2 kartu layanan langsung (Lokal Jatim & Antarkota), serta sidebar dengan fitur **Simulasi Tanggal Hari Ini** untuk menguji pergantian status tiket aktif (`H+1`) dan **Logout**.
3. **Menampilkan Seluruh Jadwal Terurut Berdasarkan Jam (BST In-Order):** `AllSchedulePanel` menampilkan seluruh jadwal kereta terurut jam, disertai KPI `getMin()`, `getMax()`, `countNodes()`, filter tipe layanan, dan pencarian.
4. **Pencarian Jadwal Berdasarkan Tipe Layanan, Rute, & Tanggal (Graph + BST + MLL-00):** `SearchSchedulePanel` memfilter stasiun sesuai tipe layanan, menelusuri BST secara *In-Order*, memvalidasi rute di `GraphStasiun`, serta menghitung jam berangkat di stasiun asal, estimasi jam tiba, durasi, jarak (km), harga, dan ketersediaan stok.
5. **Pemesanan Tiket Multi-Penumpang & Penahanan Stok (MLL-02 + MLL-00):** `PassengerFormPanel` membuat form dinamis sejumlah `N` penumpang. Saat lanjut ke Review, `BookingService.buatPesanan()` langsung mengurangi `stokTiket` pada `JadwalNode` dan menyimpan `PesananNode` berstatus `BELUM_BAYAR` ke `MLL-02`.
6. **Review Pemesanan, Keranjang, & Cancel Booking:** Pada `ReviewPaymentPanel`, pengguna dapat langsung memilih **Bayar Sekarang**, **Bayar Nanti** (masuk ke `CartPanel`), atau **Cancel Booking** (menghapus node dari `MLL-02` dan mengembalikan stok `+N` ke `JadwalNode`).
7. **Pembayaran Manual & E-Ticket:** Pengguna menginput nominal uang; sistem memvalidasi kecukupan nominal, menghitung kembalian, mengubah status menjadi `LUNAS`, dan menampilkan modal **E-Ticket (`ETicketDialog`)**.
8. **Tiket Saya (Aktif + Filter), Riwayat Pembelian, & Statistik Operasional:** `MyTicketsPanel` menampilkan tiket `LUNAS` dengan `tanggalBerangkat >= tanggalSimulasi` + filter tipe & pencarian kode; `HistoryPanel` menampilkan seluruh transaksi `LUNAS` termasuk yang sudah lewat; `StatistikPanel` menampilkan KPI, 2 grafik batang (`BarChartPanel`), dan tabel peringkat kereta terpadat (`MLL-00`) serta tujuan terpopuler (`MLL-02`).

---

## 3. Perancangan Struktur Data, Pemetaan Parent–Child, & Arsitektur Package

### 3.1 Tabel Pemetaan Struktur Data (Parent, Child, Relasi, Key BST, & Graph)

Tabel berikut merangkum peran setiap entitas node pada keempat struktur data utama aplikasi:

| Struktur Data | Class ADT | Peran Elemen | Class Model / Node | Metode Insert / Struktur | Atribut Kunci & Keterhubungan |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **MLL-00** *(1-to-Many)* | `MLLKeretaJadwal` | **Parent** | `KeretaNode` | `insertFirstKereta()` | `kodeKereta`, `namaKereta`, `tipeKereta`, pointer `firstJadwal`, `next` |
| | | **Child** | `JadwalNode` | `insertLastJadwal()` | `idJadwal`, back-pointer `parentKereta`, `ruteStasiun[]`, `jamBerangkatMenit`, `hargaTiket`, `stokTiket`, `next` |
| | | **Relasi** | Melekat di Parent (`firstJadwal`) | 1 Kereta → Banyak Jadwal | Setiap `JadwalNode` dimiliki tepat 1 `KeretaNode` |
| **MLL-02** *(Many-to-Many)* | `MLLPemesanan` | **Parent** | `UserNode` | `insertFirstUser()` | `idUser`, `username`, `password`, `namaLengkap`, `next` |
| | | **Child** | `JadwalNode` *(shared ref)* | Referensi ke Child MLL-00 | Menunjuk langsung ke objek `JadwalNode` yang sama di `MLL-00` (sehingga update `stokTiket` langsung tersinkron) |
| | | **Relasi Terpisah** | `PesananNode` | `insertLastPesanan()` | `kodeBooking`, pointer `user` (`UserNode`), pointer `jadwal` (`JadwalNode`), `tanggalBerangkat`, `stasiunNaik`, `stasiunTurun`, `jumlahTiket`, `totalHarga`, `uangDibayar`, `kembalian`, `statusBayar`, `next` |
| | | **Sub-List di Relasi** | `PenumpangNode` | `tambahPenumpang()` *(insertLast)* | Linked list di dalam `PesananNode.firstPenumpang`: `namaPenumpang`, `nik`, `noTelp`, `next` |
| **BST** *(Binary Search Tree)* | `BSTJadwal` | **Node Pohon** | `BSTNode` | `insertNode()` *(rekursif)* | **Key:** `keyJamMenit` (`int`, menit sejak `00:00`; tie-breaker `idJadwal`), **Payload:** `dataJadwal` (referensi langsung ke `JadwalNode`), pointer `left`, `right` |
| **Graph** *(Weighted Undirected)* | `GraphStasiun` | **Vertex** | `StasiunNode` | `tambahStasiun()` *(insertLast)* | `kodeStasiun`, `namaStasiun`, `kota`, pointer `firstEdge`, `next` |
| | | **Edge** *(Adjacency List)* | `EdgeNode` | `tambahJalur()` *(dua arah)* | Pointer `tujuan` (`StasiunNode`), bobot `jarakKm` (`double`), bobot `estimasiMenit` (`int`), `next` |

### 3.2 Arsitektur Berlapis (*Layered Architecture* Terinspirasi DDD) & Struktur Package Aktual

Sistem dirancang menggunakan **Arsitektur Berlapis (*Layered Architecture*) 4-Layer** yang terinspirasi *Domain-Driven Design (DDD)* agar batas tanggung jawab antara tampilan GUI, logika layanan, struktur data inti, dan pembacaan CSV tetap bersih serta bebas variabel global:

| Layer Arsitektur | Package Aktual | Peran & Daftar Class |
| :--- | :--- | :--- |
| **1. Presentation Layer** | `com.kai.ketintang.gui` & `gui.component` | Antarmuka Java Swing: `LoginFrame`, `MainDashboardFrame`, abstract `BaseKaiPanel` + 9 panel halaman (`HomePanel`, `SearchSchedulePanel`, `PassengerFormPanel`, `ReviewPaymentPanel`, `AllSchedulePanel`, `CartPanel`, `MyTicketsPanel`, `HistoryPanel`, `StatistikPanel`), serta **11 komponen UI pendukung** (`SidebarPanel`, `HeroBannerPanel`, `ETicketDialog`, `StepIndicatorBar`, `KpiCardPanel`, `BarChartPanel`, `KaiTable`, `KaiButton`, `RoundedCardPanel`, `AccentCardPanel`, `KaiTheme` — total 12 class di `gui.component` termasuk `BaseKaiPanel`). Hanya berkomunikasi ke *Application Layer*. |
| **2. Application Layer** | `com.kai.ketintang.service` | Layanan pengorkestrasi alur bisnis: `AuthService`, `ScheduleService`, `BookingService`, `StatistikService`. |
| **3. Domain Layer** *(ADT & Model)* | `com.kai.ketintang.datastructure` & `com.kai.ketintang.model` | **1) Jaringan & Rute (Graph):** `GraphStasiun`, `StasiunNode` (vertex), `EdgeNode` (edge berbobot).<br>**2) Armada & Jadwal (MLL-00 & BST):** `MLLKeretaJadwal`, `BSTJadwal`, `KeretaNode` (parent), `JadwalNode` (child), `BSTNode` (indeks jam).<br>**3) Identitas & Pemesanan (MLL-02):** `MLLPemesanan`, `UserNode` (parent), `PesananNode` (relasi terpisah), `PenumpangNode` (sub-list di dalam pesanan). |
| **4. Infrastructure Layer** | `com.kai.ketintang` & `com.kai.ketintang.loader` | `KeretaApiKetintang` (entry point `main()` untuk instansiasi lokal & injeksi dependensi tanpa variabel global), `DemoADTTest` (pengujian mandiri live seluruh operasi wajib ADT), dan `DataLoader` (pembaca 7 file CSV eksternal). |

### 3.3 Kepatuhan Aturan Teknis
- **Tanpa Variabel Global:** Seluruh objek ADT (`GraphStasiun`, `MLLKeretaJadwal`, `MLLPemesanan`, `BSTJadwal`) dan Service diinstansiasi secara lokal di `KeretaApiKetintang.main()` (dan `DemoADTTest.main()`) lalu diteruskan via parameter/konstruktor.
- **Dokumentasi I.S. / F.S.:** Setiap method pada ADT, Loader, Service, dan `DemoADTTest` dilengkapi komentar *Initial State (I.S.)* dan *Final State (F.S.)*.
- **Tanpa `break` / `return` di dalam Perulangan:** Seluruh loop pencarian dan iterasi menggunakan variabel boolean penghenti (*flag*) atau kondisi `while` yang terstruktur.
- **Catatan Penggunaan `Map<String, BaseKaiPanel>` di GUI:** Penggunaan `Map` pada `MainDashboardFrame` (`panelMap`) **hanya dipakai untuk routing tampilan panel Java Swing (`CardLayout`)**, sama sekali bukan untuk menyimpan data bisnis/domain. Seluruh data domain (stasiun, jalur rel, kereta, jadwal, user, pesanan, penumpang) 100% dikelola menggunakan struktur data manual (Linked List, MLL-00, MLL-02, BST, dan Graph).

---

## 4. Daftar Anggota dan Pembagian Peran

Pembagian tugas disusun secara proporsional dengan menempatkan inti Struktur Data & Logika Bisnis pada arsitek utama, kerangka GUI inti & alur transaksi pada pengembang UI utama, serta panel tampilan daftar/tabel/statistik & pengujian dokumentasi pada anggota pendukung. Setiap anggota tetap wajib memahami seluruh konsep Graph, MLL-00, MLL-02, dan BST.

| Anggota (NIM) | Peran Utama | Tanggung Jawab Implementasi Modul Aktual |
| :--- | :--- | :--- |
| **Aidil Fitrah Romadhoni** (`108082500018`) | Core ADT, Arsitektur Sistem & Logika Layanan Inti | Merancang arsitektur sistem, alur aplikasi, dan skema 7 file CSV; mengimplementasikan seluruh 4 ADT inti (`GraphStasiun`, `MLLKeretaJadwal`, `MLLPemesanan`, `BSTJadwal`), seluruh 8 kelas `model/`, serta `DataLoader`; mengembangkan logika inti `ScheduleService` (pencarian rute Graph + BST) dan `BookingService` (penahanan stok, relasi MLL-02, cancel booking, pembayaran); membangun entry point & CLI tester (`KeretaApiKetintang.java`) serta memastikan kepatuhan aturan Tubes (tanpa global, I.S./F.S., tanpa `break`/`return` di dalam loop). |
| **Daffa Rendra Anggara Putra Basuki** (`108082500025`) | Kerangka GUI Inti, Alur Autentikasi & Pemesanan (*Booking Wizard*) | Membangun kerangka desain & komponen inti GUI (`KaiTheme`, `BaseKaiPanel`, `KaiButton`, `RoundedCardPanel`, `AccentCardPanel`, `SidebarPanel`, `HeroBannerPanel`, `StepIndicatorBar`); mengimplementasikan `LoginFrame`, `MainDashboardFrame` (orkestrasi `CardLayout`, simulasi tanggal, logout), `HomePanel`, serta alur 3 langkah pemesanan (`SearchSchedulePanel`, `PassengerFormPanel`, `ReviewPaymentPanel`); mengimplementasikan `AuthService` (login & register ke MLL-02) serta integrasi form penumpang dan kalkulasi pembayaran/kembalian. |
| **Muhammad Nusyaa Alfindy** (`108082500019`) | Panel Manajemen Tiket, Jadwal, Statistik & Dokumentasi/Pengujian | Membangun panel tampilan daftar, tabel, dan kartu yang terstruktur (`AllSchedulePanel`, `CartPanel`, `MyTicketsPanel`, `HistoryPanel`, `StatistikPanel`) beserta komponen pendukung (`KaiTable`, `KpiCardPanel`, `BarChartPanel`, `ETicketDialog`); mengimplementasikan `StatistikService` (agregasi kereta jadwal terbanyak di MLL-00 dan tujuan terpopuler di MLL-02); melakukan pengujian manual skenario end-to-end, pengambilan screenshot GUI, dan penyusunan dokumen laporan. |

---

## 5. Rancangan Tampilan Aplikasi (Java Swing) & Pemetaan Class/Method

### 5.1 Halaman Login & Registrasi (`LoginFrame`)
**[Area Screenshot Tampilan GUI Java Swing — Login & Registrasi]**
- **Gambaran Umum:** Halaman awal saat aplikasi dijalankan. Terdiri dari panel branding KAI Jawa Timur di sebelah kiri dan kartu tab *Masuk* / *Daftar Akun Baru* di sebelah kanan (dilengkapi informasi akun demo).
- **Alur Proses:** `KeretaApiKetintang.main()` memanggil `DataLoader.loadAllData(...)` untuk memuat 7 file CSV ke Graph, MLL-00, BST, dan MLL-02. Saat pengguna menekan Masuk/Daftar, sistem memvalidasi kredensial melalui `AuthService`. Jika registrasi berhasil, akun masuk ke MLL-02 dan kembali ke tab Masuk; jika login valid, `MainDashboardFrame` dibuka.
- **Class & Method:** `DataLoader.loadAllData()`, `AuthService.login()`, `AuthService.register()`, `MLLPemesanan.cariUser()`, `MLLPemesanan.cariUserByUsername()`, `MLLPemesanan.insertFirstUser()`.
- **Struktur Data:** MLL-02 (Parent List `UserNode`).

### 5.2 Dashboard Utama & Beranda (`MainDashboardFrame` & `HomePanel`)
**[Area Screenshot Tampilan GUI Java Swing — Beranda & Sidebar]**
- **Gambaran Umum:** `MainDashboardFrame` mengelola navigasi sidebar (7 menu + badge jumlah keranjang + tombol **Simulasi Tanggal Hari Ini** + **Logout**) dan `HeroBannerPanel`. Halaman default `HomePanel` menampilkan 4 kartu KPI (Stasiun, Jadwal Aktif, Keranjang Belum Bayar, Tiket Aktif), 2 kartu layanan utama (**Kereta Lokal Jawa Timur** dan **Kereta Antarkota**), serta pintasan cepat.
- **Alur Proses:** Klik salah satu kartu layanan akan langsung membuka `SearchSchedulePanel` dengan tipe layanan terpilih. Fitur Simulasi Tanggal memperbarui `tanggalSimulasi` pada `MyTicketsPanel`, `SearchSchedulePanel`, dan `HomePanel` untuk menguji tiket `H+1`.
- **Class & Method:** `GraphStasiun.hitungJumlahStasiun()`, `BSTJadwal.countNodes()`, `BookingService.getTiketAktif()`, `MainDashboardFrame.tampilkanHalaman()`.
- **Struktur Data:** Graph + BST + MLL-02.

### 5.3 Semua Jadwal Kereta (`AllSchedulePanel`)
**[Area Screenshot Tampilan GUI Java Swing — Semua Jadwal Kereta]**
- **Gambaran Umum:** Menampilkan 3 KPI BST (Total Jadwal, Keberangkatan Terawal, Keberangkatan Termalam), bar filter tipe & pencarian, serta tabel seluruh jadwal keberangkatan terurut dari pagi hingga malam.
- **Alur Proses:** Memanggil traversal *In-Order* pada BST beserta `getMin()`, `getMax()`, dan `countNodes()`.
- **Class & Method:** `ScheduleService.getSemuaJadwal()`, `BSTJadwal.inOrderAll()`, `BSTJadwal.getMin()`, `BSTJadwal.getMax()`, `BSTJadwal.countNodes()`.
- **Struktur Data:** BST + MLL-00.

### 5.4 Detail Perjalanan & Hasil Pencarian Jadwal (`SearchSchedulePanel`)
**[Area Screenshot Tampilan GUI Java Swing — Cari & Pesan Jadwal]**
- **Gambaran Umum:** Langkah 1 dari 3 (*StepIndicatorBar*). Pengguna memilih tipe layanan (Lokal Jatim / Antarkota), stasiun keberangkatan & tujuan (dilengkapi tombol tukar stasiun), tanggal berangkat, dan jumlah penumpang, lalu menekan **Cari Jadwal Kereta**.
- **Alur Proses:** `ScheduleService.getStasiunByTipe()` mengisi dropdown stasiun. Saat dicari, BST ditelusuri secara *In-Order*, rute divalidasi di `GraphStasiun`, lalu `hitungDetailPerjalanan()` menghitung jam berangkat di stasiun asal, jam tiba, durasi, dan jarak (km). Kartu jadwal menampilkan status **Tersedia** atau **Stok Habis**.
- **Class & Method:** `ScheduleService.getStasiunByTipe()`, `ScheduleService.cariJadwalByRute()`, `ScheduleService.hitungDetailPerjalanan()`, `ScheduleService.isStokTersedia()`, `BSTJadwal.inOrderFilterRute()`, `GraphStasiun.hitungEstimasiRute()`.
- **Struktur Data:** BST + Graph + MLL-00.

### 5.5 Form Data Penumpang (`PassengerFormPanel`)
**[Area Screenshot Tampilan GUI Java Swing — Form Data Penumpang]**
- **Gambaran Umum:** Langkah 2 dari 3. Menampilkan ringkasan kereta/rute/total harga dan form input dinamis sebanyak `N` penumpang (Nama Lengkap, NIK 8–20 digit, No. Telepon 8–15 digit), dengan tombol *Isi dari Akun* untuk penumpang #1 dan tombol *Kembali ke Jadwal*.
- **Alur Proses:** Saat menekan **Lanjut ke Review Pemesanan**, sistem memvalidasi seluruh input, lalu `BookingService.buatPesanan()` menahan (mengurangi) `stokTiket` pada `JadwalNode` dan menyisipkan `PesananNode` berstatus `BELUM_BAYAR` beserta linked list `PenumpangNode` ke `MLL-02`.
- **Class & Method:** `BookingService.validasiDataPenumpang()`, `BookingService.buatPesanan()`, `MLLPemesanan.insertLastPesanan()`, `PesananNode.tambahPenumpang()`.
- **Struktur Data:** MLL-02 (Relation List + Linked List Penumpang) + MLL-00 (update `stokTiket`).

### 5.6 Review Pemesanan & Pembayaran (`ReviewPaymentPanel`)
**[Area Screenshot Tampilan GUI Java Swing — Review & Pembayaran]**
- **Gambaran Umum:** Langkah 3 dari 3. Menampilkan banner peringatan stok ditahan, ringkasan perjalanan, daftar seluruh penumpang, dan panel pembayaran manual di sisi kanan (termasuk tombol nominal cepat *Uang Pas*, `+50.000`, `+100.000`, dan preview kembalian).
- **Alur Proses (3 Aksi):**
  1. **Bayar Sekarang:** `BookingService.prosesBayar()` memvalidasi `uangInput >= totalHarga`. Jika cukup, hitung kembalian, ubah status ke `LUNAS`, tampilkan modal **E-Ticket (`ETicketDialog`)**, lalu arahkan ke `MyTicketsPanel`.
  2. **Bayar Nanti:** Pesanan tetap berstatus `BELUM_BAYAR` dan pengguna diarahkan ke `CartPanel`.
  3. **Cancel Booking:** `BookingService.cancelBooking()` mengembalikan `stokTiket += jumlahTiket`, menghapus node dari `MLL-02`, dan kembali ke `SearchSchedulePanel`.
- **Class & Method:** `BookingService.getPesananBelumBayar()`, `BookingService.prosesBayar()`, `BookingService.cancelBooking()`, `MLLPemesanan.getPesananByUser()`, `MLLPemesanan.cariPesanan()`, `MLLPemesanan.hapusPesanan()`.
- **Struktur Data:** MLL-02 + MLL-00.

### 5.7 Keranjang / Pesanan Belum Dibayar (`CartPanel`)
**[Area Screenshot Tampilan GUI Java Swing — Keranjang Booking]**
- **Gambaran Umum:** Menampilkan 3 KPI (Total Belum Dibayar, Jumlah Pesanan, Total Kursi Ditahan) serta daftar kartu seluruh pesanan milik user yang masih berstatus `BELUM_BAYAR`.
- **Alur Proses:** Pengguna dapat melakukan **Bayar Sekarang** (via dialog input nominal) atau **Cancel Booking** (mengembalikan stok ke jadwal & menghapus dari `MLL-02`) serta otomatis menyinkronkan badge sidebar.
- **Class & Method:** `BookingService.getPesananBelumBayar()`, `BookingService.prosesBayar()`, `BookingService.cancelBooking()`, `MLLPemesanan.getPesananByUser()`, `MLLPemesanan.cariPesanan()`, `MLLPemesanan.hapusPesanan()`.
- **Struktur Data:** MLL-02 + MLL-00.

### 5.8 Tiket Saya (Aktif + Filter) & E-Ticket (`MyTicketsPanel` & `ETicketDialog`)
**[Area Screenshot Tampilan GUI Java Swing — Tiket Saya & Modal E-Ticket]**
- **Gambaran Umum:** Menampilkan daftar kartu tiket berstatus `LUNAS` dengan `tanggalBerangkat >= tanggalSimulasi`, dilengkapi dropdown filter tipe (`Semua`, `Lokal Jatim`, `Antarkota`), pencarian kode/kereta, dan tombol **Lihat E-Ticket** (`ETicketDialog`).
- **Alur Proses:** Tiket yang telah melewati tanggal simulasi (`H+1`) otomatis tidak muncul di sini dan tetap tersimpan pada `HistoryPanel`.
- **Class & Method:** `BookingService.getTiketAktif()`, `MLLPemesanan.getPesananByUser()`.
- **Struktur Data:** MLL-02 + MLL-00.

### 5.9 Riwayat Pembelian (`HistoryPanel`)
**[Area Screenshot Tampilan GUI Java Swing — Riwayat Pembelian]**
- **Gambaran Umum:** Menampilkan 3 KPI (Total Transaksi Lunas, Total Tiket Dibeli, Total Pengeluaran), filter tipe & pencarian, tabel riwayat seluruh transaksi `LUNAS` (termasuk yang sudah lewat), dan tombol **Lihat Detail Transaksi**.
- **Class & Method:** `BookingService.getRiwayatTiket()`, `MLLPemesanan.getPesananByUser()`.
- **Struktur Data:** MLL-02 + MLL-00.

### 5.10 Statistik Operasional (`StatistikPanel`)
**[Area Screenshot Tampilan GUI Java Swing — Statistik Operasional]**
- **Gambaran Umum:** Menampilkan 4 kartu KPI (Jadwal Terbanyak, Tujuan Terpopuler, Total Armada, Total Transaksi Lunas), 2 grafik batang (`BarChartPanel`), dan tabel distribusi jadwal per kereta.
- **Class & Method:** `StatistikService.keretaJadwalTerbanyak()`, `StatistikService.tujuanTerpopuler()`, `StatistikService.getRankingTujuan()`, `MLLKeretaJadwal.hitungJadwalPerKereta()`.
- **Struktur Data:** MLL-00 + MLL-02 + Graph.

### 5.11 Ringkasan Matriks Pemetaan Menu, Class, Method, dan Struktur Data

| Menu / Fitur | Panel GUI | Service / Loader | Method ADT yang Dipanggil | Struktur Data |
| :--- | :--- | :--- | :--- | :--- |
| Inisialisasi 7 CSV | — (`KeretaApiKetintang`) | `DataLoader.loadAllData()` | `tambahStasiun()`, `tambahJalur()`, `insertFirstKereta()`, `insertLastJadwal()`, `insertNode()`, `insertFirstUser()`, `insertLastPesanan()`, `tambahPenumpang()` | Graph, MLL-00, BST, MLL-02 |
| Login & Register | `LoginFrame` | `AuthService` | `cariUser()`, `cariUserByUsername()`, `insertFirstUser()` | MLL-02 (Parent) |
| Beranda & KPI | `HomePanel` | `BookingService` | `hitungJumlahStasiun()`, `countNodes()`, `getPesananByUser()` | Graph, BST, MLL-02 |
| Semua Jadwal | `AllSchedulePanel` | `ScheduleService` | `inOrderAll()`, `getMin()`, `getMax()`, `countNodes()` | BST + MLL-00 |
| Cari Jadwal Rute | `SearchSchedulePanel` | `ScheduleService` | `getSemuaStasiun()`, `inOrderFilterRute()`, `hitungEstimasiRute()` | BST + Graph + MLL-00 |
| Pemesanan & Penumpang | `PassengerFormPanel` | `BookingService` | `insertLastPesanan()`, `tambahPenumpang()`, update `stokTiket` | MLL-02 + MLL-00 |
| Review & Pembayaran | `ReviewPaymentPanel` | `BookingService` | `cariPesanan()`, `hapusPesanan()`, validasi uang, ubah status `LUNAS`, kembalikan `stokTiket` | MLL-02 + MLL-00 |
| Keranjang Booking | `CartPanel` | `BookingService` | `getPesananBelumBayar()` → `getPesananByUser()`, `cariPesanan()`, `hapusPesanan()`, kembalikan `stokTiket` | MLL-02 + MLL-00 |
| Tiket Saya & Riwayat | `MyTicketsPanel`, `HistoryPanel` | `BookingService` | `getPesananByUser()`, filter status `LUNAS` & tanggal `>= hariIni` | MLL-02 + MLL-00 |
| Statistik Operasional | `StatistikPanel` | `StatistikService` | `hitungJadwalPerKereta()`, `getSemuaPesanan()`, `cariStasiun()` | MLL-00 + MLL-02 + Graph |

---

## 6. Diagram Sistem (Flowchart & Class Diagram)

Seluruh diagram tersedia dalam format sumber **Mermaid (`.mmd`)** (untuk referensi pembuatan manual di Visual Paradigm) sekaligus gambar **PNG** di folder `doc/`:

### 6.1 Flowchart Alur Aplikasi
- Sumber Mermaid: [`doc/flow_app.mmd`](flow_app.mmd)
- Gambar: [`doc/Flow APP.png`](Flow%20APP.png)

![Flowchart Alur Aplikasi](Flow%20APP.png)

Flowchart menggambarkan alur lengkap aplikasi GUI aktual mulai dari pemuatan 7 file CSV oleh `DataLoader`, autentikasi Login/Register di `LoginFrame`, navigasi `MainDashboardFrame` (Beranda `HomePanel`, Sidebar 7 menu, Simulasi Tanggal, dan Logout), 3 tahap pemesanan (`SearchSchedulePanel` → `PassengerFormPanel` → `ReviewPaymentPanel` dengan 3 aksi: Bayar Sekarang + modal E-Ticket, Bayar Nanti ke Keranjang, atau Cancel Booking), hingga pengelolaan `CartPanel`, `MyTicketsPanel`, `HistoryPanel`, dan `StatistikPanel`.

### 6.2 Class Diagram — Core, ADT, & Service (Infrastructure, Application, & Domain Layer)
- Sumber Mermaid: [`doc/class_diagram_core.mmd`](class_diagram_core.mmd)
- Gambar: [`doc/Class Diagram - Core & ADT.png`](Class%20Diagram%20-%20Core%20%26%20ADT.png)

![Class Diagram Core & ADT](Class%20Diagram%20-%20Core%20%26%20ADT.png)

Class Diagram inti menerapkan **Arsitektur Berlapis (*Layered Architecture*)** yang memisahkan **Infrastructure Layer** (`KeretaApiKetintang`, `DemoADTTest`, `DataLoader`), **Application Layer** (`AuthService`, `ScheduleService`, `BookingService`, `StatistikService`), **Domain ADT Layer** (`GraphStasiun`, `MLLKeretaJadwal`, `BSTJadwal`, `MLLPemesanan`), dan **Domain Model Nodes** (8 kelas Node). `JadwalNode` berperan sebagai simpul penghubung utama yang direferensikan secara bersamaan oleh MLL-00, BST, dan MLL-02.

### 6.3 Class Diagram — Arsitektur GUI Java Swing (Presentation Layer → Application Layer)
- Sumber Mermaid: [`doc/class_diagram_gui.mmd`](class_diagram_gui.mmd)
- Gambar: [`doc/Class Diagram - GUI.png`](Class%20Diagram%20-%20GUI.png)

![Class Diagram GUI](Class%20Diagram%20-%20GUI.png)

Class Diagram GUI memetakan **Presentation Layer** secara utuh: entry point `KeretaApiKetintang`, navigasi antar-frame (`LoginFrame` ↔ `MainDashboardFrame`), komposisi `SidebarPanel` dan `HeroBannerPanel`, pewarisan polimorfik 9 panel halaman dari abstract class `BaseKaiPanel`, modal `ETicketDialog`, komponen `gui.component`, serta arah dependensi dari Presentation Layer menuju **Application Layer** (`AuthService`, `ScheduleService`, `BookingService`, `StatistikService`).

---

## 7. Dataset Eksternal (7 File CSV) dan Sumber Data

### 7.1 Daftar File CSV di Folder `data/`

#### A. Data Master (4 File CSV Tetap)
1. **`stasiun.csv` (20 baris):** 20 stasiun utama di wilayah Jawa Timur (Lingkar Daop 8 Surabaya & Daop 7 Madiun, koridor Probolinggo–Jember) serta stasiun utama lintas antarkota Jawa (Madiun, Solo Balapan, Yogyakarta, Bandung, Gambir).
   - Kolom: `kode_stasiun,nama_stasiun,kota`
2. **`jalur_rel.csv` (20 baris):** 20 segmen jalur rel dua arah yang menghubungkan stasiun-stasiun tersebut beserta bobot jarak (km) dan estimasi waktu tempuh (menit).
   - Kolom: `stasiun_asal,stasiun_tujuan,jarak_km,estimasi_menit`
3. **`kereta.csv` (7 baris):** 7 layanan kereta api yang terdiri dari 3 layanan **Lokal Jatim** (CL Dhoho, CL Penataran, CL Tumapel) dan 4 layanan **Antarkota** (KA Sancaka, KA Argo Wilis, KA Gajayana, KA Probowangi).
   - Kolom: `kode_kereta,nama_kereta,tipe_kereta`
4. **`jadwal.csv` (18 baris):** 18 jadwal operasional harian (pagi hingga malam) lengkap dengan jam mulai, harga tiket, stok awal, dan urutan kode stasiun yang dilalui (dipisahkan titik koma `;`).
   - Kolom: `id_jadwal,kode_kereta,jam_berangkat,harga_tiket,stok_awal,urutan_rute`

#### B. Data Dummy Awal (3 File CSV Transaksi & Akun)
5. **`users.csv` (5 baris):** 5 akun pengguna awal untuk pengujian (`doni`, `daffa`, `alvin`, `budi`, `siti`).
   - Kolom: `id_user,username,password,nama_lengkap`
6. **`pesanan.csv` (14 baris):** 14 transaksi pemesanan dummy (campuran status `LUNAS` dan `BELUM_BAYAR`, serta variasi tanggal untuk pengujian filter tiket aktif `H+1` dan statistik tujuan terpopuler).
   - Kolom: `kode_booking,id_user,id_jadwal,tanggal_berangkat,stasiun_naik,stasiun_turun,jumlah_tiket,total_harga,uang_dibayar,kembalian,status_bayar`
7. **`penumpang.csv` (25 baris):** 25 data detail penumpang yang berelasi dengan `pesanan.csv` melalui `kode_booking`.
   - Kolom: `kode_booking,nama_penumpang,nik,no_telp`

### 7.2 Ringkasan Sampel Data Stasiun & Jalur Rel (`jalur_rel.csv`)

| Segmen Jalur | Stasiun Asal | Stasiun Tujuan | Jarak (km) | Estimasi (menit) |
| :--- | :--- | :--- | :---: | :---: |
| Lingkar Barat Jatim | SB (Surabaya Kota) | SGU (Surabaya Gubeng) | 3.5 | 10 |
| Lingkar Barat Jatim | SGU (Surabaya Gubeng) | WO (Wonokromo) | 4.5 | 10 |
| Lingkar Barat Jatim | WO (Wonokromo) | MR (Mojokerto) | 49.0 | 55 |
| Lingkar Barat Jatim | MR (Mojokerto) | JG (Jombang) | 24.0 | 30 |
| Lingkar Barat Jatim | JG (Jombang) | KTS (Kertosono) | 16.0 | 25 |
| Lingkar Selatan Jatim | KTS (Kertosono) | KD (Kediri) | 28.0 | 40 |
| Lingkar Selatan Jatim | KD (Kediri) | TA (Tulungagung) | 30.0 | 45 |
| Lingkar Selatan Jatim | TA (Tulungagung) | BL (Blitar) | 33.0 | 45 |
| Lingkar Timur Jatim | BL (Blitar) | ML (Malang) | 76.0 | 120 |
| Lingkar Timur Jatim | ML (Malang) | LW (Lawang) | 18.0 | 25 |
| Lingkar Timur Jatim | LW (Lawang) | BG (Bangil) | 30.0 | 35 |
| Lingkar Timur Jatim | BG (Bangil) | SDA (Sidoarjo) | 21.0 | 30 |
| Lingkar Timur Jatim | SDA (Sidoarjo) | WO (Wonokromo) | 19.0 | 25 |
| Lintas Timur Jatim | BG (Bangil) | PB (Probolinggo) | 55.0 | 55 |
| Lintas Timur Jatim | PB (Probolinggo) | JR (Jember) | 96.0 | 110 |
| Lintas Antarkota | KTS (Kertosono) | MN (Madiun) | 69.0 | 55 |
| Lintas Antarkota | MN (Madiun) | SLO (Solo Balapan) | 97.0 | 75 |
| Lintas Antarkota | SLO (Solo Balapan) | YK (Yogyakarta) | 59.0 | 45 |
| Lintas Antarkota | YK (Yogyakarta) | BD (Bandung) | 428.0 | 390 |
| Lintas Antarkota | YK (Yogyakarta) | GMR (Gambir) | 512.0 | 370 |

### 7.3 Sumber Referensi Data Kereta Api
1. **Direktorat Jenderal Perkeretaapian (DJKA) Kementerian Perhubungan RI & PT Kereta Api Indonesia (Persero):** Grafik Perjalanan Kereta Api (GAPEKA) Pulau Jawa sebagai rujukan resmi penomoran kereta antarkota (`KA Sancaka`, `KA Argo Wilis`, `KA Gajayana`, `KA Probowangi`), rute lintas selatan/tengah Jawa, serta jam keberangkatan dasar (https://kai.id dan https://djka.dephub.go.id).
2. **PT Kereta Commuter Indonesia (KAI Commuter) Wilayah 8 Surabaya:** Jadwal Resmi Commuter Line Wilayah 8 Surabaya sebagai rujukan resmi pola perjalanan memutar (*loop line*) dan jadwal keberangkatan `Commuter Line Dhoho`, `Commuter Line Penataran`, serta `Commuter Line Tumapel` (https://commuterline.id).
3. **Daftar Stasiun & Lintas Kereta Api Indonesia (PT KAI Daop 7 Madiun & Daop 8 Surabaya):** Rujukan kode singkatan resmi stasiun (`SB`, `SGU`, `WO`, `SDA`, `BG`, `LW`, `ML`, `BL`, `TA`, `KD`, `KTS`, `JG`, `MR`, `MN`, `SLO`, `YK`, `BD`, `GMR`, `PB`, `JR`) serta estimasi jarak kilometer lintas jalur rel antar stasiun.
4. **Catatan Akademik (Simplifikasi Dataset):** Untuk menjaga kompleksitas Graph tetap proporsional dalam skala Tugas Besar, stasiun-stasiun kecil/halte antara pada jalur lokal dan antarkota dikelompokkan ke stasiun persinggahan utama, sedangkan bobot waktu tempuh segmen merupakan estimasi rata-rata operasional gabungan kereta lokal dan antarkota termasuk waktu berhenti stasiun. Data akun user, pesanan, dan penumpang awal bersifat data dummy untuk keperluan pengujian aplikasi.

