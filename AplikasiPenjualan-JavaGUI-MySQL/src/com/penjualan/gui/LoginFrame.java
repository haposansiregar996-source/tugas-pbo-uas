package com.penjualan.gui;

import com.penjualan.dao.UserDao;
import com.penjualan.exception.AutentikasiException;
import com.penjualan.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Form Login aplikasi. Melakukan autentikasi user melalui UserDao.login()
 * dan menangani exception (AutentikasiException, SQLException) dengan
 * menampilkan pesan yang sesuai kepada pengguna.
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final UserDao userDao = new UserDao();

    public LoginFrame() {
        setTitle("Login - Aplikasi Penjualan");
        setSize(380, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initKomponen();
    }

    private void initKomponen() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JLabel judul = new JLabel("APLIKASI PENJUALAN", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(judul, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> prosesLogin());
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(btnLogin, gbc);

        JLabel info = new JLabel("<html><center><small>Default: admin / admin123</small></center></html>", SwingConstants.CENTER);
        gbc.gridy = 4;
        panel.add(info, gbc);

        add(panel);

        // Enter key pada password field langsung memicu login
        txtPassword.addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userDao.login(username, password);
            JOptionPane.showMessageDialog(this, "Selamat datang, " + user.getNama() + "!");
            new MainFrame(user).setVisible(true);
            dispose();
        } catch (AutentikasiException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Gagal", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Terjadi kesalahan koneksi database:\n" + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
