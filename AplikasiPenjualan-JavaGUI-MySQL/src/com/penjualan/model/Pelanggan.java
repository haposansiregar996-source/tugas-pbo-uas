package com.penjualan.model;

/**
 * Kelas Pelanggan merepresentasikan data pelanggan toko.
 * Merupakan subclass dari Orang (inheritance).
 */
public class Pelanggan extends Orang {

    private String kodePelanggan;
    private String alamat;
    private String telepon;

    public Pelanggan() {
        super();
    }

    public Pelanggan(int id, String kodePelanggan, String nama, String alamat, String telepon) {
        super(id, nama);
        this.kodePelanggan = kodePelanggan;
        this.alamat = alamat;
        this.telepon = telepon;
    }

    public String getKodePelanggan() {
        return kodePelanggan;
    }

    public void setKodePelanggan(String kodePelanggan) {
        this.kodePelanggan = kodePelanggan;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getTelepon() {
        return telepon;
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon;
    }

    /**
     * Implementasi method abstrak tampilkanInfo() -> POLIMORFISME.
     * Isi/format informasi berbeda dengan yang ada di kelas User.
     */
    @Override
    public String tampilkanInfo() {
        return "Pelanggan#" + getId() + " - " + getKodePelanggan() + " - " + getNama()
                + " | " + alamat + " | " + telepon;
    }
}
