package com.penjualan.exception;

/**
 * Exception kustom (checked exception) yang dilempar ketika stok barang
 * tidak cukup untuk memenuhi jumlah yang diminta dalam transaksi penjualan.
 * Menerapkan konsep exception handling dan inheritance (extends Exception).
 */
public class StokTidakCukupException extends Exception {

    private final String namaBarang;
    private final int stokTersedia;
    private final int jumlahDiminta;

    public StokTidakCukupException(String namaBarang, int stokTersedia, int jumlahDiminta) {
        super("Stok tidak cukup untuk barang '" + namaBarang + "'. Tersedia: "
                + stokTersedia + ", diminta: " + jumlahDiminta);
        this.namaBarang = namaBarang;
        this.stokTersedia = stokTersedia;
        this.jumlahDiminta = jumlahDiminta;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public int getJumlahDiminta() {
        return jumlahDiminta;
    }
}
