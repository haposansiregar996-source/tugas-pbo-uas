package com.penjualan.dao;

import com.penjualan.model.Barang;
import com.penjualan.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi CrudDao untuk entitas Barang.
 * Berisi seluruh operasi database terkait tabel tb_barang, termasuk
 * pencarian data barang.
 */
public class BarangDao implements CrudDao<Barang> {

    @Override
    public boolean tambah(Barang b) throws SQLException {
        String sql = "INSERT INTO tb_barang (kode_barang, nama_barang, kategori, harga, stok) VALUES (?,?,?,?,?)";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBarang());
            ps.setString(2, b.getNamaBarang());
            ps.setString(3, b.getKategori());
            ps.setDouble(4, b.getHarga());
            ps.setInt(5, b.getStok());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubah(Barang b) throws SQLException {
        String sql = "UPDATE tb_barang SET kode_barang=?, nama_barang=?, kategori=?, harga=?, stok=? WHERE id=?";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getKodeBarang());
            ps.setString(2, b.getNamaBarang());
            ps.setString(3, b.getKategori());
            ps.setDouble(4, b.getHarga());
            ps.setInt(5, b.getStok());
            ps.setInt(6, b.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM tb_barang WHERE id=?";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Barang cariById(int id) throws SQLException {
        String sql = "SELECT * FROM tb_barang WHERE id=?";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Barang> tampilkanSemua() throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_barang ORDER BY nama_barang";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * Mencari barang berdasarkan kata kunci pada kode atau nama barang.
     * Digunakan untuk fitur "Pencarian Data Barang".
     */
    public List<Barang> cariByKataKunci(String kataKunci) throws SQLException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_barang WHERE kode_barang LIKE ? OR nama_barang LIKE ? OR kategori LIKE ? ORDER BY nama_barang";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String kw = "%" + kataKunci + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Barang mapRow(ResultSet rs) throws SQLException {
        return new Barang(
                rs.getInt("id"),
                rs.getString("kode_barang"),
                rs.getString("nama_barang"),
                rs.getString("kategori"),
                rs.getDouble("harga"),
                rs.getInt("stok")
        );
    }
}
