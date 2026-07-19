# Aplikasi Penjualan Berbasis Java GUI dan MySQL

Aplikasi desktop sederhana menggunakan **Java Swing** (GUI) dan **MySQL**
(database) untuk mengelola data barang, pelanggan, dan transaksi penjualan.

## Fitur

- Login (autentikasi user)
- CRUD Data User (khusus role ADMIN)
- CRUD Data Barang
- CRUD Data Pelanggan
- Pencarian Data Barang
- Pencarian Data Pelanggan
- Transaksi Penjualan (keranjang belanja multi-item)
- Laporan Penjualan (per rentang tanggal + total harian)

## Konsep PBO yang Diterapkan

| Konsep | Implementasi |
|---|---|
| Class & Object | Semua entitas (`Barang`, `Pelanggan`, `User`, `Transaksi`, dst) |
| Enkapsulasi | Atribut `private` + getter/setter dengan validasi di `Barang`, `Orang`, dll |
| Inheritance | `User` dan `Pelanggan` extends `Orang` (abstract class) |
| Polimorfisme | Method `tampilkanInfo()` di-override berbeda pada `User` & `Pelanggan`; interface `CrudDao<T>` diimplementasikan berbeda oleh `BarangDao`, `PelangganDao`, `UserDao` |
| Package | `com.penjualan.model`, `.dao`, `.gui`, `.util`, `.exception` |
| Exception Handling | `StokTidakCukupException`, `AutentikasiException`, `DataTidakDitemukanException` (checked exception kustom) |

## Struktur Project

```
src/com/penjualan/
├── Main.java                 -> entry point
├── model/                    -> Orang, User, Pelanggan, Barang, Transaksi, DetailTransaksi, LaporanItem
├── dao/                      -> CrudDao (interface), BarangDao, PelangganDao, UserDao, TransaksiDao, LaporanDao
├── util/                     -> KoneksiDatabase (JDBC)
├── exception/                -> StokTidakCukupException, AutentikasiException, DataTidakDitemukanException
└── gui/                      -> LoginFrame, MainFrame, BarangPanel, PelangganPanel, UserPanel, TransaksiPanel, LaporanPanel

db_penjualan.sql              -> schema database (tabel, stored procedure, function, trigger, view, data awal)
```

## Implementasi Database

- **Stored Procedure**: `sp_tambah_transaksi` — membuat header transaksi baru.
- **Function**: `fn_total_penjualan_harian(tanggal)` — menghitung total penjualan pada tanggal tertentu.
- **Trigger**:
  - `trg_before_insert_detail` — validasi stok sebelum detail transaksi disimpan.
  - `trg_after_insert_detail` — mengurangi stok barang otomatis setiap ada penjualan.
- **View**: `view_laporan_penjualan` — menggabungkan data transaksi, detail, barang, pelanggan, dan kasir untuk laporan.

## Cara Menjalankan

### 1. Siapkan Database
```bash
mysql -u root -p < db_penjualan.sql
```

### 2. Download JDBC Driver
Download **MySQL Connector/J** (`mysql-connector-j-8.x.x.jar`) dari
https://dev.mysql.com/downloads/connector/j/ dan tambahkan ke classpath.

> Catatan: kode juga kompatibel dengan MariaDB Connector/J
> (`org.mariadb.jdbc.Driver` menerima URL berformat `jdbc:mysql://...`).

### 3. Sesuaikan Konfigurasi Koneksi
Edit `src/com/penjualan/util/KoneksiDatabase.java` sesuai konfigurasi
MySQL lokal Anda (URL, username, password).

### 4. Compile & Jalankan
```bash
javac -d bin -cp mysql-connector-j-8.x.x.jar $(find src -name "*.java")
java -cp bin:mysql-connector-j-8.x.x.jar com.penjualan.Main
```

### 5. Login Default
| Username | Password | Role |
|---|---|---|
| admin | admin123 | ADMIN |
| kasir1 | kasir123 | KASIR |

## Status Pengujian

Kode Java (24 file) telah **berhasil dikompilasi** menggunakan `javac`
tanpa error. Skrip database (`db_penjualan.sql`) telah **berhasil diuji
end-to-end** pada MariaDB: login, stored procedure, trigger pengurangan
stok, trigger validasi stok, function total penjualan, dan view laporan
seluruhnya berjalan sesuai rancangan.
