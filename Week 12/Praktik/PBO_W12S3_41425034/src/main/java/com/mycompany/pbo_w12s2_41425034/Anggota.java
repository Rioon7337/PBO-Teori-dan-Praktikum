package com.mycompany.pbo_w12s2_41425034;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

// Anggota adalah subkelas dari Pengguna
public class Anggota extends Pengguna {

    // batas poin untuk tiap level - volatile menjamin visibilitas antar-thread
    public static volatile int MIN_SILVER = 100;
    public static volatile int MIN_GOLD = 300;

    // AtomicInteger menjamin pembaruan poin & saldo bebas race condition
    private final AtomicInteger poin = new AtomicInteger(0);
    private final AtomicInteger saldoRoyalti = new AtomicInteger(0);

    // Koleksi thread-safe
    private final Map<String, String> daftarAlamat = new ConcurrentHashMap<>();
    private final List<Pemesanan> riwayatPesanan = new CopyOnWriteArrayList<>();
    private final List<String> riwayatChat = new CopyOnWriteArrayList<>();

    public Anggota(String nama, String email, String noTelepon) {
        super(nama, email, noTelepon);
    }

    @Override
    public String getPeran() {
        return "Anggota";
    }

    // level dihitung dari jumlah poin secara dinamis
    public String getLevel() {
        int currentPoin = poin.get();
        if (currentPoin >= MIN_GOLD) {
            return "Gold";
        } else if (currentPoin >= MIN_SILVER) {
            return "Silver";
        } else {
            return "Bronze";
        }
    }

    // persentase royalti sesuai level
    public int getPersenRoyalti() {
        String level = getLevel();
        if ("Gold".equalsIgnoreCase(level)) {
            return 15;
        } else if ("Silver".equalsIgnoreCase(level)) {
            return 10;
        } else {
            return 5;
        }
    }

    // Penambahan poin aman dari race condition
    public void tambahPoin(int jumlah) {
        if (jumlah > 0) {
            poin.addAndGet(jumlah);
        }
    }

    public int getPoin() {
        return poin.get();
    }

    public void setPoin(int jumlah) {
        poin.set(jumlah);
    }

    // Penambahan saldo royalti aman dari race condition
    public void tambahSaldo(int jumlah) {
        if (jumlah > 0) {
            saldoRoyalti.addAndGet(jumlah);
        }
    }

    public int getSaldoRoyalti() {
        return saldoRoyalti.get();
    }

    public void setSaldoRoyalti(int saldo) {
        saldoRoyalti.set(saldo);
    }

    // menambah alamat, nama alamat harus unik (case-insensitive)
    public synchronized void tambahAlamat(String namaAlamat, String alamatLengkap) {
        if (namaAlamat == null || namaAlamat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama alamat tidak boleh kosong");
        }
        for (String k : daftarAlamat.keySet()) {
            if (k.equalsIgnoreCase(namaAlamat)) {
                System.out.println("Nama alamat " + namaAlamat + " sudah ada");
                return;
            }
        }
        daftarAlamat.put(namaAlamat, alamatLengkap);
    }

    // Versi strict yang melempar exception saat alamat duplikat (untuk pengujian)
    public synchronized void tambahAlamatStrict(String namaAlamat, String alamatLengkap) {
        if (namaAlamat == null || namaAlamat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama alamat tidak boleh kosong");
        }
        for (String k : daftarAlamat.keySet()) {
            if (k.equalsIgnoreCase(namaAlamat)) {
                throw new IllegalArgumentException("Nama alamat " + namaAlamat + " sudah ada");
            }
        }
        daftarAlamat.put(namaAlamat, alamatLengkap);
    }

    public String getAlamat(String namaAlamat) {
        if (namaAlamat == null) return null;
        for (Map.Entry<String, String> entry : daftarAlamat.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(namaAlamat)) {
                return entry.getValue();
            }
        }
        return null;
    }

    public Map<String, String> getDaftarAlamat() {
        return daftarAlamat;
    }

    public void tambahRiwayatPesanan(Pemesanan p) {
        if (p != null) {
            riwayatPesanan.add(p);
        }
    }

    public List<Pemesanan> getRiwayatPesanan() {
        return riwayatPesanan;
    }

    // mengecek apakah anggota ini sedang atau pernah menyewa barang tertentu
    public boolean pernahSewa(Barang barang) {
        if (barang == null) return false;
        for (Pemesanan p : riwayatPesanan) {
            for (DetailSewa d : p.getDaftarDetail()) {
                if (d.getBarang() != null && (d.getBarang() == barang || d.getBarang().getId() == barang.getId())) {
                    String s = d.getStatus();
                    if ("Dalam Masa Sewa".equalsIgnoreCase(s) || "Dikembalikan".equalsIgnoreCase(s)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // menyimpan pesan chat, pengirimnya bisa "Admin" atau nama anggota
    public void tambahChat(String pengirim, String isi) {
        if (isi == null || isi.trim().isEmpty()) {
            throw new IllegalArgumentException("Pesan chat tidak boleh kosong");
        }
        riwayatChat.add(pengirim + ": " + isi);
    }

    public List<String> getRiwayatChat() {
        return riwayatChat;
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("Anggota: " + getNama() + " | poin " + getPoin() + " | level " + getLevel()
                + " | saldo royalti Rp" + getSaldoRoyalti());
    }
}
