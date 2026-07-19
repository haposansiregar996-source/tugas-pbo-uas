package com.penjualan.dao;

import com.penjualan.exception.StokTidakCukupException;
import com.penjualan.model.DetailTransaksi;
import com.penjualan.model.Transaksi;
import com.penjualan.util.KoneksiDatabase;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

/**
 * DAO untuk menangani proses transaksi penjualan.
 * Proses penyimpanan header transaksi memanfaatkan STORED PROCEDURE
 * (sp_tambah_transaksi) di database, sedangkan pengurangan stok barang
 * otomatis ditangani oleh TRIGGER (trg_after_insert_detail) di sisi database.
 * Method ini juga menerapkan EXCEPTION HANDLING untuk kasus stok tidak cukup.
 */
public class TransaksiDao {

    /**
     * Menyimpan transaksi (header + detail) ke database dalam satu unit kerja
     * (transaction). Jika ada barang dengan stok tidak cukup, proses akan
     * dibatalkan (rollback) dan StokTidakCukupException dilempar.
     */
    public int simpanTransaksi(Transaksi transaksi) throws SQLException, StokTidakCukupException {
        Connection con = KoneksiDatabase.getKoneksi();
        BarangDao barangDao = new BarangDao();
        try {
            con.setAutoCommit(false);

            // Validasi stok di level aplikasi sebelum insert (defensive check)
            for (DetailTransaksi d : transaksi.getDetailList()) {
                var barangTerbaru = barangDao.cariById(d.getBarang().getId());
                if (barangTerbaru == null) {
                    throw new SQLException("Barang dengan id " + d.getBarang().getId() + " tidak ditemukan");
                }
                if (barangTerbaru.getStok() < d.getQty()) {
                    throw new StokTidakCukupException(
                            barangTerbaru.getNamaBarang(), barangTerbaru.getStok(), d.getQty());
                }
            }

            // Panggil stored procedure untuk membuat header transaksi
            int idTransaksi = panggilSpTambahTransaksi(con, transaksi);
            transaksi.setId(idTransaksi);

            // Insert detail transaksi. Trigger di database akan otomatis
            // mengurangi stok barang (trg_after_insert_detail) dan melakukan
            // validasi ulang stok sebagai safety-net (trg_before_insert_detail).
            String sqlDetail = "INSERT INTO tb_detail_transaksi (id_transaksi, id_barang, qty, harga_satuan) VALUES (?,?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(sqlDetail)) {
                for (DetailTransaksi d : transaksi.getDetailList()) {
                    ps.setInt(1, idTransaksi);
                    ps.setInt(2, d.getBarang().getId());
                    ps.setInt(3, d.getQty());
                    ps.setDouble(4, d.getHargaSatuan());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            con.commit();
            return idTransaksi;

        } catch (SQLException | StokTidakCukupException e) {
            con.rollback();
            if (e instanceof SQLException && e.getMessage() != null
                    && e.getMessage().toLowerCase().contains("stok tidak cukup")) {
                // Trigger database melempar error stok -> ubah menjadi exception kustom
                throw new StokTidakCukupException("Barang", 0, 0);
            }
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    /**
     * Memanggil stored procedure sp_tambah_transaksi untuk menyimpan header
     * transaksi dan mengambil ID transaksi baru melalui parameter OUT.
     */
    private int panggilSpTambahTransaksi(Connection con, Transaksi transaksi) throws SQLException {
        String sql = "{CALL sp_tambah_transaksi(?, ?, ?, ?, ?)}";
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, transaksi.getNoTransaksi());
            cs.setInt(2, transaksi.getPelanggan().getId());
            cs.setInt(3, transaksi.getKasir().getId());
            cs.setDouble(4, transaksi.getTotal());
            cs.registerOutParameter(5, Types.INTEGER);
            cs.execute();
            return cs.getInt(5);
        }
    }
}
