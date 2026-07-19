package com.penjualan.model;

/**
 * Kelas Barang merepresentasikan data barang yang dijual.
 * Atribut private -> enkapsulasi. Akses hanya melalui getter/setter yang
 * juga melakukan validasi sederhana.
 */
public class Barang {

    private int id;
    private String kodeBarang;
    private String namaBarang;
    private String kategori;
    private double harga;
    private int stok;

    public Barang() {
    }

    public Barang(int id, String kodeBarang, String namaBarang, String kategori, double harga, int stok) {
        this.id = id;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        setHarga(harga);
        setStok(stok);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public void setKodeBarang(String kodeBarang) {
        this.kodeBarang = kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    @Override
    public String toString() {
        return kodeBarang + " - " + namaBarang + " (Stok: " + stok + ", Harga: " + harga + ")";
    }
}
