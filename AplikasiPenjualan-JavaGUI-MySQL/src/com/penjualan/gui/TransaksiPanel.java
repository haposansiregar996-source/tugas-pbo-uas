package com.penjualan.gui;

import com.penjualan.dao.BarangDao;
import com.penjualan.dao.PelangganDao;
import com.penjualan.dao.TransaksiDao;
import com.penjualan.exception.StokTidakCukupException;
import com.penjualan.model.Barang;
import com.penjualan.model.DetailTransaksi;
import com.penjualan.model.Pelanggan;
import com.penjualan.model.Transaksi;
import com.penjualan.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel untuk melakukan transaksi penjualan. Kasir memilih pelanggan,
 * menambahkan beberapa item barang beserta jumlahnya, lalu menyimpan
 * transaksi. Penyimpanan memanfaatkan TransaksiDao yang di baliknya
 * memanggil stored procedure serta menangani StokTidakCukupException.
 */
public class TransaksiPanel extends JPanel {

    private final User kasirLogin;
    private final BarangDao barangDao = new BarangDao();
    private final PelangganDao pelangganDao = new PelangganDao();
    private final TransaksiDao transaksiDao = new TransaksiDao();

    private final Transaksi transaksiBerjalan = new Transaksi();

    private final JComboBox<Pelanggan> cbPelanggan = new JComboBox<>();
    private final JComboBox<Barang> cbBarang = new JComboBox<>();
    private final JTextField txtQty = new JTextField(5);
    private final DefaultTableModel modelDetail = new DefaultTableModel(
            new Object[]{"Kode", "Nama Barang", "Qty", "Harga", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabelDetail = new JTable(modelDetail);
    private final JLabel lblTotal = new JLabel("Total: Rp 0");

    public TransaksiPanel(User kasirLogin) {
        this.kasirLogin = kasirLogin;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buatPanelAtas(), BorderLayout.NORTH);
        add(new JScrollPane(tabelDetail), BorderLayout.CENTER);
        add(buatPanelBawah(), BorderLayout.SOUTH);

        muatComboBox();
    }

    private JPanel buatPanelAtas() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel panelPelanggan = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelPelanggan.add(new JLabel("Pelanggan:"));
        panelPelanggan.add(cbPelanggan);

        JPanel panelItem = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelItem.add(new JLabel("Barang:"));
        panelItem.add(cbBarang);
        panelItem.add(new JLabel("Qty:"));
        panelItem.add(txtQty);
        JButton btnTambahItem = new JButton("Tambah ke Keranjang");
        btnTambahItem.addActionListener(e -> tambahItem());
        panelItem.add(btnTambahItem);

        panel.add(panelPelanggan);
        panel.add(panelItem);
        return panel;
    }

    private JPanel buatPanelBawah() {
        JPanel panel = new JPanel(new BorderLayout());
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSimpan = new JButton("Simpan Transaksi");
        JButton btnBatal = new JButton("Batalkan Keranjang");
        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnBatal.addActionListener(e -> resetKeranjang());
        panelTombol.add(btnSimpan);
        panelTombol.add(btnBatal);

        panel.add(panelTombol, BorderLayout.WEST);
        panel.add(lblTotal, BorderLayout.EAST);
        return panel;
    }

    private void muatComboBox() {
        try {
            List<Pelanggan> pelangganList = pelangganDao.tampilkanSemua();
            cbPelanggan.removeAllItems();
            for (Pelanggan p : pelangganList) {
                cbPelanggan.addItem(p);
            }

            List<Barang> barangList = barangDao.tampilkanSemua();
            cbBarang.removeAllItems();
            for (Barang b : barangList) {
                cbBarang.addItem(b);
            }
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void tambahItem() {
        Barang barang = (Barang) cbBarang.getSelectedItem();
        if (barang == null) {
            JOptionPane.showMessageDialog(this, "Data barang belum tersedia.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(txtQty.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Qty harus berupa angka.", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            DetailTransaksi detail = new DetailTransaksi(barang, qty);
            transaksiBerjalan.tambahDetail(detail);
            modelDetail.addRow(new Object[]{barang.getKodeBarang(), barang.getNamaBarang(), qty, barang.getHarga(), detail.getSubtotal()});
            lblTotal.setText("Total: Rp " + transaksiBerjalan.getTotal());
            txtQty.setText("");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpanTransaksi() {
        if (transaksiBerjalan.getDetailList().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Pelanggan pelanggan = (Pelanggan) cbPelanggan.getSelectedItem();
        if (pelanggan == null) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        transaksiBerjalan.setPelanggan(pelanggan);
        transaksiBerjalan.setKasir(kasirLogin);
        transaksiBerjalan.setNoTransaksi("TRX" + System.currentTimeMillis());

        try {
            int idTransaksi = transaksiDao.simpanTransaksi(transaksiBerjalan);
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan dengan ID: " + idTransaksi);
            resetKeranjang();
            muatComboBox(); // refresh stok barang setelah trigger mengurangi stok
        } catch (StokTidakCukupException ex) {
            // Menangkap exception kustom akibat stok tidak mencukupi
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stok Tidak Cukup", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void resetKeranjang() {
        transaksiBerjalan.getDetailList().clear();
        transaksiBerjalan.setTotal(0);
        modelDetail.setRowCount(0);
        lblTotal.setText("Total: Rp 0");
    }

    private void tampilkanError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Terjadi kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
