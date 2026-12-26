# PANDUAN BELAJAR CODEBASE & PERSIAPAN RESPONSI
## Tugas Besar Struktur Data — Aplikasi Kereta Api Ketintang (KAI Jawa Timur)

Dokumen ini disusun khusus sebagai **buku saku belajar kelompok** agar seluruh anggota (**Aidil**, **Daffa**, dan **Alfin**) paham luar-dalam terhadap struktur data, alur kode, dan siap menjawab pertanyaan *live* maupun *pertanyaan jebakan* dari dosen/asprak saat responsi.

---

## 1. Pembagian Fokus Materi ADT & Codebase per Anggota

Meskipun **setiap anggota wajib paham konsep dasar semua ADT**, pembagian fokus berikut disusun agar beban belajar proporsional dan saat responsi kalian bisa saling *back-up* dengan cepat:

| Anggota | Level Fokus | ADT & Logika Inti yang Dikuasai Mendalam | File Kode yang Wajib Dikuasai |
| :--- | :--- | :--- | :--- |
| **Aidil Fitrah Romadhoni** (`108082500018`) | Inti & Kompleksitas Tinggi | • **Graph (`GraphStasiun`)**: adjacency list dua arah & algoritma rute Loop Line (`hitungEstimasiRute`)<br>• **BST (`BSTJadwal`)**: rekursi `insertRec`, `deleteRec` 3 kasus (*in-order successor*), `inOrderFilterRute`<br>• Integrasi 7 CSV (`DataLoader`), alur `ScheduleService` & `BookingService`, serta `DemoADTTest` | `GraphStasiun.java`, `BSTJadwal.java`, `DataLoader.java`, `ScheduleService.java`, `BookingService.java`, `KeretaApiKetintang.java`, `DemoADTTest.java` |
| **Daffa Rendra Anggara Putra Basuki** (`108082500025`) | Menengah–Tinggi | • **MLL-02 (`MLLPemesanan`)**: parent `UserNode` (`insertFirst`), relasi terpisah `PesananNode` (`insertLast`), sub-list `PenumpangNode`, `cekRelasi`, `hapusPesanan`, `hapusUser`<br>• Mekanisme penahanan stok (*stock hold*) & pembayaran<br>• Kerangka GUI (`LoginFrame`, `MainDashboardFrame`, `HomePanel`, Booking Wizard 3 langkah) | `MLLPemesanan.java`, `UserNode.java`, `PesananNode.java`, `PenumpangNode.java`, `AuthService.java`, `LoginFrame.java`, `MainDashboardFrame.java`, `HomePanel.java`, `SearchSchedulePanel.java`, `PassengerFormPanel.java`, `ReviewPaymentPanel.java` |
| **Muhammad Nusyaa Alfindy** (`108082500019`) | Dasar & Terstruktur | • **MLL-00 (`MLLKeretaJadwal`)**: parent `KeretaNode` (`insertFirst`) → child `JadwalNode` (`insertLast`), `cariKereta`, `cariJadwal`, `hitungJadwalPerKereta`, `hapusJadwal`, `hapusKereta`<br>• **Operasi Dasar BST**: `inOrderAll()` (urut pagi→malam), `getMin()`, `getMax()`, `countNodes()`<br>• **Statistik (`StatistikService`)**: kereta jadwal terbanyak & Selection Sort tujuan terpopuler<br>• Panel baca/tabel/kartu (`AllSchedule`, `Cart`, `MyTickets`, `History`, `Statistik`) | `MLLKeretaJadwal.java`, `KeretaNode.java`, `JadwalNode.java`, `StatistikService.java`, `AllSchedulePanel.java`, `CartPanel.java`, `MyTicketsPanel.java`, `HistoryPanel.java`, `StatistikPanel.java` |

### Materi Wajib Hafal Bersama (Semua Anggota — 5 Menit Baca!)
1. **Ada 4 ADT manual di proyek ini:** `GraphStasiun` (Graph berbobot), `MLLKeretaJadwal` (MLL-00), `MLLPemesanan` (MLL-02), dan `BSTJadwal` (BST).
2. **Kenapa ada 2 MLL?**
   - **MLL-00 (1-to-Many):** 1 Kereta punya banyak Jadwal, dan 1 Jadwal hanya milik 1 Kereta (`KeretaNode` → `firstJadwal` → `JadwalNode`).
   - **MLL-02 (Many-to-Many):** 1 User bisa pesan banyak Jadwal, dan 1 Jadwal bisa dipesan banyak User, dihubungkan lewat list relasi terpisah `PesananNode`.
3. **Kenapa `JadwalNode` adalah simpul penghubung utama (*shared reference*)?**
   - Objek `JadwalNode` yang sama persis di memori ditunjuk oleh 3 struktur data sekaligus: child list **MLL-00**, `dataJadwal` di **BST**, dan pointer `jadwal` di **MLL-02 (`PesananNode`)**.
   - **Efeknya:** Begitu `BookingService.buatPesanan()` mengurangi `jadwal.stokTiket -= jumlahTiket`, stok di BST, MLL-00, dan GUI otomatis ikut berkurang tanpa perlu update ulang 3 kali!
4. **Key BST:** `jamBerangkatMenit` (`int`, jumlah menit sejak `00:00`, misal `08:10` = `8 * 60 + 10 = 490`). Jika jam sama persis, pakai *tie-breaker* `idJadwal` (`compareKey`) supaya tidak ada jadwal yang tertimpa.
5. **Cara Demo Live Operasi Wajib ADT:** Jalankan `DemoADTTest.java` (`java -cp target/classes com.kai.ketintang.DemoADTTest`) untuk langsung membuktikan Graph, MLL-00, MLL-02, BST 3 kasus `deleteNode()`, dan traversal `In-Order` / `Pre-Order` / `Post-Order`.

---

## 2. Bedah Logika Struktur Data (Step-by-Step)

### 2.1 MLL-00 (`MLLKeretaJadwal`) — Fokus Utama: Alfin (Wajib Paham Semua)

**Gambaran Memori:**
```text
firstKereta
   │
   ▼
[KeretaNode: CL-01] ──next──▶ [KeretaNode: KA-01] ──next──▶ null
   │ firstJadwal                  │ firstJadwal
   ▼                              ▼
[JadwalNode: JDW-01]           [JadwalNode: JDW-12]
   │ next                         │ next
   ▼                              ▼
[JadwalNode: JDW-02]            null
   │ next
   ▼
  null
```
*(Setiap `JadwalNode` juga punya back-pointer `parentKereta` yang menunjuk balik ke `KeretaNode` pemiliknya.)*

**Logika Method Kunci:**
- **`insertFirstKereta(KeretaNode baru)`** → Cara insert Parent = **Insert First**:
  1. Cek apakah `cariKereta(baru.kodeKereta) == null` (cegah duplikat).
  2. `baru.next = this.firstKereta;` lalu `this.firstKereta = baru;`.
- **`insertLastJadwal(String kodeKereta, JadwalNode baru)`** → Cara insert Child = **Insert Last** *(syarat Tubes: cara insert parent & child harus berbeda!)*:
  1. Cari parent pakai `KeretaNode parent = cariKereta(kodeKereta)`.
  2. Jika ketemu & `idJadwal` belum ada: set `baru.parentKereta = parent`.
  3. Jika `parent.firstJadwal == null`, taruh di awal. Jika tidak, jalan pakai `while (curr.next != null)` sampai ujung lalu `curr.next = baru`.
- **`hitungJadwalPerKereta(String kodeKereta)`**: Cari parent, lalu hitung semua node di `parent.firstJadwal` sampai `null`. Method ini dipakai langsung oleh `StatistikService.keretaJadwalTerbanyak()`.
- **`hapusKereta(String kodeKereta)`**: Cari parent dengan 2 pointer (`curr` dan `prev`), putus seluruh child-nya (`curr.firstJadwal = null`), lalu lepas `curr` dari linked list parent (`prev.next = curr.next` atau `firstKereta = curr.next`).
- **`hapusJadwal(String idJadwal)`**: Loop setiap kereta (`k`), lalu di dalam tiap kereta cari `idJadwal` dengan `curr` & `prev` menggunakan flag `boolean ketemu = false` (tanpa `break`!).

---

### 2.2 MLL-02 (`MLLPemesanan`) — Fokus Utama: Daffa (Wajib Paham Semua)

**Gambaran Memori:**
```text
Parent List (firstUser) — InsertFirst:
[UserNode: doni] ──next──▶ [UserNode: daffa] ──next──▶ null
        ▲
        │ user (pointer)
Relation List (firstPesanan) — InsertLast:
[PesananNode: KAI-0001] ──next──▶ [PesananNode: KAI-0002] ──next──▶ null
   │ jadwal (pointer)      │ firstPenumpang (Sub-List InsertLast)
   ▼                       ▼
[JadwalNode di MLL-00]   [PenumpangNode #1] ──next──▶ [PenumpangNode #2] ──▶ null
```

**Logika Method Kunci:**
- **`insertFirstUser(UserNode baru)`** → Parent dimasukkan di depan (*Insert First*).
- **`insertLastPesanan(PesananNode baru)`** → Relasi dimasukkan di belakang (*Insert Last*).
- **Alur Penahanan Stok (*Stock Hold*) & Cancel Booking (`BookingService`)**:
  1. Saat `buatPesanan(...)`:
     - Cek `jadwal.stokTiket >= jumlahTiket` dan validasi semua input penumpang.
     - **Tahan stok:** `jadwal.stokTiket = jadwal.stokTiket - jumlahTiket;`.
     - Buat `PesananNode` dengan `statusBayar = "BELUM_BAYAR"`.
     - Masukkan semua penumpang lewat `pesananBaru.tambahPenumpang(nama, nik, telp)` (singly linked list *insertLast* di `firstPenumpang`).
     - Simpan ke MLL-02 via `mllPesan.insertLastPesanan(pesananBaru)`.
  2. Saat `cancelBooking(mllPesan, kodeBooking)`:
     - Cari `PesananNode target = mllPesan.cariPesanan(kodeBooking)`.
     - Pastikan statusnya masih `"BELUM_BAYAR"`.
     - **Kembalikan stok:** `target.jadwal.stokTiket = target.jadwal.stokTiket + target.jumlahTiket;`.
     - Hapus node pesanan dari MLL-02: `mllPesan.hapusPesanan(kodeBooking)`.
  3. Saat `prosesBayar(mllPesan, kodeBooking, uangInput)`:
     - Return `-1` jika pesanan tidak ada / sudah `LUNAS`.
     - Return `-2` jika `uangInput < target.totalHarga`.
     - Jika cukup: hitung `kembalian = uangInput - target.totalHarga`, simpan `uangDibayar` & `kembalian`, ubah `statusBayar = "LUNAS"`, lalu return `kembalian`.
- **`hapusUser(String idUser)`**: Hapus dulu **semua** `PesananNode` milik user tersebut di `firstPesanan`, baru hapus `UserNode`-nya di `firstUser` (mencegah *dangling pointer*).

---

### 2.3 Binary Search Tree (`BSTJadwal`) — Fokus Utama: Aidil (Dasar: Alfin)

**Gambaran Memori:**
```text
                  [480 / 08:00]
                 /             \
         [360 / 06:00]     [600 / 10:00]
          /        \        /         \
      [300]      [420]   [540]       [720]
                    \
                   [450]
```
- **Aturan BST:** Semua node di **subtree kiri** memiliki key **lebih kecil** dari parent; semua node di **subtree kanan** memiliki key **lebih besar** dari parent.
- **`compareKey(jamA, idA, jamB, idB)`**: Bandingkan `jamBerangkatMenit` dulu. Kalau jamnya sama, bandingkan `idJadwal` secara alfabetis agar tidak pernah tabrakan.

**Logika Method Kunci:**
1. **Traversal (Wajib Hafal Urutannya!):**
   - **In-Order (`Left → Root → Right`):** Menghasilkan jadwal **terurut dari jam paling pagi sampai paling malam**! Dipakai oleh `inOrderAll()` (menu Semua Jadwal) dan `inOrderFilterRute()` (menu Cari Jadwal).
   - **Pre-Order (`Root → Left → Right`):** Mencetak root dulu, lalu kiri, lalu kanan.
   - **Post-Order (`Left → Right → Root`):** Mencetak anak-anak dulu, terakhir root.
2. **Min, Max, Height, Count:**
   - **`getMin()`:** Jalan ke `curr.left` terus sampai `curr.left == null` → jadwal paling pagi!
   - **`getMax()`:** Jalan ke `curr.right` terus sampai `curr.right == null` → jadwal paling malam!
   - **`getHeight()`:** Rekursif `1 + max(height(left), height(right))` (0 jika `null`).
   - **`countNodes()`:** Rekursif `1 + count(left) + count(right)` (0 jika `null`).
3. **Delete Node 3 Kasus (`deleteRec`) — Paling Sering Ditanya Asprak!:**
   - **Kasus 1 — Daun (0 anak):** `left == null && right == null` → kembalikan `null` (node langsung hilang).
   - **Kasus 2 — 1 Anak:** Jika `left == null`, kembalikan `current.right`; jika `right == null`, kembalikan `current.left` (anak langsung naik menggantikan parent).
   - **Kasus 3 — 2 Anak:**
     1. Cari **In-Order Successor** = nilai terkecil di **subtree kanan** (`findMinNode(current.right)`). Pada contoh gambar di atas, jika root `480` dihapus, successor-nya adalah `540`.
     2. Salin `successor.keyJamMenit` dan `successor.dataJadwal` ke `current`.
     3. Hapus node `successor` yang asli di `current.right` secara rekursif (`deleteRec(current.right, ...)`).

---

### 2.4 Graph Berbobot (`GraphStasiun`) — Fokus Utama: Aidil

**Gambaran Memori (Adjacency List Manual):**
```text
firstStasiun
   │
   ▼
[StasiunNode: SGU] ──firstEdge──▶ [EdgeNode: -> WO, 4.5km, 10m] ──next──▶ [EdgeNode: -> SB, 3.5km, 10m]
   │ next
   ▼
[StasiunNode: WO]  ──firstEdge──▶ [EdgeNode: -> SGU, 4.5km, 10m] ──next──▶ [EdgeNode: -> MR, 49km, 55m]
```
- **`tambahJalur(asal, tujuan, jarakKm, estimasiMenit)`**: Karena jalur rel dua arah (*undirected*), memanggil `tambahEdgeSatuArah(asal, tujuan, ...)` **dan** `tambahEdgeSatuArah(tujuan, asal, ...)`.
- **Logika Pintar `hitungEstimasiRute(String[] rute, String asal, String tujuan)`:**
  - Kereta Lokal Jatim (CL Dhoho / Penataran) adalah jalur memutar (**Loop Line**), jadi satu stasiun seperti `WO` bisa muncul 2 kali dalam array `ruteStasiun` (di awal dan di akhir!).
  - Karena itu, loop mencari pasangan indeks `(bestAsal, bestTujuan)` di mana `asal` muncul sebelum `tujuan` dengan **jumlah segmen terdekat (`minHop = j - i`)**.
  - Setelah ketemu, dihitung 2 hal dengan menelusuri edge di Graph:
    1. **`offsetMenit`:** akumulasi waktu dari `rute[0]` (stasiun awal kereta) sampai `rute[bestAsal]` (stasiun naik penumpang) → dipakai `ScheduleService` untuk menghitung **jam kereta berangkat di stasiun naik** (`jamBerangkatMenit + offsetMenit`).
    2. **`durasiMenit` & `totalJarak`:** akumulasi waktu & jarak dari `rute[bestAsal]` sampai `rute[bestTujuan]` → dipakai menghitung **estimasi jam tiba** (`jamNaik + durasiMenit`), durasi, dan jarak (km).
  - Jika ada 1 saja segmen yang tidak punya edge di Graph, `jalurValid = false` dan mengembalikan `null`.

---

## 3. Peta Tracing Cepat: Dari Klik GUI → Service → ADT

Gunakan tabel ini jika asprak bertanya *"Kalau tombol X diklik, kode mana yang dieksekusi?"*:

| Aksi User di GUI | File GUI | Memanggil Service | Memanggil Method ADT |
| :--- | :--- | :--- | :--- |
| Aplikasi start | `KeretaApiKetintang.main()` | `DataLoader.loadAllData()` | `tambahStasiun`, `tambahJalur`, `insertFirstKereta`, `insertLastJadwal`, `insertNode`, `insertFirstUser`, `insertLastPesanan`, `tambahPenumpang` |
| Klik **Masuk** / **Daftar** | `LoginFrame.java` | `AuthService.login()` / `register()` | `MLLPemesanan.cariUser()` / `insertFirstUser()` |
| Buka **Semua Jadwal** | `AllSchedulePanel.java` | `ScheduleService.getSemuaJadwal()` | `BSTJadwal.inOrderAll()`, `getMin()`, `getMax()`, `countNodes()` |
| Pilih Tipe & Klik **Cari Jadwal** | `SearchSchedulePanel.java` | `ScheduleService.getStasiunByTipe()`, `cariJadwalByRute()`, `hitungDetailPerjalanan()` | `GraphStasiun.getSemuaStasiun()`, `BSTJadwal.inOrderFilterRute()`, `GraphStasiun.hitungEstimasiRute()` |
| Klik **Lanjut ke Review** | `PassengerFormPanel.java` | `BookingService.validasiDataPenumpang()`, `buatPesanan()` | `JadwalNode.stokTiket -= n`, `PesananNode.tambahPenumpang()`, `MLLPemesanan.insertLastPesanan()` |
| Klik **Bayar Sekarang** / **Cancel** | `ReviewPaymentPanel.java` & `CartPanel.java` | `BookingService.getPesananBelumBayar()`, `prosesBayar()`, `cancelBooking()` | `MLLPemesanan.getPesananByUser()`, `cariPesanan()`, `hapusPesanan()`, `JadwalNode.stokTiket += n` |
| Buka **Tiket Saya** / **Riwayat** | `MyTicketsPanel.java`, `HistoryPanel.java` | `BookingService.getTiketAktif()`, `getRiwayatTiket()` | `MLLPemesanan.getPesananByUser()` + perbandingan tanggal string `YYYY-MM-DD` |
| Buka **Statistik** | `StatistikPanel.java` | `StatistikService.keretaJadwalTerbanyak()`, `getRankingTujuan()` | `MLLKeretaJadwal.hitungJadwalPerKereta()`, `MLLPemesanan.getSemuaPesanan()`, `GraphStasiun.cariStasiun()` |

---

## 4. Bank Soal & Jawaban Responsi (Antisipasi Pertanyaan Jebakan)

### Q1: "Kenapa di `MainDashboardFrame` ada `Map<String, BaseKaiPanel>`? Bukannya tidak boleh pakai library koleksi?"
**Jawaban:**
> `Map` di `MainDashboardFrame` **hanya dipakai untuk routing tampilan panel GUI Java Swing (`CardLayout`)** agar perpindahan halaman polimorfik tanpa `if-else` panjang. Seluruh **data bisnis/domain** (stasiun, rel, kereta, jadwal, user, pesanan, penumpang) **100% disimpan di struktur data manual** (Linked List, MLL-00, MLL-02, BST, dan Graph) tanpa memakai `ArrayList`/`HashMap` sama sekali di package `datastructure/` dan `model/`.

### Q2: "Mana bukti tidak pakai variabel global?"
**Jawaban:**
> Buka `KeretaApiKetintang.java` baris 39–49: seluruh objek ADT (`graph`, `mllKereta`, `bstJadwal`, `mllPesan`) dan seluruh Service diinstansiasi sebagai **variabel lokal di dalam `main()`**, lalu dikirimkan lewat parameter konstruktor/method ke `DataLoader`, `LoginFrame`, `MainDashboardFrame`, dan seluruh panel.

### Q3: "Mana bukti tidak ada `break` atau `return` di dalam perulangan?"
**Jawaban:**
> Di seluruh package `datastructure/` dan `service/`, setiap pencarian memakai variabel penanda (seperti `hasil == null` atau `boolean ketemu = false` di kondisi `while (curr != null && !ketemu)`), dan hanya memiliki **satu `return` di akhir method** (single exit point).

### Q4: "Kenapa cara insert parent dan child berbeda?"
**Jawaban:**
> Mengikuti ketentuan Tubes: pada `MLLKeretaJadwal`, parent `KeretaNode` pakai **`insertFirstKereta()`** sedangkan child `JadwalNode` pakai **`insertLastJadwal()`**. Pada `MLLPemesanan`, parent `UserNode` pakai **`insertFirstUser()`** sedangkan relasi `PesananNode` pakai **`insertLastPesanan()`**.

### Q5: "Kalau stok dikurangi di `BookingService`, kenapa tampilan di `AllSchedulePanel` (yang baca dari BST) ikut berkurang?"
**Jawaban:**
> Karena **shared object reference**: objek `JadwalNode` yang disimpan di child list `MLL-00`, di `BSTNode.dataJadwal`, dan di `PesananNode.jadwal` adalah **satu objek yang sama di memori**. Jadi mengubah `jadwal.stokTiket` otomatis tercermin di semua struktur data.

### Q6: "Coba demonstrasikan `BST.deleteNode()` untuk kasus 2 anak dan tunjukkan `Pre-Order` / `Post-Order`-nya sekarang!"
**Jawaban:**
> Langsung jalankan:
> ```powershell
> java -cp target/classes com.kai.ketintang.DemoADTTest
> ```
> Tunjukkan bagian `[4] DEMO BINARY SEARCH TREE`: root `480 (08:00)` punya 2 anak (`360` dan `600`). Saat dihapus, sistem mencari *in-order successor* (`540 / 09:00`, node terkecil di subtree kanan), menggantikan root `480`, lalu menghapus node `540` lama. Terbukti di output *Pre-Order* akhir, root berubah menjadi `09:00(540)` dan *In-Order* tetap terurut naik!

### Q7: "Bagaimana cara kerja tiket aktif yang otomatis hilang setelah hari H (`H+1`)?"
**Jawaban:**
> Format tanggal disimpan sebagai `YYYY-MM-DD` (misal `"2026-12-27"`), sehingga perbandingan leksikografis `p.tanggalBerangkat.compareTo(tglHariIni) >= 0` di `BookingService.getTiketAktif()` akurat menentukan apakah tiket masih aktif. Di GUI ada tombol **Simulasi Tanggal Hari Ini** di sidebar untuk langsung memajukan tanggal dan membuktikan tiket lama hilang dari *Tiket Saya* tapi tetap ada di *Riwayat Pembelian*.

### Q8: "Apa maksud Arsitektur Berlapis (*Layered Architecture*) di laporan kalian?"
**Jawaban singkat (aman untuk Daffa & Alfin):**
> Aplikasi dipisah jadi 4 lapisan supaya rapi dan mudah dikerjakan bertiga: **Presentation** (`gui/` untuk tampilan Swing), **Application** (`service/` untuk logika bisnis seperti cari jadwal & bayar), **Domain** (`datastructure/` & `model/` untuk inti Graph, MLL, BST), dan **Infrastructure** (`loader/` untuk baca 7 file CSV).

### Q9: "Kenapa di `GraphStasiun.hitungEstimasiRute()` pakai pencarian `minHop`?"
**Jawaban:**
> Karena rute Commuter Line Jatim (CL Dhoho & CL Penataran) berupa **Loop Line** (memutar, stasiun awal & akhir sama, misal `SB -> SGU -> WO -> ... -> SDA -> WO -> SGU -> SB`). Tanpa `minHop`, pencarian bisa mengambil jalur memutar yang terlalu jauh alih-alih segmen terpendek yang valid.

### Q10: "Bagaimana cara `StatistikService.getRankingTujuan()` mengurutkan tujuan terpopuler tanpa `Arrays.sort` / `Collections.sort`?"
**Jawaban:**
> Di `StatistikService.java`, kami mengagregasi total tiket berstatus `LUNAS` per `stasiunTurun` ke array manual `kodeUnik[]` dan `totalTiket[]`, lalu mengurutkannya secara menurun (*descending*) menggunakan algoritma **Selection Sort manual**.

---

## 5. Checklist Siap Responsi (15 Menit Sebelum Presentasi)
- [ ] Pastikan `mvn -q compile -Dmaven.compiler.release=21` sukses tanpa error.
- [ ] Uji cepat `java -cp target/classes com.kai.ketintang.DemoADTTest` dan pastikan output 4 ADT muncul rapi.
- [ ] Uji cepat GUI (`KeretaApiKetintang.main()`), login pakai `doni` / `12345`:
  - [ ] Coba **Beranda** → klik **Kereta Lokal Jawa Timur** → cari `SGU` → `ML` → pesan 1 tiket → coba **Bayar Nanti** (cek badge Keranjang naik) → buka **Keranjang** → **Cancel Booking** (cek stok kembali).
  - [ ] Pesan lagi → **Bayar Sekarang** → lihat **Modal E-Ticket** → cek di **Tiket Saya**.
  - [ ] Klik **Simulasi Tanggal Hari Ini** → majukan tanggal ke tahun depan → buktikan tiket pindah/hilang dari *Tiket Saya* tapi tetap ada di *Riwayat Pembelian*.
  - [ ] Buka **Statistik Operasional** → tunjukkan grafik kereta terpadat & tujuan terpopuler.

