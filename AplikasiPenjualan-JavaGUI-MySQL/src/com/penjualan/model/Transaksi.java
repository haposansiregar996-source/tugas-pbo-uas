package com.penjualan.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Merepresentasikan sebuah transaksi penjualan yang terdiri dari header
 * (no transaksi, tanggal, pelanggan, kasir) dan beberapa detail item barang.
 * Menerapkan konsep composition (Transaksi memiliki banyak DetailTransaksi).
 */
public class Transaksi {

    private int id;
    private String noTransaksi;
    private Timestamp tanggal;
    private Pelanggan pelanggan;
    private User kasir;
    private double total;
    private final List<DetailTransaksi> detailList = new ArrayList<>();

    public Transaksi() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public void setNoTransaksi(String noTransaksi) {
        this.noTransaksi = noTransaksi;
    }

    public Timestamp getTanggal() {
        return tanggal;
    }

    public void setTanggal(Timestamp tanggal) {
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public User getKasir() {
        return kasir;
    }

    public void setKasir(User kasir) {
        this.kasir = kasir;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public List<DetailTransaksi> getDetailList() {
        return detailList;
    }

    public void tambahDetail(DetailTransaksi detail) {
        detailList.add(detail);
        hitungTotal();
    }

    public void hitungTotal() {
        total = 0;
        for (DetailTransaksi d : detailList) {
            total += d.getSubtotal();
        }
    }
}
