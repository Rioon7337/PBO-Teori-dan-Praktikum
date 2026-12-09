package com.mycompany.pbo_w12s2_41425034;

// Pengguna adalah kelas abstract (induknya Admin dan Anggota).
// Kelas abstract tidak bisa dibuat langsung dengan new.
public abstract class Pengguna {

    private String nama;
    private String email;
    private String noTelepon;

    public Pengguna(String nama, String email, String noTelepon) {
        this.nama = nama;
        this.email = email;
        this.noTelepon = noTelepon;
    }

    // method abstract: setiap subkelas wajib membuat isinya sendiri
    public abstract String getPeran();

    public synchronized String getNama() {
        return nama;
    }

    public synchronized void setNama(String nama) {
        this.nama = nama;
    }

    public synchronized String getEmail() {
        return email;
    }

    public synchronized void setEmail(String email) {
        this.email = email;
    }

    public synchronized String getNoTelepon() {
        return noTelepon;
    }

    public synchronized void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    // method biasa yang dipakai bersama
    public void tampilkanInfo() {
        System.out.println(getPeran() + ": " + getNama() + " (" + getEmail() + ")");
    }
}
