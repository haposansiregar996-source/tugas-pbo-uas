package com.penjualan.gui;

import com.penjualan.dao.UserDao;
import com.penjualan.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

/**
 * Panel untuk mengelola data user aplikasi (hanya dapat diakses oleh ADMIN).
 */
public class UserPanel extends JPanel {

    private final UserDao userDao = new UserDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Username", "Nama", "Role"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    private final JTextField txtUsername = new JTextField(12);
    private final JTextField txtNama = new JTextField(12);
    private final JPasswordField txtPassword = new JPasswordField(12);
    private final JComboBox<String> cbRole = new JComboBox<>(new String[]{"ADMIN", "KASIR"});

    private int idTerpilih = -1;

    public UserPanel() {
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
        panelForm.add(new JLabel("Username:"));
        panelForm.add(new JLabel("Nama:"));
        panelForm.add(new JLabel("Password:"));
        panelForm.add(new JLabel("Role:"));
        panelForm.add(txtUsername);
        panelForm.add(txtNama);
        panelForm.add(txtPassword);
        panelForm.add(cbRole);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan Form");
        btnTambah.addActionListener(e -> tambahUser());
        btnUbah.addActionListener(e -> ubahUser());
        btnHapus.addActionListener(e -> hapusUser());
        btnBersihkan.addActionListener(e -> bersihkanForm());
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        panelUtama.add(panelForm);
        panelUtama.add(panelTombol);
        return panelUtama;
    }

    private void muatData() {
        try {
            model.setRowCount(0);
            for (User u : userDao.tampilkanSemua()) {
                model.addRow(new Object[]{u.getId(), u.getUsername(), u.getNama(), u.getRole()});
            }
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void tambahUser() {
        try {
            User u = new User(0, txtNama.getText().trim(), txtUsername.getText().trim(),
                    new String(txtPassword.getPassword()), (String) cbRole.getSelectedItem());
            if (userDao.tambah(u)) {
                JOptionPane.showMessageDialog(this, "User berhasil ditambahkan.");
                bersihkanForm();
                muatData();
            }
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void ubahUser() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data user pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            User u = new User(idTerpilih, txtNama.getText().trim(), txtUsername.getText().trim(),
                    new String(txtPassword.getPassword()), (String) cbRole.getSelectedItem());
            if (userDao.ubah(u)) {
                JOptionPane.showMessageDialog(this, "User berhasil diubah.");
                bersihkanForm();
                muatData();
            }
        } catch (SQLException ex) {
            tampilkanError(ex);
        }
    }

    private void hapusUser() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data user pada tabel terlebih dahulu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus user ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (userDao.hapus(idTerpilih)) {
                JOptionPane.showMessageDialog(this, "User berhasil dihapus.");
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
        txtUsername.setText(String.valueOf(model.getValueAt(row, 1)));
        txtNama.setText(String.valueOf(model.getValueAt(row, 2)));
        cbRole.setSelectedItem(String.valueOf(model.getValueAt(row, 3)));
        txtPassword.setText("");
    }

    private void bersihkanForm() {
        idTerpilih = -1;
        txtUsername.setText("");
        txtNama.setText("");
        txtPassword.setText("");
        cbRole.setSelectedIndex(0);
        tabel.clearSelection();
    }

    private void tampilkanError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Terjadi kesalahan database:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
