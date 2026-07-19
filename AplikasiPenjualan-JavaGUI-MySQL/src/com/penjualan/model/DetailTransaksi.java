package com.penjualan.model;

/**
 * Merepresentasikan satu baris detail item dalam sebuah transaksi penjualan.
 */
public class DetailTransaksi {

    private int id;
    private int idTransaksi;
    private Barang barang;
    private int qty;
    private double hargaSatuan;

    public DetailTransaksi() {
    }

    public DetailTransaksi(Barang barang, int qty) {
        this.barang = barang;
        this.qty = qty;
        this.hargaSatuan = barang.getHarga();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public Barang getBarang() {
        return barang;
    }

    public void setBarang(Barang barang) {
        this.barang = barang;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Qty harus lebih besar dari 0");
        }
        this.qty = qty;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public double getSubtotal() {
        return qty * hargaSatuan;
    }
}
