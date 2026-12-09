/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package toko_jdbc;

/**
 *
 * @author ASUS
 */
import java.sql.*;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.*;

public class JavaToPostgreSQL {
    static Connection conn;
    static PreparedStatement stmt;
    static ResultSet resultSet;
    
    Koneksi postgresConn = new Koneksi();
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        try {
            tampil_barang();
            System.out.print("\nInput kode barang : ");
            String kode = input.nextLine();
            lihat_kode(kode);
            System.out.print("\nInput nama barang : ");
            String nama = input.nextLine();
            lihat_nama(nama);
            ArrayList<Barang> baru = new ArrayList<>();
            baru.add(new Barang("B003", "Buku Tulis", "Alat Tulis", 5000, 6000, 30));
            baru.add(new Barang("B004", "Pulpen", "Alat Tulis", 3000, 4000, 40));
            baru.add(new Barang("B005", "Pensil", "Alat Tulis", 1500, 2000, 50));
            simpan(baru);
            ubah("B003", 10);
            hapus("B003");
        } catch (Exception ex) {
            System.out.println(ex);
        }
    }
    
    static void tampil_barang() throws SQLException {
        try {
            conn = Koneksi.getDBConnection();
            conn.setAutoCommit(false);
            
            String query = "SELECT * FROM barang";
            stmt = conn.prepareStatement(query);
            resultSet = stmt.executeQuery();
            
            int i = 0;
            System.out.println("=========================================");
            System.out.println("DAFTAR BARANG");
            System.out.println("=========================================");
        
            while (resultSet.next()) {
                System.out.println("Kode barang: " + resultSet.getString(1));
                System.out.println("Nama barang: " + resultSet.getString(2));
                System.out.println("Kategori   : " + resultSet.getString(3));
                System.out.println("Harga beli : " + resultSet.getString(4));
                System.out.println("Harga jual : " + resultSet.getString(5));
                System.out.println("Stok       : " + resultSet.getString(6));
                System.out.println("-----------------------------------------");
                i++;
            }
            System.out.println("Jumlah barang: " + i);
            System.out.println("=========================================");
        
        } catch (SQLException exception) {
            System.out.println(exception);
        } finally {
            if (null != resultSet) {
                resultSet.close();
            }
            if (null != stmt) {
                stmt.close();
            }
            if (null != conn) {
                conn.close();
            }
        }
    }
    
    public static void lihat_kode(String kode) throws SQLException {
        String sql = "SELECT kode, nama, kategori, hargabeli, hargajual, stok"
                + " FROM barang WHERE kode = ?";
        
        if(kode.matches("[A-Z][0-9]{3}") != true) {
            throw new SQLException("Format kode yang dimasukkan salah!");
        }
        try {
            conn = Koneksi.getDBConnection();
            conn.setAutoCommit(false);
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, kode);
            resultSet = stmt.executeQuery();
            
            int i = 0;
            System.out.println("\n\n=========================================");
            System.out.println("DAFTAR BARANG");
            System.out.println("=========================================");
        
            if (resultSet.next()) {
                System.out.println("Kode barang: " + resultSet.getString(1));
                System.out.println("Nama barang: " + resultSet.getString(2));
                System.out.println("Kategori   : " + resultSet.getString(3));
                System.out.println("Harga beli : " + resultSet.getString(4));
                System.out.println("Harga jual : " + resultSet.getString(5));
                System.out.println("Stok       : " + resultSet.getString(6));
                System.out.println("-----------------------------------------");
                i++;
            }
            System.out.println("Jumlah barang: " + i);
            System.out.println("=========================================");
        
        } catch (SQLException exception) {
            System.out.println(exception);
        } finally {
            if (null != resultSet) {
                resultSet.close();
            }
            if (null != stmt) {
                stmt.close();
            }
            if (null != conn) {
                conn.close();
            }
        }
    }
    
    public static void lihat_nama(String nama) throws SQLException {
        String sql = "SELECT kode, nama, kategori, hargabeli, hargajual, stok"
                + " FROM barang WHERE nama ILIKE ?";
        
        try {
            conn = Koneksi.getDBConnection();
            conn.setAutoCommit(false);
            
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, "%" + nama + "%");
            resultSet = stmt.executeQuery();
            
            int i = 0;
            System.out.println("\n\n=========================================");
            System.out.println("DAFTAR BARANG");
            System.out.println("=========================================");
        
            if (resultSet.next()) {
                System.out.println("Kode barang: " + resultSet.getString(1));
                System.out.println("Nama barang: " + resultSet.getString(2));
                System.out.println("Kategori   : " + resultSet.getString(3));
                System.out.println("Harga beli : " + resultSet.getString(4));
                System.out.println("Harga jual : " + resultSet.getString(5));
                System.out.println("Stok       : " + resultSet.getString(6));
                System.out.println("-----------------------------------------");
                i++;
            }
            System.out.println("Jumlah barang: " + i);
            System.out.println("=========================================");
        
        } catch (SQLException exception) {
            System.out.println(exception);
        } finally {
            if (null != resultSet) {
                resultSet.close();
            }
            if (null != stmt) {
                stmt.close();
            }
            if (null != conn) {
                conn.close();
            }
        }
    }
    
    static int simpan(ArrayList<Barang> r) throws SQLException {
        String sql = "INSERT INTO barang " + "(kode, nama, kategori, hargabeli, hargajual, stok)"
                + " VALUES (?,?,?,?,?,?) ON CONFLICT DO NOTHING";
        int jumlah = 0;
        try(Connection con = Koneksi.getDBConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            for(Barang b: r) {
                ps.setString(1, b.getKode());
                ps.setString(2, b.getNama());
                ps.setString(3, b.getKategori());
                ps.setInt(4, b.getHargaBeli());
                ps.setInt(5, b.getHargaJual());
                ps.setInt(6, b.getStok());
                int hasil = ps.executeUpdate();
                if(hasil  == 0) {
                    System.out.println("Maaf data " + b.getNama() + " sudah tersedia.");
                } else {
                    jumlah += hasil;
                    System.out.println("Data " + b.getNama() + "berhasil disimpan.");
                }
            }
        }
        System.out.println("Jumlah baris tersimpan: " + jumlah);
        return jumlah;
    }
    
    public static int ubah(String kode, int stok) throws SQLException {
        String sql = "UPDATE barang SET stok = ? WHERE kode = ?";
        
        try(Connection con = Koneksi.getDBConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(2, kode);
            ps.setInt(1, stok);
            int hasil = ps.executeUpdate();
            System.out.println("Jumlah Baris berubah: " + hasil);
            return hasil;
        }
    }
    
    public static int hapus(String kode) throws SQLException {
        String sql = "DELETE FROM barang WHERE kode = ?";
        
        try(Connection con = Koneksi.getDBConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, kode);
            int hasil = ps.executeUpdate();
            System.out.println("Jumlah Baris dihapus: " + hasil);
            return hasil;
        }
    }
}
