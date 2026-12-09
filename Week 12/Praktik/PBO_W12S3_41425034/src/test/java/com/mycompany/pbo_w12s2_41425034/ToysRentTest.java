package com.mycompany.pbo_w12s2_41425034;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pengujian Unit JUnit 5 untuk Sistem ToysRent.
 * Menguji seluruh aturan bisnis dan kebutuhan modul praktikum,
 * serta memverifikasi keamanan konkurensi (multithreading).
 */
public class ToysRentTest {

    private Admin admin;
    private Anggota anggotaBudi;
    private Anggota anggotaSari;
    private Kategori katMotorik;
    private Kategori katRumah;
    private Kategori katRumahLego;
    private Item itemSepeda;
    private Barang barangSepeda;

    @BeforeEach
    public void setUp() {
        // Reset batas level standar
        Anggota.MIN_SILVER = 100;
        Anggota.MIN_GOLD = 300;

        admin = new Admin("Rina", "rina@toysrent.id", "081100000001");
        anggotaBudi = new Anggota("Budi", "budi@mail.com", "081200000002");
        anggotaSari = new Anggota("Sari", "sari@mail.com", "081200000003");

        anggotaBudi.tambahAlamat("Rumah", "Jl. Merdeka No. 1, Jakarta");
        anggotaSari.tambahAlamat("Rumah", "Jl. Melati No. 10, Bandung");

        katMotorik = new Kategori("Motorik Kasar", 1, null);
        katRumah = new Kategori("Rumah-Rumahan", 2, katMotorik);
        katRumahLego = new Kategori("Rumah Lego", 3, katRumah);

        itemSepeda = new Item("Sepeda Plastik", "Plastik", 2, 5, "Sepeda roda tiga", katMotorik);
        barangSepeda = new Barang(itemSepeda, "Merah", "Baik", anggotaBudi);
        barangSepeda.setHarga(20000, 15000, 10000);
    }

    @AfterEach
    public void tearDown() {
        Anggota.MIN_SILVER = 100;
        Anggota.MIN_GOLD = 300;
    }

    // =========================================================================
    // 1. PENGUJIAN ATURAN KATEGORI DAN HIRARKI
    // =========================================================================

    @Test
    @DisplayName("Skenario 1: Kategori Berhierarki dan Jalur Rekursif Lengkap")
    public void testKategoriHierarki() {
        assertEquals("Motorik Kasar", katMotorik.getJalur());
        assertEquals(1, katMotorik.getLevel());

        assertEquals("Motorik Kasar > Rumah-Rumahan", katRumah.getJalur());
        assertEquals(2, katRumah.getLevel());

        assertEquals("Motorik Kasar > Rumah-Rumahan > Rumah Lego", katRumahLego.getJalur());
        assertEquals(3, katRumahLego.getLevel());
    }

    // =========================================================================
    // 2. PENGUJIAN ATURAN ITEM DAN BATASAN USIA
    // =========================================================================

    @Test
    @DisplayName("Skenario 2A: Pengecekan Kesesuaian Usia Anak pada Item")
    public void testItemCocokUsia() {
        assertTrue(itemSepeda.cocokUntukUsia(2), "Usia 2 tahun harus cocok");
        assertTrue(itemSepeda.cocokUntukUsia(4), "Usia 4 tahun harus cocok");
        assertTrue(itemSepeda.cocokUntukUsia(5), "Usia 5 tahun harus cocok");
        assertFalse(itemSepeda.cocokUntukUsia(1), "Usia 1 tahun tidak boleh cocok");
        assertFalse(itemSepeda.cocokUntukUsia(6), "Usia 6 tahun tidak boleh cocok");
    }

    @Test
    @DisplayName("Skenario 2B: Validasi Usia Min > Usia Max Harus Melempar IllegalArgumentException")
    public void testItemRentangUsiaTidakValid() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Item("Mainan Cacat", "Plastik", 5, 2, "Deskripsi", katMotorik);
        }, "Item dengan usiaMin > usiaMax harus ditolak");
    }

    // =========================================================================
    // 3. PENGUJIAN ATURAN ALAMAT DAN CHAT ANGGOTA
    // =========================================================================

    @Test
    @DisplayName("Skenario 3A: Validasi Nama Alamat Duplikat (Case-Insensitive)")
    public void testAlamatDuplikat() {
        assertThrows(IllegalArgumentException.class, () -> {
            anggotaBudi.tambahAlamatStrict("rumah", "Jl. Lain No. 99");
        }, "Menambahkan nama alamat yang sudah ada harus ditolak");
    }

    @Test
    @DisplayName("Skenario 3B: Validasi Pesan Chat Kosong")
    public void testChatKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> {
            anggotaBudi.tambahChat("Budi", "   ");
        }, "Pesan chat kosong atau hanya spasi harus ditolak");
    }

    // =========================================================================
    // 4. PENGUJIAN TIERING LEVEL DINAMIS DAN ROYALTI
    // =========================================================================

    @Test
    @DisplayName("Skenario 4: Tiering Level Dinamis Berdasarkan Poin dan Persentase Royalti")
    public void testLevelDinamisDanRoyalti() {
        // Awal poin 0 -> Bronze
        assertEquals("Bronze", anggotaBudi.getLevel());
        assertEquals(5, anggotaBudi.getPersenRoyalti());

        // Tambah poin 100 -> Silver
        anggotaBudi.tambahPoin(100);
        assertEquals("Silver", anggotaBudi.getLevel());
        assertEquals(10, anggotaBudi.getPersenRoyalti());

        // Tambah poin 200 (total 300) -> Gold
        anggotaBudi.tambahPoin(200);
        assertEquals("Gold", anggotaBudi.getLevel());
        assertEquals(15, anggotaBudi.getPersenRoyalti());

        // Uji pembaruan dinamis: jika manajemen menurunkan syarat Silver menjadi 80
        anggotaSari.setPoin(85);
        assertEquals("Bronze", anggotaSari.getLevel(), "Poin 85 masih Bronze dengan batas standar 100");
        Anggota.MIN_SILVER = 80;
        assertEquals("Silver", anggotaSari.getLevel(), "Poin 85 langsung naik ke Silver saat batas diubah ke 80");
    }

    // =========================================================================
    // 5. PENGUJIAN VALIDASI PEMESANAN DAN DETAIL SEWA
    // =========================================================================

    @Test
    @DisplayName("Skenario 5A: Lama Sewa Nol atau Negatif Ditolak")
    public void testLamaSewaTidakValid() {
        Pemesanan pesan = new Pemesanan(anggotaSari, "Rumah", LocalDate.of(2026, 11, 25));
        assertThrows(IllegalArgumentException.class, () -> {
            pesan.tambahBarang(barangSepeda, 0);
        }, "Lama sewa 0 bulan harus ditolak");

        assertThrows(IllegalArgumentException.class, () -> {
            pesan.tambahBarang(barangSepeda, -2);
        }, "Lama sewa negatif harus ditolak");
    }

    @Test
    @DisplayName("Skenario 5B: Duplikat Barang Fisik yang Sama dalam Satu Pesanan Ditolak")
    public void testBarangDuplikatDalamPesanan() {
        Pemesanan pesan = new Pemesanan(anggotaSari, "Rumah", LocalDate.of(2026, 11, 25));
        pesan.tambahBarang(barangSepeda, 2);

        assertThrows(IllegalStateException.class, () -> {
            pesan.tambahBarang(barangSepeda, 1);
        }, "Barang yang sama tidak boleh dimasukkan dua kali dalam satu pesanan");
    }

    @Test
    @DisplayName("Skenario 5C: Perhitungan Tarif Sewa (1 Bulan = 4 Pekan)")
    public void testPerhitunganTarifSewa() {
        Pemesanan pesan = new Pemesanan(anggotaSari, "Rumah", LocalDate.of(2026, 11, 25));
        // Sari level Bronze: tarif sepeda = Rp20.000/pekan. 2 bulan = 8 pekan -> Rp160.000
        pesan.tambahBarang(barangSepeda, 2);
        assertEquals(160000, pesan.hitungTotalSewa(), "Total sewa harus tepat Rp160.000");
    }

    // =========================================================================
    // 6. PENGUJIAN ATURAN TRANSAKSI: PEMBAYARAN, PENGIRIMAN, DAN PEMBATALAN
    // =========================================================================

    @Test
    @DisplayName("Skenario 6A: Pembayaran Sebelum Konfirmasi Admin Harus Ditolak")
    public void testBayarSebelumKonfirmasiDitolak() {
        Pemesanan pesan = new Pemesanan(anggotaSari, "Rumah", LocalDate.of(2026, 11, 25));
        pesan.tambahBarang(barangSepeda, 2);

        int poinAwal = anggotaSari.getPoin();
        assertThrows(IllegalStateException.class, () -> {
            pesan.bayarStrict();
        }, "Bayar sebelum konfirmasi ketersediaan barang harus ditolak");

        assertEquals(poinAwal, anggotaSari.getPoin(), "Poin tidak boleh bertambah jika bayar ditolak");
    }

    @Test
    @DisplayName("Skenario 6B: Pengiriman Sebelum Pembayaran Harus Ditolak")
    public void testKirimSebelumBayarDitolak() {
        Pemesanan pesan = new Pemesanan(anggotaSari, "Rumah", LocalDate.of(2026, 11, 25));
        pesan.tambahBarang(barangSepeda, 2);
        admin.konfirmasiPesanan(pesan);

        assertThrows(IllegalStateException.class, () -> {
            admin.kirimBarangStrict(pesan, "DIKIRIM_KE_ALAMAT", LocalDate.of(2026, 11, 26));
        }, "Pengiriman sebelum pembayaran harus ditolak");
    }

    @Test
    @DisplayName("Skenario 6C: Pembatalan Pesanan Melepas Reservasi Barang")
    public void testPembatalanMelepasReservasi() {
        Pemesanan pesan = new Pemesanan(anggotaSari, "Rumah", LocalDate.of(2026, 11, 25));
        pesan.tambahBarang(barangSepeda, 2);
        admin.konfirmasiPesanan(pesan);

        assertEquals("Dipesan", barangSepeda.getStatus(), "Barang harus Dipesan setelah konfirmasi");
        assertEquals("Menunggu Pembayaran", pesan.getStatus());

        pesan.batalkan();
        assertEquals("Tersedia", barangSepeda.getStatus(), "Reservasi barang harus dilepas menjadi Tersedia");
        assertEquals("Batal", pesan.getStatus(), "Status pesanan harus menjadi Batal");
    }

    // =========================================================================
    // 7. PENGUJIAN VALIDASI REVIEW BARANG
    // =========================================================================

    @Test
    @DisplayName("Skenario 7: Validasi Hak Memberikan Review Barang")
    public void testValidasiReview() {
        // Budi belum pernah menyewa barang ini
        assertThrows(IllegalStateException.class, () -> {
            barangSepeda.tambahReviewStrict(anggotaSari, "Bagus sekali");
        }, "Review sebelum menyewa harus ditolak");

        // Simulasikan Sari menyewa barang sampai selesai
        Pemesanan pesan = new Pemesanan(anggotaSari, "Rumah", LocalDate.of(2026, 11, 25));
        pesan.tambahBarang(barangSepeda, 1);
        admin.konfirmasiPesanan(pesan);
        pesan.bayar();
        Pengiriman kirim = admin.kirimBarang(pesan, "DIKIRIM_KE_ALAMAT", LocalDate.of(2026, 11, 26));
        kirim.tandaiDiterima(LocalDate.of(2026, 11, 27));

        // Sekarang Sari berstatus Dalam Masa Sewa -> boleh review
        assertTrue(anggotaSari.pernahSewa(barangSepeda));
        assertDoesNotThrow(() -> {
            barangSepeda.tambahReviewStrict(anggotaSari, "Sangat nyaman dan aman");
        });
        assertEquals(1, barangSepeda.getDaftarReview().size());
    }

    // =========================================================================
    // 8. MULTITHREADING: PENCEGAHAN RACE CONDITION PADA POIN
    // =========================================================================

    @Test
    @DisplayName("Skenario 8: Multithreading - 100 Thread Menambah Poin Bersamaan Bebas Race Condition")
    public void testConcurrencyPoinAnggota() throws InterruptedException {
        int jumlahThread = 100;
        int poinPerThread = 10;
        ExecutorService executor = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(jumlahThread);

        for (int i = 0; i < jumlahThread; i++) {
            executor.submit(() -> {
                try {
                    anggotaBudi.tambahPoin(poinPerThread);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertEquals(1000, anggotaBudi.getPoin(),
                "Poin akhir harus tepat 1000 tanpa lost update akibat race condition");
    }

    // =========================================================================
    // 9. MULTITHREADING: PENCEGAHAN RACE CONDITION PADA SALDO ROYALTI
    // =========================================================================

    @Test
    @DisplayName("Skenario 9: Multithreading - 100 Thread Menambah Saldo Royalti Bebas Race Condition")
    public void testConcurrencySaldoRoyalti() throws InterruptedException {
        int jumlahThread = 100;
        int saldoPerThread = 500;
        ExecutorService executor = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(jumlahThread);

        for (int i = 0; i < jumlahThread; i++) {
            executor.submit(() -> {
                try {
                    anggotaBudi.tambahSaldo(saldoPerThread);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertEquals(50000, anggotaBudi.getSaldoRoyalti(),
                "Saldo royalti harus tepat 50000 tanpa kehilangan data");
    }

    // =========================================================================
    // 10. MULTITHREADING: KEUNIKAN ID GENERATOR
    // =========================================================================

    @Test
    @DisplayName("Skenario 10: Multithreading - 100 Thread Membuat Pesanan Menghasilkan ID Unik")
    public void testConcurrencyUniqueIdGenerator() throws InterruptedException {
        int jumlahThread = 100;
        Set<String> idSet = Collections.synchronizedSet(new HashSet<>());
        ExecutorService executor = Executors.newFixedThreadPool(20);
        CountDownLatch latch = new CountDownLatch(jumlahThread);

        for (int i = 0; i < jumlahThread; i++) {
            executor.submit(() -> {
                try {
                    Pemesanan p = new Pemesanan(anggotaBudi, "Rumah", LocalDate.now());
                    idSet.add(p.getId());
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        assertEquals(jumlahThread, idSet.size(), "Setiap pesanan harus memiliki ID unik tanpa tabrakan");
    }

    // =========================================================================
    // 11. MULTITHREADING: PENCEGAHAN DOUBLE BOOKING MAINAN
    // =========================================================================

    @Test
    @DisplayName("Skenario 11: Multithreading - Pencegahan Double Booking Mainan (Tepat 1 Thread Berhasil)")
    public void testConcurrencyPencegahanDoubleBooking() throws InterruptedException {
        int jumlahThread = 20;
        AtomicInteger berhasilPesanCount = new AtomicInteger(0);
        ExecutorService executor = Executors.newFixedThreadPool(jumlahThread);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch doneSignal = new CountDownLatch(jumlahThread);

        for (int i = 0; i < jumlahThread; i++) {
            executor.submit(() -> {
                try {
                    startSignal.await(); // Seluruh thread mulai bersamaan
                    if (barangSepeda.pesan()) {
                        berhasilPesanCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneSignal.countDown();
                }
            });
        }

        startSignal.countDown(); // Picu balapan thread
        doneSignal.await();
        executor.shutdown();

        assertEquals(1, berhasilPesanCount.get(),
                "Hanya tepat SATU thread yang boleh berhasil memesan barang (mencegah double booking)");
        assertEquals("Dipesan", barangSepeda.getStatus());
    }

    // =========================================================================
    // 12. MULTITHREADING: PENCEGAHAN DOUBLE PAYMENT
    // =========================================================================

    @Test
    @DisplayName("Skenario 12: Multithreading - Pencegahan Double Payment pada Pembayaran Paralel")
    public void testConcurrencyPencegahanDoublePayment() throws InterruptedException {
        Pemesanan pesan = new Pemesanan(anggotaSari, "Rumah", LocalDate.of(2026, 11, 25));
        pesan.tambahBarang(barangSepeda, 1);
        admin.konfirmasiPesanan(pesan); // status jadi Menunggu Pembayaran

        int jumlahThread = 20;
        AtomicInteger paymentSuccessCount = new AtomicInteger(0);
        ExecutorService executor = Executors.newFixedThreadPool(jumlahThread);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch doneSignal = new CountDownLatch(jumlahThread);

        for (int i = 0; i < jumlahThread; i++) {
            executor.submit(() -> {
                try {
                    startSignal.await();
                    if (pesan.bayar()) {
                        paymentSuccessCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneSignal.countDown();
                }
            });
        }

        startSignal.countDown(); // Picu bayar bersamaan
        doneSignal.await();
        executor.shutdown();

        assertEquals(1, paymentSuccessCount.get(),
                "Pembayaran hanya boleh berhasil diproses TEPAT SATU KALI");
        // Tarif sewa 1 bulan = 4 pekan * 20.000 = 80.000 -> 8 poin reward
        assertEquals(8, anggotaSari.getPoin(),
                "Poin hanya boleh ditambahkan satu kali (8 poin)");
    }
}
