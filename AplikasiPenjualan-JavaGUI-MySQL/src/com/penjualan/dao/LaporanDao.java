package com.penjualan.dao;

import com.penjualan.model.LaporanItem;
import com.penjualan.util.KoneksiDatabase;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk fitur Laporan Penjualan.
 * Mengambil data dari VIEW "view_laporan_penjualan" dan menghitung total
 * menggunakan FUNCTION "fn_total_penjualan_harian" yang didefinisikan di
 * database.
 */
public class LaporanDao {

    /**
     * Menampilkan detail laporan penjualan pada rentang tanggal tertentu
     * dengan mengambil data langsung dari VIEW view_laporan_penjualan.
     */
    public List<LaporanItem> tampilkanLaporan(Date tanggalMulai, Date tanggalAkhir) throws SQLException {
        List<LaporanItem> list = new ArrayList<>();
        String sql = "SELECT * FROM view_laporan_penjualan WHERE tanggal BETWEEN ? AND ? ORDER BY tanggal";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, tanggalMulai);
            ps.setDate(2, tanggalAkhir);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LaporanItem item = new LaporanItem();
                    item.setNoTransaksi(rs.getString("no_transaksi"));
                    item.setTanggal(rs.getTimestamp("tanggal"));
                    item.setNamaPelanggan(rs.getString("nama_pelanggan"));
                    item.setNamaKasir(rs.getString("nama_kasir"));
                    item.setNamaBarang(rs.getString("nama_barang"));
                    item.setQty(rs.getInt("qty"));
                    item.setHargaSatuan(rs.getDouble("harga_satuan"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    /**
     * Mengambil total penjualan pada tanggal tertentu dengan memanggil
     * FUNCTION fn_total_penjualan_harian(tanggal) di database.
     */
    public double totalPenjualanHarian(Date tanggal) throws SQLException {
        String sql = "SELECT fn_total_penjualan_harian(?) AS total";
        try (Connection con = KoneksiDatabase.getKoneksi();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, tanggal);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
        }
        return 0;
    }
}
