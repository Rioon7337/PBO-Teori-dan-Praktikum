package com.mycompany.pbo_w12s2_41425034;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

// Pesanan yang dibuat anggota. Satu pesanan bisa berisi beberapa barang.
public class Pemesanan implements Biaya {

    // penghitung ID otomatis yang thread-safe
    private static final AtomicInteger nomorTerakhir = new AtomicInteger(0);

    private final String id;
    private Anggota anggota;
    private String alamatTujuan;
    private LocalDate tanggalPesan;
    private String status;
    private boolean sudahBayar = false;
    private final List<DetailSewa> daftarDetail = new CopyOnWriteArrayList<>();
    private final List<Pengiriman> daftarPengiriman = new CopyOnWriteArrayList<>();

    public Pemesanan(Anggota anggota, String namaAlamat, LocalDate tanggalPesan) {
        this.id = String.format("PSN-%04d", nomorTerakhir.incrementAndGet());
        this.anggota = anggota;
        this.alamatTujuan = (anggota != null) ? anggota.getAlamat(namaAlamat) : "";
        this.tanggalPesan = tanggalPesan;
        this.status = "Sedang Dikonfirmasi";
        if (anggota != null) {
            anggota.tambahRiwayatPesanan(this);
        }
    }

    public static void resetNomorTerakhir() {
        nomorTerakhir.set(0);
    }

    public static int getCounterNomorTerakhir() {
        return nomorTerakhir.get();
    }

    // anggota menambah barang ke pesanan, harga mengikuti level anggota saat ini
    public synchronized void tambahBarang(Barang barang, int lamaBulan) {
        if (lamaBulan <= 0) {
            throw new IllegalArgumentException("Lama sewa harus minimal 1 bulan");
        }
        // Validasi: barang yang sama tidak boleh dimasukkan dua kali dalam satu pesanan
        for (DetailSewa d : daftarDetail) {
            if (d.getBarang() != null && barang != null && d.getBarang().getId() == barang.getId()) {
                throw new IllegalStateException("Barang yang sama sudah ada di dalam pesanan ini");
            }
        }

        String level = (anggota != null) ? anggota.getLevel() : "Bronze";
        DetailSewa d = new DetailSewa(barang, lamaBulan, level);
        daftarDetail.add(d);
    }

    // pembayaran hanya bisa dilakukan kalau status sudah "Menunggu Pembayaran"
    // Thread-safe: dilindungi synchronized untuk mencegah double-payment pada multi-threading
    public synchronized boolean bayar() {
        if (!"Menunggu Pembayaran".equalsIgnoreCase(status)) {
            System.out.println("Belum bisa bayar. Status sekarang: " + status);
            return false;
        }
        if (sudahBayar) {
            return false; // Mencegah double-payment jika dipanggil beberapa thread
        }
        sudahBayar = true;
        // setiap Rp10.000 total sewa dapat 1 poin
        int poinDidapat = hitungTotalSewa() / 10000;
        if (anggota != null) {
            anggota.tambahPoin(poinDidapat);
        }
        System.out.println(id + " sudah dibayar, dapat " + poinDidapat + " poin");
        updateStatus();
        return true;
    }

    // Versi strict yang melempar exception bila bayar sebelum dikonfirmasi (untuk pengujian)
    public synchronized void bayarStrict() {
        if (!"Menunggu Pembayaran".equalsIgnoreCase(status)) {
            throw new IllegalStateException("Belum bisa bayar. Status sekarang: " + status);
        }
        bayar();
    }

    // membatalkan barang yang belum dikirim
    public synchronized void batalkan() {
        for (DetailSewa d : daftarDetail) {
            if ("Sedang Dikonfirmasi".equalsIgnoreCase(d.getStatus())) {
                d.setStatus("Batal");
            } else if ("Disiapkan".equalsIgnoreCase(d.getStatus())) {
                if (d.getBarang() != null) {
                    d.getBarang().lepasReservasi(); // reservasi dilepas secara thread-safe
                }
                d.setStatus("Batal");
            }
        }
        updateStatus();
    }

    public void tambahPengiriman(Pengiriman kirim) {
        if (kirim != null) {
            daftarPengiriman.add(kirim);
        }
    }

    // menentukan status pesanan dari status semua barangnya
    public synchronized void updateStatus() {
        boolean semuaBatal = true;
        boolean semuaSelesai = true;
        boolean adaDisewa = false;
        boolean adaDikirim = false;
        boolean adaDisiapkan = false;

        for (DetailSewa d : daftarDetail) {
            String s = d.getStatus();
            if (!"Batal".equalsIgnoreCase(s)) {
                semuaBatal = false;
            }
            if (!"Dikembalikan".equalsIgnoreCase(s) && !"Batal".equalsIgnoreCase(s)) {
                semuaSelesai = false;
            }
            if ("Dalam Masa Sewa".equalsIgnoreCase(s)) {
                adaDisewa = true;
            }
            if ("Dikirim".equalsIgnoreCase(s)) {
                adaDikirim = true;
            }
            if ("Disiapkan".equalsIgnoreCase(s)) {
                adaDisiapkan = true;
            }
        }

        if (daftarDetail.isEmpty()) {
            status = "Sedang Dikonfirmasi";
        } else if (semuaBatal) {
            status = "Batal";
        } else if (semuaSelesai) {
            status = "Dikembalikan";
        } else if (adaDisewa) {
            status = "Dalam Masa Sewa";
        } else if (adaDikirim) {
            status = "Dikirim";
        } else if (adaDisiapkan) {
            if (sudahBayar) {
                status = "Disiapkan";
            } else {
                status = "Menunggu Pembayaran";
            }
        } else {
            status = "Sedang Dikonfirmasi";
        }
    }

    // total harga sewa semua barang yang tidak dibatalkan
    public synchronized int hitungTotalSewa() {
        int total = 0;
        for (DetailSewa d : daftarDetail) {
            if (!"Batal".equalsIgnoreCase(d.getStatus())) {
                total = total + d.getHargaSewa();
            }
        }
        return total;
    }

    // total ongkos dari semua pengiriman dan pengembalian
    public synchronized int hitungTotalOngkos() {
        int total = 0;
        for (Pengiriman k : daftarPengiriman) {
            total = total + k.hitungTotal();
        }
        return total;
    }

    @Override
    public int hitungTotal() {
        return hitungTotalSewa() + hitungTotalOngkos();
    }

    @Override
    public String getKeterangan() {
        return "Pesanan " + id;
    }

    public String getId() {
        return id;
    }

    public synchronized Anggota getAnggota() {
        return anggota;
    }

    public synchronized void setAnggota(Anggota anggota) {
        this.anggota = anggota;
    }

    public synchronized String getAlamatTujuan() {
        return alamatTujuan;
    }

    public synchronized void setAlamatTujuan(String alamatTujuan) {
        this.alamatTujuan = alamatTujuan;
    }

    public synchronized LocalDate getTanggalPesan() {
        return tanggalPesan;
    }

    public synchronized void setTanggalPesan(LocalDate tanggalPesan) {
        this.tanggalPesan = tanggalPesan;
    }

    public synchronized String getStatus() {
        return status;
    }

    public synchronized void setStatus(String status) {
        this.status = status;
    }

    public synchronized boolean sudahBayar() {
        return sudahBayar;
    }

    public synchronized void setSudahBayar(boolean sudahBayar) {
        this.sudahBayar = sudahBayar;
    }

    public List<DetailSewa> getDaftarDetail() {
        return daftarDetail;
    }

    public List<Pengiriman> getDaftarPengiriman() {
        return daftarPengiriman;
    }

    public synchronized void tampilkan() {
        System.out.println("---- " + id + " ----");
        System.out.println("Anggota : " + (anggota != null ? anggota.getNama() : "-"));
        System.out.println("Alamat  : " + alamatTujuan);
        System.out.println("Status  : " + status);
        for (DetailSewa d : daftarDetail) {
            System.out.println("  - " + d);
        }
        System.out.println("Total sewa  : Rp" + hitungTotalSewa());
        System.out.println("Total ongkos: Rp" + hitungTotalOngkos());
    }
}
