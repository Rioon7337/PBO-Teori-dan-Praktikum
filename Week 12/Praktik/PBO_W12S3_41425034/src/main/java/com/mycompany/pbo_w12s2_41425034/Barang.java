package com.mycompany.pbo_w12s2_41425034;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

// Satu barang fisik. Setiap barang punya ID sendiri (otomatis),
// dan harga sewanya berbeda untuk tiap level anggota.
public class Barang {

    // penghitung untuk ID otomatis yang aman dari race condition
    private static final AtomicInteger nomorTerakhir = new AtomicInteger(0);

    private final int id;
    private Item item;
    private String warna;
    private String kondisi;
    private Anggota pemilik;        // null berarti milik ToysRent
    private String status;          // Tersedia, Dipesan, atau Disewa
    private int hargaBronze;
    private int hargaSilver;
    private int hargaGold;
    private final List<String> daftarReview = new CopyOnWriteArrayList<>();

    public Barang(Item item, String warna, String kondisi, Anggota pemilik) {
        this.id = nomorTerakhir.incrementAndGet();
        this.item = item;
        this.warna = warna;
        this.kondisi = kondisi;
        this.pemilik = pemilik;
        this.status = "Tersedia";
    }

    public static void resetNomorTerakhir() {
        nomorTerakhir.set(0);
    }

    public static int getCounterNomorTerakhir() {
        return nomorTerakhir.get();
    }

    // mengisi harga sewa per pekan untuk tiap level
    public synchronized void setHarga(int bronze, int silver, int gold) {
        this.hargaBronze = bronze;
        this.hargaSilver = silver;
        this.hargaGold = gold;
    }

    public synchronized int getHargaPerPekan(String level) {
        if ("Gold".equalsIgnoreCase(level)) {
            return hargaGold;
        } else if ("Silver".equalsIgnoreCase(level)) {
            return hargaSilver;
        } else {
            return hargaBronze;
        }
    }

    public synchronized int getHargaBronze() {
        return hargaBronze;
    }

    public synchronized int getHargaSilver() {
        return hargaSilver;
    }

    public synchronized int getHargaGold() {
        return hargaGold;
    }

    // Operasi atomik pemesanan: mencegah double-booking pada multithreading
    public synchronized boolean pesan() {
        if ("Tersedia".equalsIgnoreCase(this.status)) {
            this.status = "Dipesan";
            return true;
        }
        return false;
    }

    // Operasi atomik penyewaan: barang beralih ke tangan penyewa
    public synchronized boolean sewa() {
        if ("Dipesan".equalsIgnoreCase(this.status) || "Tersedia".equalsIgnoreCase(this.status)) {
            this.status = "Disewa";
            return true;
        }
        return false;
    }

    // Melepas reservasi jika pesanan dibatalkan sebelum dikirim
    public synchronized void lepasReservasi() {
        if ("Dipesan".equalsIgnoreCase(this.status)) {
            this.status = "Tersedia";
        }
    }

    // Mengembalikan status barang menjadi Tersedia setelah masa sewa habis
    public synchronized void kembalikan() {
        this.status = "Tersedia";
    }

    // review hanya boleh dari anggota yang pernah menyewa barang ini
    public boolean tambahReview(Anggota orang, String isi) {
        if (orang == null || !orang.pernahSewa(this)) {
            String namaOrang = (orang != null) ? orang.getNama() : "Pengguna";
            System.out.println("Review ditolak, " + namaOrang + " belum pernah menyewa " + this);
            return false;
        }
        daftarReview.add(orang.getNama() + ": " + isi);
        return true;
    }

    // Versi strict yang melempar exception saat review ditolak (untuk pengujian JUnit)
    public void tambahReviewStrict(Anggota orang, String isi) {
        if (orang == null || !orang.pernahSewa(this)) {
            String namaOrang = (orang != null) ? orang.getNama() : "Pengguna";
            throw new IllegalStateException("Review ditolak, " + namaOrang + " belum pernah menyewa " + this);
        }
        daftarReview.add(orang.getNama() + ": " + isi);
    }

    public List<String> getDaftarReview() {
        return daftarReview;
    }

    public int getId() {
        return id;
    }

    public synchronized Item getItem() {
        return item;
    }

    public synchronized void setItem(Item item) {
        this.item = item;
    }

    public synchronized String getNamaItem() {
        return item != null ? item.getNama() : "";
    }

    public synchronized String getWarna() {
        return warna;
    }

    public synchronized void setWarna(String warna) {
        this.warna = warna;
    }

    public synchronized String getKondisi() {
        return kondisi;
    }

    public synchronized void setKondisi(String kondisi) {
        this.kondisi = kondisi;
    }

    public synchronized Anggota getPemilik() {
        return pemilik;
    }

    public synchronized void setPemilik(Anggota pemilik) {
        this.pemilik = pemilik;
    }

    public synchronized String getStatus() {
        return status;
    }

    public synchronized void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        String nama = (item != null) ? item.getNama() : "Item";
        return "#" + id + " " + nama + " (" + warna + ")";
    }
}
