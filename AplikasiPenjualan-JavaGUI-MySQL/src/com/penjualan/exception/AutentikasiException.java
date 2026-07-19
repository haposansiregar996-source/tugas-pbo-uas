package com.penjualan.exception;

/**
 * Exception kustom yang dilempar ketika proses login/autentikasi user gagal,
 * misalnya karena username atau password salah.
 */
public class AutentikasiException extends Exception {

    public AutentikasiException(String pesan) {
        super(pesan);
    }
}
