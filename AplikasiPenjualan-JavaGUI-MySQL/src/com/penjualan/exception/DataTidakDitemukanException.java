package com.penjualan.exception;

/**
 * Exception kustom yang dilempar ketika data yang dicari (barang, pelanggan,
 * user, dsb) tidak ditemukan di dalam database.
 */
public class DataTidakDitemukanException extends Exception {

    public DataTidakDitemukanException(String pesan) {
        super(pesan);
    }

    public DataTidakDitemukanException(String pesan, Throwable cause) {
        super(pesan, cause);
    }
}
