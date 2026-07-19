package com.penjualan.gui;

import com.penjualan.dao.LaporanDao;
import com.penjualan.model.LaporanItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel untuk menampilkan Laporan Penjualan berdasarkan rentang tanggal.
 * Data detail diambil dari VIEW, sedangkan total harian diambil dari
 * FUNCTION yang didefinisikan di database (lihat LaporanDao).
 */
public class LaporanPanel extends JPanel {

    private final LaporanDao laporanDao = new LaporanDao();

    private final JTextField txtTanggalMulai = new JTextField(10);
    private final JTextField txtTanggalAkhir = new JTextField(10);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"No Transaksi", "Tanggal", "Pelanggan", "Kasir", "Barang", "Qty", "Harga", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);
    private final JLabel lblTotalHarian = new JLabel("Total penjualan pada tanggal mulai: Rp 0");

    public LaporanPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buatPanelFilter(), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblTotalHarian, BorderLayout.SOUTH);
    }

    private JPanel buatPanelFilter() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Tanggal Mulai (yyyy-mm-dd):"));
        panel.add(txtTanggalMulai);
        panel.add(new JLabel("Tanggal Akhir (yyyy-mm-dd):"));
        panel.add(txtTanggalAkhir);
        JButton btnTampilkan = new JButton("Tampilkan Laporan");
        btnTampilkan.addActionListener(e -> tampilkanLaporan());
        panel.add(btnTampilkan);
        return panel;
    }

    private void tampilkanLaporan() {
        try {
            Date tanggalMulai = Date.valueOf(txtTanggalMulai.getText().trim());
            Date tanggalAkhir = Date.valueOf(txtTanggalAkhir.getText().trim());

            List<LaporanItem> list = laporanDao.tampilkanLaporan(tanggalMulai, tanggalAkhir);
            model.setRowCount(0);
            for (LaporanItem item : list) {
                model.addRow(new Object[]{
                        item.getNoTransaksi(), item.getTanggal(), item.getNamaPelanggan(),
                        item.getNamaKasir(), item.getNamaBarang(), item.getQty(),
                        item.getHargaSatuan(), item.getSubtotal()
                });
            }

            double totalHarian = laporanDao.totalPenjualanHarian(tanggalMulai);
            lblTotalHarian.setText("Total penjualan pada tanggal " + tanggalMulai + ": Rp " + totalHarian);

            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tidak ada data penjualan pada rentang tanggal tersebut.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal tidak valid. Gunakan format yyyy-mm-dd.", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
