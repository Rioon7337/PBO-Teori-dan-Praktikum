package com.mycompany.pbo_w12s2_41425034;

// Jenis mainan atau aksesoris anak. Satu item bisa punya banyak barang fisik.
public class Item {

    private String nama;
    private String bahan;
    private int usiaMin;
    private int usiaMax;
    private String deskripsi;
    private Kategori kategori;

    public Item(String nama, String bahan, int usiaMin, int usiaMax, String deskripsi, Kategori kategori) {
        if (usiaMin > usiaMax) {
            throw new IllegalArgumentException("Usia minimum (" + usiaMin + ") tidak boleh lebih besar dari usia maksimum (" + usiaMax + ")");
        }
        this.nama = nama;
        this.bahan = bahan;
        this.usiaMin = usiaMin;
        this.usiaMax = usiaMax;
        this.deskripsi = deskripsi;
        this.kategori = kategori;
    }

    public synchronized String getNama() {
        return nama;
    }

    public synchronized void setNama(String nama) {
        this.nama = nama;
    }

    public synchronized String getBahan() {
        return bahan;
    }

    public synchronized void setBahan(String bahan) {
        this.bahan = bahan;
    }

    public synchronized int getUsiaMin() {
        return usiaMin;
    }

    public synchronized void setUsiaMin(int usiaMin) {
        if (usiaMin > this.usiaMax) {
            throw new IllegalArgumentException("Usia minimum tidak boleh lebih besar dari usia maksimum");
        }
        this.usiaMin = usiaMin;
    }

    public synchronized int getUsiaMax() {
        return usiaMax;
    }

    public synchronized void setUsiaMax(int usiaMax) {
        if (usiaMax < this.usiaMin) {
            throw new IllegalArgumentException("Usia maksimum tidak boleh lebih kecil dari usia minimum");
        }
        this.usiaMax = usiaMax;
    }

    public synchronized String getDeskripsi() {
        return deskripsi;
    }

    public synchronized void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public synchronized Kategori getKategori() {
        return kategori;
    }

    public synchronized void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }

    // cek apakah item cocok untuk anak dengan usia tertentu
    public boolean cocokUntukUsia(int usia) {
        return usia >= usiaMin && usia <= usiaMax;
    }

    @Override
    public String toString() {
        return nama + " (" + (kategori != null ? kategori.getJalur() : "-") + ")";
    }
}
