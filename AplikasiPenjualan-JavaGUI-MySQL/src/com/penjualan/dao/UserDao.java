package com.penjualan.dao;

import com.penjualan.exception.AutentikasiException;
import com.penjualan.model.User;
import com.penjualan.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi CrudDao untuk entitas User, ditambah method login()
 * untuk keperluan autentikasi.
 */
public class UserDao implements CrudDao<User> {

    @Override
    public boolean tambah(User u) throws SQLException {
        String sql = "INSERT INTO tb_user (username, password, nama, role) VALUES (?,?,?,?)";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getNama());
            ps.setString(4, u.getRole());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubah(User u) throws SQLException {
        String sql = "UPDATE tb_user SET username=?, password=?, nama=?, role=? WHERE id=?";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getNama());
            ps.setString(4, u.getRole());
            ps.setInt(5, u.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM tb_user WHERE id=?";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public User cariById(int id) throws SQLException {
        String sql = "SELECT * FROM tb_user WHERE id=?";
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
    public List<User> tampilkanSemua() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_user ORDER BY nama";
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
     * Melakukan validasi login berdasarkan username dan password.
     * Melempar AutentikasiException (checked exception) jika kombinasi
     * username/password tidak ditemukan -> menerapkan exception handling.
     */
    public User login(String username, String password) throws SQLException, AutentikasiException {
        String sql = "SELECT * FROM tb_user WHERE username=? AND password=?";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        throw new AutentikasiException("Username atau password salah!");
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("nama"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("role")
        );
    }
}
