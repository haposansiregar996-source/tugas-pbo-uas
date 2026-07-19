package com.penjualan.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface generik yang mendefinisikan kontrak operasi CRUD standar.
 * Setiap DAO (BarangDao, PelangganDao, UserDao) mengimplementasikan interface
 * ini dengan caranya masing-masing -> menerapkan konsep POLIMORFISME
 * (interface polymorphism) sekaligus abstraksi.
 */
public interface CrudDao<T> {

    boolean tambah(T data) throws SQLException;

    boolean ubah(T data) throws SQLException;

    boolean hapus(int id) throws SQLException;

    T cariById(int id) throws SQLException;

    List<T> tampilkanSemua() throws SQLException;
}
