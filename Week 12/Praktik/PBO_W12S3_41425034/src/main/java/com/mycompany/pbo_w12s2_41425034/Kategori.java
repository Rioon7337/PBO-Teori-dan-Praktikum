package com.mycompany.pbo_w12s2_41425034;

// Kategori item, bisa punya induk (kategori di atasnya)
public class Kategori {

    private String nama;
    private int level;
    private Kategori induk; // null kalau ini kategori utama

    public Kategori(String nama, int level, Kategori induk) {
        this.nama = nama;
        this.level = level;
        this.induk = induk;
    }

    public synchronized String getNama() {
        return nama;
    }

    public synchronized void setNama(String nama) {
        this.nama = nama;
    }

    public synchronized int getLevel() {
        return level;
    }

    public synchronized void setLevel(int level) {
        this.level = level;
    }

    public synchronized Kategori getInduk() {
        return induk;
    }

    public synchronized void setInduk(Kategori induk) {
        this.induk = induk;
    }

    // jalur lengkap, misalnya "Motorik Kasar > Rumah-Rumahan"
    public synchronized String getJalur() {
        if (induk == null) {
            return nama;
        }
        return induk.getJalur() + " > " + nama;
    }
}
