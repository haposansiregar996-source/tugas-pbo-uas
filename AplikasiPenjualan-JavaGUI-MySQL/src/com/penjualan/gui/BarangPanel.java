package com.penjualan.gui;

import com.penjualan.dao.BarangDao;
import com.penjualan.model.Barang;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel untuk mengelola data barang: tambah, ubah, hapus, dan pencarian.
 */
public class BarangPanel extends JPanel {

    private final BarangDao barangDao = new BarangDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Kode", "Nama Barang", "Kategori", "Harga", "Stok"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private final JTextField txtKode = new JTextField(12);
    private final JTextField txtNama = new JTextField(12);
    private final JTextField txtKategori = new JTextField(12);
    private final JTextField txtHarga = new JTextField(12);
    private final JTextField txtStok = new JTextField(12);
    private final JTextField txtCari = new JTextField(15);

    private int idTerpilih = -1;

    public BarangPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buatPanelForm(), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        tabel.getSelectionModel().addListSelectionListener(e -> isiFormDariTabel());
        muatData();
    }

    private JPanel buatPanelForm() {
        JPanel panelUtama = new JPanel();
        panelUtama.setLayout(new BoxLayout(panelUtama, BoxLayout.Y_AXIS));

        JPanel panelForm = new JPanel(new GridLayout(2, 5, 5, 5));
        panelForm.add(new JLabel("Kode Barang:"));
        panelForm.add(new JLabel("Nama Barang:"));
        panelForm.add(new JLabel("Kategori:"));
        panelForm.add(new JLabel("Harga:"));
        panelForm.add(new JLabel("Stok:"));
        panelForm.add(txtKode);
        panelForm.add(txtNama);
        panelForm.add(txtKategori);
        panelForm.add(txtHarga);
        panelForm.add(txtStok);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan Form");
        btnTambah.addActionListener(e -> tambahBarang());
        btnUbah.addActionListener(e -> ubahBarang());
        btnHapus.addActionListener(e -> hapusBarang());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari (kode/nama/kategori):"));
        panelCari.add(txtCari);
        JButton btnCari = new JButton("Cari");
        JButton btnTampilSemua = new JButton("Tampilkan Semua");
        btnCari.addActionListener(e -> cariBarang());
        btnTampilSemua.addActionListener(e -> muatData());
        panelCari.add(btnCari);
        panelCari.add(btnTampilSemua);

        panelUtama.add(panelForm);
        panelUtama.add(panelTombol);
        panelUtama.add(panelCari);
        return panelUtama;
    }

    private void muatData() {
        try {
            List<Barang> list = barangDao.tampilkanSemua();
            isiTabel(list);
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void cariBarang() {
        String kw = txtCari.getText().trim();
        if (kw.isEmpty()) {
            muatData();
            return;
        }
        try {
            List<Barang> list = barangDao.cariByKataKunci(kw);
            isiTabel(list);
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Data barang tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void isiTabel(List<Barang> list) {
        model.setRowCount(0);
        for (Barang b : list) {
            model.addRow(new Object[]{b.getId(), b.getKodeBarang(), b.getNamaBarang(), b.getKategori(), b.getHarga(), b.getStok()});
        }
    }

    private void tambahBarang() {
        try {
            Barang b = new Barang(0, txtKode.getText().trim(), txtNama.getText().trim(),
                    txtKategori.getText().trim(), parseHarga(), parseStok());
            if (barangDao.tambah(b)) {
                JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan.");
                bersihkanForm();
                muatData();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga/Stok harus berupa angka yang valid.", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void ubahBarang() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data barang pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Barang b = new Barang(idTerpilih, txtKode.getText().trim(), txtNama.getText().trim(),
                    txtKategori.getText().trim(), parseHarga(), parseStok());
            if (barangDao.ubah(b)) {
                JOptionPane.showMessageDialog(this, "Barang berhasil diubah.");
                bersihkanForm();
                muatData();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga/Stok harus berupa angka yang valid.", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void hapusBarang() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data barang pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus barang ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (barangDao.hapus(idTerpilih)) {
                JOptionPane.showMessageDialog(this, "Barang berhasil dihapus.");
                bersihkanForm();
                muatData();
            }
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void isiFormDariTabel() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            return;
        }
        idTerpilih = (int) model.getValueAt(row, 0);
        txtKode.setText(String.valueOf(model.getValueAt(row, 1)));
        txtNama.setText(String.valueOf(model.getValueAt(row, 2)));
        txtKategori.setText(String.valueOf(model.getValueAt(row, 3)));
        txtHarga.setText(String.valueOf(model.getValueAt(row, 4)));
        txtStok.setText(String.valueOf(model.getValueAt(row, 5)));
    }

    private void bersihkanForm() {
        idTerpilih = -1;
        txtKode.setText("");
        txtNama.setText("");
        txtKategori.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        tabel.clearSelection();
    }

    private double parseHarga() {
        return Double.parseDouble(txtHarga.getText().trim());
    }

    private int parseStok() {
        return Integer.parseInt(txtStok.getText().trim());
    }

    private void tampilkanError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Terjadi kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
