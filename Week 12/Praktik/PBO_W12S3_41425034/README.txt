============================================================
       PROGRAM SIMULASI TOYSRENT (PBO WEEK 12)
============================================================

Program ini adalah simulasi layanan penyewaan mainan anak 
bernama ToysRent, dibuat menggunakan bahasa Java dengan konsep 
Pemrograman Berorientasi Objek (PBO) serta mendukung keamanan 
multithreading (thread-safe).


1. CARA MENJALANKAN PROGRAM
------------------------------------------------------------
A. Menjalankan Simulasi Utama (Terminal):
   1. Kompilasi kode program:
      javac -d target/classes src/main/java/com/mycompany/pbo_w12s2_41425034/*.java
   2. Jalankan simulasi:
      java -cp target/classes com.mycompany.pbo_w12s2_41425034.Main

B. Menjalankan Pengujian JUnit 5:
   - Di NetBeans: Klik kanan proyek -> pilih "Test" (Ctrl+F6).
   - Di Terminal:
     powershell -File .\run_tests.ps1
     (atau jalankan via class RunJUnitTests)

C. Di NetBeans IDE:
   - Buka folder proyek ini di NetBeans.
   - Klik "Run Project" (F6) untuk simulasi.
   - Klik "Test Project" (Ctrl+F6) untuk menjalankan pengujian JUnit.


2. ATURAN & KEBUTUHAN SESUAI MODUL PRAKTIKUM
------------------------------------------------------------
1. Kategori & Hirarki:
   - Kategori dapat berjenjang (induk -> anak).
   - Level bertambah otomatis sesuai kedalaman pohon.
   - getJalur() menghasilkan jalur lengkap secara rekursif 
     (contoh: "Motorik Kasar > Rumah-Rumahan > Rumah Lego").

2. Item & Rentang Usia:
   - Tepat memiliki satu kategori.
   - Memiliki batasan usia anak (usiaMin dan usiaMax).
   - Validasi: usiaMin tidak boleh lebih besar dari usiaMax.

3. Barang & Tarif Level & Ulasan:
   - ID barang dibuat otomatis dan unik.
   - Tarif sewa mingguan berbeda untuk tier Bronze, Silver, Gold.
   - Status barang: Tersedia, Dipesan, Disewa.
   - Validasi Ulasan: Hanya anggota yang sedang/pernah menyewa 
     yang diizinkan memberikan review.

4. Anggota, Poin, Tier Dinamis, & Royalti:
   - Poin bertambah saat menitipkan barang (+50 poin) dan saat 
     membayar sewa (+1 poin per Rp10.000 sewa).
   - Level dinamis: Poin >= 300 (Gold), Poin >= 100 (Silver), 
     lainnya (Bronze).
   - Perubahan batas poin (MIN_SILVER/MIN_GOLD) langsung 
     mengubah level anggota secara dinamis.
   - Royalti mitra titip mainan: Bronze = 5%, Silver = 10%, Gold = 15%.
   - Validasi alamat: Nama alamat anggota harus unik (case-insensitive).
   - Validasi chat: Pesan chat tidak boleh kosong.

5. Pemesanan, Pembayaran, & Pembatalan:
   - ID pesanan unik otomatis (PSN-XXXX).
   - Lama sewa minimal 1 bulan (1 bulan = 4 pekan).
   - Validasi: Barang fisik yang sama tidak boleh diduplikasi 
     dalam satu pesanan.
   - Pembayaran hanya bisa dilakukan setelah admin mengonfirmasi 
     ketersediaan barang (status "Menunggu Pembayaran").
   - Pembatalan pesanan melepas reservasi barang kembali ke "Tersedia".

6. Admin, Pengiriman, & Pengembalian:
   - Pengiriman hanya bisa dilakukan jika pesanan sudah dibayar.
   - Pengiriman bertahap didukung (hanya barang yang sudah Disiapkan).
   - Saat barang diterima penyewa, masa sewa mulai aktif dan royalti 
     otomatis ditransfer ke saldo pemilik barang titipan.
   - Pengembalian memproses barang yang jatuh tempo dan melepasnya 
     kembali menjadi "Tersedia".


3. MODIFIKASI KEAMANAN MULTITHREADING (THREAD-SAFETY)
------------------------------------------------------------
1. Generator ID Otomatis yang Thread-Safe:
   Menggunakan AtomicInteger pada Barang, Pemesanan, dan Pengiriman 
   sehingga tidak terjadi race condition / nomor ganda saat dibuat 
   oleh banyak thread bersamaan.

2. Poin dan Saldo Royalti Bebas Lost Update:
   Menggunakan AtomicInteger pada Anggota.poin dan Anggota.saldoRoyalti 
   sehingga 100 transaksi bersamaan tetap terhitung akurat.

3. Visibilitas Memori Antar-Thread (Volatile):
   MIN_SILVER dan MIN_GOLD dideklarasikan volatile agar pembaruan 
   batas tier oleh satu thread langsung terbaca oleh seluruh thread lain.

4. Koleksi Thread-Safe:
   - daftarAlamat menggunakan ConcurrentHashMap.
   - riwayatPesanan, riwayatChat, daftarDetail, daftarPengiriman, dan 
     daftarReview menggunakan CopyOnWriteArrayList / synchronized.

5. Pencegahan Double-Booking:
   Method Barang.pesan() dan Admin.konfirmasiPesanan() disinkronisasi 
   sehingga jika 20 thread mencoba mengklaim barang yang sama, 
   hanya tepat 1 thread yang berhasil, 19 lainnya ditolak.

6. Pencegahan Double-Payment:
   Method Pemesanan.bayar() disinkronisasi dengan atomic flag 
   sudahBayar sehingga pembayaran dan poin hanya diproses satu kali.


4. PENGUJIAN JUNIT 5 (18 PENGUJIAN LULUS 100%)
------------------------------------------------------------
- Skenario 1: Kategori Berhierarki dan Jalur Rekursif Lengkap.
- Skenario 2A: Pengecekan Kesesuaian Usia Anak pada Item.
- Skenario 2B: Validasi Usia Min > Usia Max melempar IllegalArgumentException.
- Skenario 3A: Validasi Nama Alamat Duplikat melempar IllegalArgumentException.
- Skenario 3B: Validasi Pesan Chat Kosong melempar IllegalArgumentException.
- Skenario 4: Tiering Level Dinamis dan Perhitungan Royalti.
- Skenario 5A: Lama Sewa <= 0 melempar IllegalArgumentException.
- Skenario 5B: Duplikat Barang Fisik dalam Pesanan melempar IllegalStateException.
- Skenario 5C: Perhitungan Tarif Sewa (1 bulan = 4 pekan).
- Skenario 6A: Pembayaran Sebelum Konfirmasi Admin melempar IllegalStateException.
- Skenario 6B: Pengiriman Sebelum Pembayaran melempar IllegalStateException.
- Skenario 6C: Pembatalan Pesanan Melepas Reservasi Barang kembali ke Tersedia.
- Skenario 7: Validasi Hak Memberikan Review Barang.
- Skenario 8 (Multithreading): 100 Thread Tambah Poin Bebas Race Condition.
- Skenario 9 (Multithreading): 100 Thread Tambah Royalti Bebas Race Condition.
- Skenario 10 (Multithreading): 100 Thread Buat Pesanan Menghasilkan ID Unik.
- Skenario 11 (Multithreading): Pencegahan Double Booking Mainan.
- Skenario 12 (Multithreading): Pencegahan Double Payment pada Pembayaran Paralel.
============================================================
