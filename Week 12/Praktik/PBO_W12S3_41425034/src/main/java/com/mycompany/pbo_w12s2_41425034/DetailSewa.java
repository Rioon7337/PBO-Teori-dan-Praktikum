package com.mycompany.pbo_w12s2_41425034;

import java.time.LocalDate;

// Satu barang di dalam sebuah pesanan, lengkap dengan lama sewa dan statusnya
public class DetailSewa {

    private Barang barang;
    private int lamaBulan;
    private int hargaSewa;
    private String status;
    private LocalDate tanggalSewa;
    private LocalDate tanggalKembali;

    public DetailSewa(Barang barang, int lamaBulan, String levelPenyewa) {
        if (lamaBulan <= 0) {
            throw new IllegalArgumentException("Lama sewa harus minimal 1 bulan");
        }
        this.barang = barang;
        this.lamaBulan = lamaBulan;
        this.status = "Sedang Dikonfirmasi";
        // 1 bulan dihitung 4 pekan
        int hargaPerPekan = (barang != null) ? barang.getHargaPerPekan(levelPenyewa) : 0;
        this.hargaSewa = hargaPerPekan * 4 * lamaBulan;
    }

    // dipanggil saat barang sudah sampai di tangan penyewa
    public synchronized void catatTanggalSewa(LocalDate tanggal) {
        this.tanggalSewa = tanggal;
        this.tanggalKembali = tanggal.plusMonths(lamaBulan);
    }

    public synchronized Barang getBarang() {
        return barang;
    }

    public synchronized void setBarang(Barang barang) {
        this.barang = barang;
    }

    public synchronized int getLamaBulan() {
        return lamaBulan;
    }

    public synchronized void setLamaBulan(int lamaBulan) {
        if (lamaBulan <= 0) {
            throw new IllegalArgumentException("Lama sewa harus minimal 1 bulan");
        }
        this.lamaBulan = lamaBulan;
    }

    public synchronized int getHargaSewa() {
        return hargaSewa;
    }

    public synchronized void setHargaSewa(int hargaSewa) {
        this.hargaSewa = hargaSewa;
    }

    public synchronized String getStatus() {
        return status;
    }

    public synchronized void setStatus(String status) {
        this.status = status;
    }

    public synchronized LocalDate getTanggalSewa() {
        return tanggalSewa;
    }

    public synchronized LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public synchronized void setTanggalKembali(LocalDate tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    @Override
    public synchronized String toString() {
        String hasil = barang + " | " + lamaBulan + " bulan | Rp" + hargaSewa + " | " + status;
        if (tanggalKembali != null) {
            hasil = hasil + " | kembali " + tanggalKembali;
        }
        return hasil;
    }
}
