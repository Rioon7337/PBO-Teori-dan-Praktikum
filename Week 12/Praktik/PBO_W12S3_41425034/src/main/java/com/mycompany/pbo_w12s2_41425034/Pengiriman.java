package com.mycompany.pbo_w12s2_41425034;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

// Satu kali pengiriman atau pengembalian barang
public class Pengiriman implements Biaya {

    // penghitung untuk nomor resi otomatis yang thread-safe
    private static final AtomicInteger nomorTerakhir = new AtomicInteger(0);

    private final String nomorResi;
    private String jenis;      // PENGIRIMAN atau PENGEMBALIAN
    private String metode;     // AMBIL_DI_GUDANG, DIKIRIM_KE_ALAMAT, KEMBALI_KE_GUDANG, DIJEMPUT_DI_ALAMAT
    private LocalDate tanggal;
    private int ongkos;
    private final List<DetailSewa> daftarBarang = new CopyOnWriteArrayList<>();

    public Pengiriman(String jenis, String metode, LocalDate tanggal) {
        // Validasi kesesuaian metode logistik dengan jenis transaksi
        if ("PENGIRIMAN".equalsIgnoreCase(jenis)) {
            if ("KEMBALI_KE_GUDANG".equalsIgnoreCase(metode) || "DIJEMPUT_DI_ALAMAT".equalsIgnoreCase(metode)) {
                throw new IllegalArgumentException("Metode pengembalian tidak dapat digunakan untuk pengiriman barang");
            }
        } else if ("PENGEMBALIAN".equalsIgnoreCase(jenis)) {
            if ("DIKIRIM_KE_ALAMAT".equalsIgnoreCase(metode)) {
                throw new IllegalArgumentException("Metode pengiriman tidak dapat digunakan untuk pengembalian barang");
            }
        }

        this.nomorResi = String.format("RSI-%04d", nomorTerakhir.incrementAndGet());
        this.jenis = jenis;
        this.metode = metode;
        this.tanggal = tanggal;

        // ongkos hanya ada kalau barang diantar atau dijemput ke alamat
        if ("DIKIRIM_KE_ALAMAT".equalsIgnoreCase(metode) || "DIJEMPUT_DI_ALAMAT".equalsIgnoreCase(metode)) {
            this.ongkos = 10000;
        } else {
            this.ongkos = 0;
        }
    }

    public static void resetNomorTerakhir() {
        nomorTerakhir.set(0);
    }

    public static int getCounterNomorTerakhir() {
        return nomorTerakhir.get();
    }

    public String getNomorResi() {
        return nomorResi;
    }

    public synchronized String getJenis() {
        return jenis;
    }

    public synchronized void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public synchronized String getMetode() {
        return metode;
    }

    public synchronized void setMetode(String metode) {
        this.metode = metode;
    }

    public synchronized LocalDate getTanggal() {
        return tanggal;
    }

    public synchronized void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public void tambahBarang(DetailSewa d) {
        if (d != null) {
            daftarBarang.add(d);
        }
    }

    public List<DetailSewa> getDaftarBarang() {
        return daftarBarang;
    }

    // dipanggil saat barang sampai di tangan penyewa
    // Thread-safe: dilindungi synchronized agar royalti tidak terhitung ganda
    public synchronized void tandaiDiterima(LocalDate tanggalTerima) {
        for (DetailSewa d : daftarBarang) {
            if ("Dikirim".equalsIgnoreCase(d.getStatus())) {
                d.catatTanggalSewa(tanggalTerima);
                d.setStatus("Dalam Masa Sewa");
                if (d.getBarang() != null) {
                    d.getBarang().sewa();

                    // kalau barang ini milik anggota, pemiliknya dapat royalti
                    Anggota pemilik = d.getBarang().getPemilik();
                    if (pemilik != null) {
                        int royalti = d.getHargaSewa() * pemilik.getPersenRoyalti() / 100;
                        pemilik.tambahSaldo(royalti);
                        System.out.println("  Royalti Rp" + royalti + " untuk " + pemilik.getNama());
                    }
                }
            }
        }
    }

    public synchronized int getOngkos() {
        return ongkos;
    }

    public synchronized void setOngkos(int ongkos) {
        this.ongkos = ongkos;
    }

    @Override
    public synchronized int hitungTotal() {
        return ongkos;
    }

    @Override
    public String getKeterangan() {
        return jenis + " " + nomorResi;
    }

    public synchronized void tampilkan() {
        System.out.println("--- " + jenis + " " + nomorResi + " ---");
        System.out.println("Metode : " + metode);
        System.out.println("Tanggal: " + tanggal);
        System.out.println("Ongkos : Rp" + ongkos);
        for (DetailSewa d : daftarBarang) {
            System.out.println("  - " + d.getBarang());
        }
    }
}
