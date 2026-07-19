package com.penjualan.gui;

import com.penjualan.model.User;

import javax.swing.*;
import java.awt.*;

/**
 * Frame utama aplikasi setelah login berhasil. Menyediakan menu untuk
 * berpindah antar fitur: CRUD User, Barang, Pelanggan, Transaksi, Laporan.
 * Menu "CRUD Data User" hanya tampil untuk role ADMIN (contoh penerapan
 * otorisasi sederhana berbasis role).
 */
public class MainFrame extends JFrame {

    private final User userLogin;
    private final JPanel panelKonten = new JPanel(new BorderLayout());

    public MainFrame(User userLogin) {
        this.userLogin = userLogin;
        setTitle("Aplikasi Penjualan - Login sebagai " + userLogin.getNama() + " (" + userLogin.getRole() + ")");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initKomponen();
    }

    private void initKomponen() {
        setJMenuBar(buatMenuBar());

        JLabel selamat = new JLabel("Selamat datang, " + userLogin.tampilkanInfo(), SwingConstants.CENTER);
        selamat.setFont(new Font("SansSerif", Font.PLAIN, 14));
        panelKonten.add(selamat, BorderLayout.CENTER);

        add(panelKonten);
    }

    private JMenuBar buatMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuMaster = new JMenu("Master Data");
        JMenuItem miBarang = new JMenuItem("Data Barang");
        miBarang.addActionListener(e -> tampilkanPanel(new BarangPanel()));
        JMenuItem miPelanggan = new JMenuItem("Data Pelanggan");
        miPelanggan.addActionListener(e -> tampilkanPanel(new PelangganPanel()));
        menuMaster.add(miBarang);
        menuMaster.add(miPelanggan);

        if (userLogin.isAdmin()) {
            JMenuItem miUser = new JMenuItem("Data User");
            miUser.addActionListener(e -> tampilkanPanel(new UserPanel()));
            menuMaster.add(miUser);
        }

        JMenu menuTransaksi = new JMenu("Transaksi");
        JMenuItem miTransaksi = new JMenuItem("Transaksi Penjualan");
        miTransaksi.addActionListener(e -> tampilkanPanel(new TransaksiPanel(userLogin)));
        menuTransaksi.add(miTransaksi);

        JMenu menuLaporan = new JMenu("Laporan");
        JMenuItem miLaporan = new JMenuItem("Laporan Penjualan");
        miLaporan.addActionListener(e -> tampilkanPanel(new LaporanPanel()));
        menuLaporan.add(miLaporan);

        JMenu menuAkun = new JMenu("Akun");
        JMenuItem miLogout = new JMenuItem("Logout");
        miLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        menuAkun.add(miLogout);

        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        menuBar.add(menuAkun);
        return menuBar;
    }

    private void tampilkanPanel(JPanel panel) {
        panelKonten.removeAll();
        panelKonten.add(panel, BorderLayout.CENTER);
        panelKonten.revalidate();
        panelKonten.repaint();
    }
}
