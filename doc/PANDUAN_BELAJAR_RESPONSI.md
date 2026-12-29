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

### 2.5 Bedah Kode Baris-per-Baris (Line-by-Line Walkthrough)

Bagian ini membedah **kode Java aslinya baris demi baris** supaya kalian benar-benar paham *apa yang terjadi di memori* saat setiap baris dieksekusi—khususnya bagian tersulit yaitu **BST `deleteRec` (3 kasus)** dan **Graph `hitungEstimasiRute`**.

#### A. Bedah Kode `BSTJadwal.java` — Insert, Search, & **Delete 3 Kasus**

**1. `compareKey` & `insertRec` (Cara menyisipkan node ke kiri / kanan):**
```java
private BSTNode insertRec(BSTNode current, JadwalNode jadwal) {
    BSTNode hasil = current;
    if (current == null) {
        hasil = new BSTNode(jadwal); // Base case: ketemu slot kosong -> buat node baru
    } else {
        int cmp = compareKey(jadwal.jamBerangkatMenit, jadwal.idJadwal,
                current.keyJamMenit, current.dataJadwal.idJadwal);
        if (cmp < 0) {
            current.left = insertRec(current.left, jadwal);   // Lebih pagi -> belok KIRI
        } else if (cmp > 0) {
            current.right = insertRec(current.right, jadwal); // Lebih siang/malam -> belok KANAN
        }
        // Jika cmp == 0 (duplikat persis jam + idJadwal), tidak disisipkan ulang
    }
    return hasil;
}
```
- **Kenapa `current.left = insertRec(current.left, jadwal)`?** Karena saat `current.left` tadinya `null`, rekursi mengembalikan `new BSTNode(jadwal)`, lalu langsung **disambungkan kembali** ke `current.left`!

**2. `deleteRec` — BEDAH TUNTAS 3 KASUS PENGHAPUSAN BST:**
```java
private BSTNode deleteRec(BSTNode current, int jamMenit, String idJadwal) {
    BSTNode hasil = current;
    if (current != null) {
        int cmp = compareKey(jamMenit, idJadwal,
                current.keyJamMenit, current.dataJadwal.idJadwal);
        if (cmp < 0) {
            // Target lebih kecil -> cari & hapus di subtree KIRI
            current.left = deleteRec(current.left, jamMenit, idJadwal);
        } else if (cmp > 0) {
            // Target lebih besar -> cari & hapus di subtree KANAN
            current.right = deleteRec(current.right, jamMenit, idJadwal);
        } else {
            // KETEMU NODE YANG MAU DIHAPUS! (cmp == 0)
            // --- KASUS 1 (Daun / 0 Anak) & KASUS 2 (1 Anak) ---
            if (current.left == null) {
                hasil = current.right; // Kalau daun, right == null -> return null (node terhapus)
                                       // Kalau punya 1 anak kanan -> anak kanan naik menggantikan current
            } else if (current.right == null) {
                hasil = current.left;  // Punya 1 anak kiri -> anak kiri naik menggantikan current
            } else {
                // --- KASUS 3 (2 Anak: punya left DAN right) ---
                // 1) Cari pengganti terbaik: nilai TERKECIL di subtree KANAN (In-Order Successor)
                BSTNode successor = findMinNode(current.right);
                // 2) TIMPA isi node current dengan isi successor (node-nya tidak dibuang, cuma datanya diganti!)
                current.keyJamMenit = successor.keyJamMenit;
                current.dataJadwal = successor.dataJadwal;
                // 3) Hapus node successor yang asli (duplikatnya) di subtree kanan
                current.right = deleteRec(current.right,
                        successor.keyJamMenit, successor.dataJadwal.idJadwal);
            }
        }
    }
    return hasil;
}
```

**Tracing Nyata 3 Kasus (sesuai `DemoADTTest.java`):**
Misal pohon awal:
```text
             480
           /     \
         360     600
        /   \    /  \
      300  420 540  720
             \
             450
```
- **Kasus 1 — Hapus Daun `300`**:
  - `480` (`300 < 480` → kiri) → `360` (`300 < 360` → kiri) → ketemu `300`.
  - `300.left == null`, jadi `hasil = 300.right` (yang juga `null`).
  - `360.left` menerima `null` → node `300` putus & terhapus!
- **Kasus 2 — Hapus 1 Anak `420`** (punya 1 anak kanan `450`):
  - `480` → kiri ke `360` → kanan ke `420` (ketemu!).
  - `420.left == null`, jadi `hasil = 420.right` yaitu node `450`.
  - `360.right` langsung menerima `450` → node `420` hilang, `450` naik menggantikannya!
- **Kasus 3 — Hapus 2 Anak `480`** (punya `left = 360` dan `right = 600`):
  - `480` punya 2 anak → masuk blok `else`!
  - Langkah 1: `findMinNode(480.right)` jalan dari `600` ke kiri terus → dapat **`540`** (*In-Order Successor*). Kenapa harus terkecil di kanan? Karena `540` dijamin **lebih besar dari semua subtree kiri (`360, 450`)** dan **lebih kecil dari sisa subtree kanan (`600, 720`)**, jadi sifat BST tetap sah!
  - Langkah 2: Isi root `480` ditimpa menjadi `540` (sekarang sementara ada dua `540`: di root dan di `600.left`).
  - Langkah 3: Panggil `deleteRec(current.right, 540, ...)` untuk menghapus `540` yang lama di `600.left` (dan karena `540` adalah nilai terkecil, `540` dijamin tidak punya anak kiri → pasti masuk Kasus 1 atau Kasus 2 yang gampang!).
  - Hasil akhir pohon:
```text
             540
           /     \
         360     600
           \        \
           450      720
```

**3. `inOrderAllRec` (Kenapa pakai `int[] index = {0}`?):**
```java
private void inOrderAllRec(BSTNode node, JadwalNode[] hasil, int[] index) {
    if (node != null) {
        inOrderAllRec(node.left, hasil, index);   // 1. Kunjungi semua yg lebih pagi (KIRI)
        hasil[index[0]] = node.dataJadwal;        // 2. Simpan node saat ini (ROOT)
        index[0]++;                               // 3. Geser posisi array +1
        inOrderAllRec(node.right, hasil, index);  // 4. Kunjungi semua yg lebih malam (KANAN)
    }
}
```
- **Kenapa `int[] index` pakai array isi 1 elemen, bukan `int index` biasa?** Di Java, tipe primitif `int` bersifat *pass-by-value* (perubahannya hilang saat kembali dari rekursi). Dengan array `int[] index = {0}`, perubahannya *pass-by-reference* sehingga counter tetap lanjut tanpa perlu **variabel global**!

---

#### B. Bedah Kode `GraphStasiun.java` — Adjacency List & **Algoritma Rute Loop Line**

**1. `tambahJalur` & `tambahEdgeSatuArah` (Kenapa dipanggil 2 kali?):**
```java
public void tambahJalur(String kodeAsal, String kodeTujuan, double jarakKm, int estimasiMenit) {
    StasiunNode nodeAsal = cariStasiun(kodeAsal);
    StasiunNode nodeTujuan = cariStasiun(kodeTujuan);
    if (nodeAsal != null && nodeTujuan != null) {
        tambahEdgeSatuArah(nodeAsal, nodeTujuan, jarakKm, estimasiMenit); // A -> B
        tambahEdgeSatuArah(nodeTujuan, nodeAsal, jarakKm, estimasiMenit); // B -> A
    }
}
```
- Karena rel kereta bisa dilalui dua arah (*undirected graph*), kalau ada rel `SGU <-> WO` (4.5 km, 10 menit), maka `SGU.firstEdge` ditambah edge ke `WO` **dan** `WO.firstEdge` ditambah edge ke `SGU`.

**2. `hitungEstimasiRute(String[] rute, String asal, String tujuan)` — BEDAH 3 TAHAP:**
Misal kereta `CL Dhoho` punya `rute = ["SB", "SGU", "WO", "MR", "JG", "KTS", ..., "SDA", "WO", "SGU", "SB"]` (perhatikan `WO` muncul di indeks `2` dan indeks `13`!). Penumpang mau naik dari `asal = "WO"` ke `tujuan = "JG"`:

```java
// TAHAP 1: Cari pasangan (bestAsal -> bestTujuan) dengan jarak lompatan (hop) terdekat
int bestAsal = -1, bestTujuan = -1, minHop = 999999;
for (int i = 0; i < rute.length; i++) {
    if (rute[i].equalsIgnoreCase(asal)) {           // Ketemu stasiun asal di indeks i
        int j = i + 1;
        boolean ketemuTujuan = false;
        while (j < rute.length && !ketemuTujuan) {  // Cari tujuan SETELAH indeks i (tanpa break!)
            if (rute[j].equalsIgnoreCase(tujuan)) {
                ketemuTujuan = true;
                if ((j - i) < minHop) {             // Simpan kalau jumlah segmen lebih pendek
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
```
- Pada contoh di atas: `i = 2 ("WO")` ketemu `j = 4 ("JG")`, `hop = 2` → tersimpan `bestAsal = 2, bestTujuan = 4`. Saat `i = 13 ("WO")`, tidak ada `"JG"` setelahnya. Jadi ketemu pasangan paling tepat!

```java
// TAHAP 2: Hitung offsetMenit (dari stasiun awal kereta rute[0] ke stasiun naik rute[bestAsal])
int idx = 0;
while (idx < bestAsal && jalurValid) {
    StasiunNode sNow = cariStasiun(rute[idx]);
    EdgeNode edge = cariEdge(sNow, rute[idx + 1]); // Cek apakah rel dari rute[idx] -> rute[idx+1] ada di Graph
    if (edge != null) {
        offsetMenit += edge.estimasiMenit;
        idx++;
    } else {
        jalurValid = false; // Ada segmen rel yang putus -> rute tidak valid!
    }
}
```
- `idx = 0`: `SB -> SGU` (+10 menit)
- `idx = 1`: `SGU -> WO` (+10 menit) → total `offsetMenit = 20` menit. Artinya kalau kereta berangkat dari `SB` jam `05:00`, kereta baru tiba & berangkat dari `WO` jam **`05:20`**!

```java
// TAHAP 3: Hitung durasiMenit & totalJarak (dari stasiun naik bestAsal ke stasiun tujuan bestTujuan)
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
```
- `idx2 = 2`: `WO -> MR` (+55 menit, +49 km)
- `idx2 = 3`: `MR -> JG` (+30 menit, +24 km) → total `durasiMenit = 85` menit (`1j 25m`), `totalJarak = 73 km`.
- Dikembalikan sebagai `int[3] = {offsetMenit, durasiMenit, jarakKmBulat}` = `{20, 85, 73}` ke `ScheduleService.hitungDetailPerjalanan()`.

---

#### C. Bedah Kode `MLLKeretaJadwal.java` (MLL-00) & `MLLPemesanan.java` (MLL-02)

**1. Pola Hapus Node di Linked List tanpa `break` (`hapusKereta` / `hapusPesanan`):**
```java
KeretaNode curr = this.firstKereta;
KeretaNode prev = null;
boolean ketemu = false;
while (curr != null && !ketemu) {        // Berhenti otomatis saat ketemu == true (tanpa break!)
    if (curr.kodeKereta.equalsIgnoreCase(kodeKereta)) {
        ketemu = true;
    } else {
        prev = curr;                     // Simpan node sebelumnya
        curr = curr.next;                // Maju ke node berikutnya
    }
}
if (ketemu) {
    curr.firstJadwal = null;             // Lepas semua child milik kereta ini
    if (prev == null) {
        this.firstKereta = curr.next;    // Yang dihapus adalah node PERTAMA (head)
    } else {
        prev.next = curr.next;           // Yang dihapus di TENGAH atau AKHIR -> lompati curr
    }
}
```
- **Ingat 2 kondisi hapus:**
  - `prev == null` → target adalah elemen pertama (`head`), jadi cukup geser `first = curr.next`.
  - `prev != null` → target di tengah/akhir, jadi sambungkan `prev.next = curr.next`.

**2. Kenapa `MLLPemesanan.hapusUser(idUser)` punya 2 loop?**
```java
// Loop 1: Hapus SEMUA PesananNode milik idUser di firstPesanan terlebih dahulu
// (Jika tidak, akan ada PesananNode yatim yang pointer .user-nya menunjuk ke user yang sudah dihapus!)
while (pCurr != null) {
    if (pCurr.user != null && pCurr.user.idUser.equalsIgnoreCase(idUser)) {
        if (pPrev == null) {
            this.firstPesanan = pCurr.next;
            pCurr = this.firstPesanan;   // pPrev tetap null karena head baru saja digeser
        } else {
            pPrev.next = pCurr.next;
            pCurr = pPrev.next;          // pPrev tetap di posisinya, pCurr maju ke elemen setelah yg dihapus
        }
    } else {
        pPrev = pCurr;
        pCurr = pCurr.next;
    }
}
// Loop 2: Baru hapus UserNode dari firstUser menggunakan pola curr/prev standar
```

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

