package com.penjualan.dao;

import com.penjualan.model.Pelanggan;
import com.penjualan.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi CrudDao untuk entitas Pelanggan.
 */
public class PelangganDao implements CrudDao<Pelanggan> {

    @Override
    public boolean tambah(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO tb_pelanggan (kode_pelanggan, nama, alamat, telepon) VALUES (?,?,?,?)";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getKodePelanggan());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getTelepon());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE tb_pelanggan SET kode_pelanggan=?, nama=?, alamat=?, telepon=? WHERE id=?";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getKodePelanggan());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getAlamat());
            ps.setString(4, p.getTelepon());
            ps.setInt(5, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM tb_pelanggan WHERE id=?";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Pelanggan cariById(int id) throws SQLException {
        String sql = "SELECT * FROM tb_pelanggan WHERE id=?";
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
    public List<Pelanggan> tampilkanSemua() throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_pelanggan ORDER BY nama";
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
     * Mencari pelanggan berdasarkan kata kunci pada kode atau nama.
     * Digunakan untuk fitur "Pencarian Data Pelanggan".
     */
    public List<Pelanggan> cariByKataKunci(String kataKunci) throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_pelanggan WHERE kode_pelanggan LIKE ? OR nama LIKE ? OR telepon LIKE ? ORDER BY nama";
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

    private Pelanggan mapRow(ResultSet rs) throws SQLException {
        return new Pelanggan(
                rs.getInt("id"),
                rs.getString("kode_pelanggan"),
                rs.getString("nama"),
                rs.getString("alamat"),
                rs.getString("telepon")
        );
    }
}
