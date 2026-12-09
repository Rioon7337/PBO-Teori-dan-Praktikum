/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toko_jdbc;

/**
 *
 * @author ASUS
 */
public class Barang {
    String kode;
    String nama;
    String kategori;
    int hargabeli;
    int hargajual;
    int stok;
    
    Barang(String kode,String nama,String kategori,int hargabeli,int hargajual,int stok) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.hargabeli = hargabeli;
        this.hargajual = hargajual;
        this.stok = stok;
    }
    
    public String getKode() {
        return kode;
    }
    
    public String getNama() {
        return nama;
    }
    
    public String getKategori() {
        return kategori;
    }
    
    public int getHargaBeli() {
        return hargabeli;
    }
    
    public int getHargaJual() {
        return hargajual;
    }
    
    public int getStok() {
        return stok;
    }
}
