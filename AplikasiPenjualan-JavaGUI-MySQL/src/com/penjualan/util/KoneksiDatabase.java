package com.penjualan.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kelas utilitas untuk mengelola koneksi ke database MySQL menggunakan JDBC.
 * Menerapkan konsep enkapsulasi: konfigurasi koneksi disembunyikan dari kelas lain
 * dan hanya diakses melalui method statis yang disediakan.
 */
public class KoneksiDatabase {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/db_penjualan?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection koneksi;

    // Konstruktor bersifat private agar kelas ini tidak dapat diinstansiasi (utility class)
    private KoneksiDatabase() {
    }

    /**
     * Membuka dan mengembalikan koneksi ke database.
     * Jika koneksi sudah ada dan masih terbuka, koneksi yang sama akan dikembalikan (singleton).
     */
    public static Connection getKoneksi() throws SQLException {
        try {
            if (koneksi == null || koneksi.isClosed()) {
                Class.forName(DRIVER);
                koneksi = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan. "
                    + "Pastikan mysql-connector-j-x.x.x.jar sudah ditambahkan ke classpath.", e);
        }
        return koneksi;
    }

    /**
     * Menutup koneksi database jika masih terbuka.
     */
    public static void tutupKoneksi() {
        try {
            if (koneksi != null && !koneksi.isClosed()) {
                koneksi.close();
            }
        } catch (SQLException e) {
            System.err.println("Gagal menutup koneksi: " + e.getMessage());
        }
    }
}
