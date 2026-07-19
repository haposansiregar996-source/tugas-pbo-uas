package com.penjualan.gui;

import com.penjualan.dao.PelangganDao;
import com.penjualan.model.Pelanggan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel untuk mengelola data pelanggan: tambah, ubah, hapus, dan pencarian.
 */
public class PelangganPanel extends JPanel {

    private final PelangganDao pelangganDao = new PelangganDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Kode", "Nama", "Alamat", "Telepon"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private final JTextField txtKode = new JTextField(12);
    private final JTextField txtNama = new JTextField(12);
    private final JTextField txtAlamat = new JTextField(12);
    private final JTextField txtTelepon = new JTextField(12);
    private final JTextField txtCari = new JTextField(15);

    private int idTerpilih = -1;

    public PelangganPanel() {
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

        JPanel panelForm = new JPanel(new GridLayout(2, 4, 5, 5));
        panelForm.add(new JLabel("Kode Pelanggan:"));
        panelForm.add(new JLabel("Nama:"));
        panelForm.add(new JLabel("Alamat:"));
        panelForm.add(new JLabel("Telepon:"));
        panelForm.add(txtKode);
        panelForm.add(txtNama);
        panelForm.add(txtAlamat);
        panelForm.add(txtTelepon);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan Form");
        btnTambah.addActionListener(e -> tambahPelanggan());
        btnUbah.addActionListener(e -> ubahPelanggan());
        btnHapus.addActionListener(e -> hapusPelanggan());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari (kode/nama/telepon):"));
        panelCari.add(txtCari);
        JButton btnCari = new JButton("Cari");
        JButton btnTampilSemua = new JButton("Tampilkan Semua");
        btnCari.addActionListener(e -> cariPelanggan());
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
            isiTabel(pelangganDao.tampilkanSemua());
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void cariPelanggan() {
        String kw = txtCari.getText().trim();
        if (kw.isEmpty()) {
            muatData();
            return;
        }
        try {
            List<Pelanggan> list = pelangganDao.cariByKataKunci(kw);
            isiTabel(list);
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Data pelanggan tidak ditemukan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void isiTabel(List<Pelanggan> list) {
        model.setRowCount(0);
        for (Pelanggan p : list) {
            model.addRow(new Object[]{p.getId(), p.getKodePelanggan(), p.getNama(), p.getAlamat(), p.getTelepon()});
        }
    }

    private void tambahPelanggan() {
        try {
            Pelanggan p = new Pelanggan(0, txtKode.getText().trim(), txtNama.getText().trim(),
                    txtAlamat.getText().trim(), txtTelepon.getText().trim());
            if (pelangganDao.tambah(p)) {
                JOptionPane.showMessageDialog(this, "Pelanggan berhasil ditambahkan.");
                bersihkanForm();
                muatData();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void ubahPelanggan() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pelanggan pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            Pelanggan p = new Pelanggan(idTerpilih, txtKode.getText().trim(), txtNama.getText().trim(),
                    txtAlamat.getText().trim(), txtTelepon.getText().trim());
            if (pelangganDao.ubah(p)) {
                JOptionPane.showMessageDialog(this, "Pelanggan berhasil diubah.");
                bersihkanForm();
                muatData();
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void hapusPelanggan() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pelanggan pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus pelanggan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (pelangganDao.hapus(idTerpilih)) {
                JOptionPane.showMessageDialog(this, "Pelanggan berhasil dihapus.");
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
        txtAlamat.setText(String.valueOf(model.getValueAt(row, 3)));
        txtTelepon.setText(String.valueOf(model.getValueAt(row, 4)));
    }

    private void bersihkanForm() {
        idTerpilih = -1;
        txtKode.setText("");
        txtNama.setText("");
        txtAlamat.setText("");
        txtTelepon.setText("");
        tabel.clearSelection();
    }

    private void tampilkanError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Terjadi kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
