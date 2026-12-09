/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package toko_jdbc;

/**
 *
 * @author ASUS
 */

import java.sql.*;

public class Koneksi {
    private static final String DB_DRIVER = "org.postgresql.Driver";
    private static final String DB_CONNECTION = "jdbc:postgresql://localhost:5432/db_toko";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "Rein25/08/07";
    
    public static Connection getDBConnection() throws SQLException { 
        Connection connection = null;
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException exception) {
            System.out.println("Driver tidak ditemukan " + exception);
        }
        try {
            connection = DriverManager.getConnection(DB_CONNECTION, DB_USER, DB_PASSWORD);
            System.out.println("Koneksi Berhasil");
            return connection;
        } catch (SQLException exception) {
            System.out.println("Koneksi gagal " + exception);
        }
        return connection;
    }
}
