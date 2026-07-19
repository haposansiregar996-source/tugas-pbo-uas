package com.penjualan.model;

/**
 * Superclass abstrak yang merepresentasikan seseorang secara umum.
 * Digunakan sebagai induk (parent class) dari User dan Pelanggan.
 * Menerapkan konsep inheritance dan abstraksi (abstract class).
 * Atribut bersifat private untuk menerapkan enkapsulasi, hanya dapat diakses
 * melalui getter/setter.
 */
public abstract class Orang {

    private int id;
    private String nama;

    public Orang() {
    }

    public Orang(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama;
    }

    /**
     * Method abstrak yang wajib diimplementasikan oleh setiap subclass.
     * Setiap turunan Orang (User, Pelanggan) memiliki cara sendiri
     * untuk menampilkan informasi dirinya -> ini adalah bentuk POLIMORFISME.
     */
    public abstract String tampilkanInfo();

    @Override
    public String toString() {
        return tampilkanInfo();
    }
}
