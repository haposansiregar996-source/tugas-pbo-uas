-- =====================================================================
-- DATABASE: db_penjualan
-- Aplikasi Penjualan Berbasis Java GUI dan MySQL
-- Berisi: struktur tabel, stored procedure, function, trigger, dan view
-- =====================================================================

DROP DATABASE IF EXISTS db_penjualan;
CREATE DATABASE db_penjualan;
USE db_penjualan;

-- =====================================================================
-- 1. TABEL
-- =====================================================================

CREATE TABLE tb_user (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nama VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'KASIR') NOT NULL DEFAULT 'KASIR',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tb_barang (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode_barang VARCHAR(20) NOT NULL UNIQUE,
    nama_barang VARCHAR(100) NOT NULL,
    kategori VARCHAR(50),
    harga DECIMAL(12,2) NOT NULL DEFAULT 0,
    stok INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tb_pelanggan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode_pelanggan VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    alamat VARCHAR(200),
    telepon VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tb_transaksi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    no_transaksi VARCHAR(30) NOT NULL UNIQUE,
    tanggal TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    id_pelanggan INT NOT NULL,
    id_user INT NOT NULL,
    total DECIMAL(14,2) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_pelanggan) REFERENCES tb_pelanggan(id),
    FOREIGN KEY (id_user) REFERENCES tb_user(id)
);

CREATE TABLE tb_detail_transaksi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi INT NOT NULL,
    id_barang INT NOT NULL,
    qty INT NOT NULL,
    harga_satuan DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (id_transaksi) REFERENCES tb_transaksi(id) ON DELETE CASCADE,
    FOREIGN KEY (id_barang) REFERENCES tb_barang(id)
);

-- =====================================================================
-- 2. STORED PROCEDURE
--    sp_tambah_transaksi: membuat header transaksi baru dan mengembalikan
--    ID transaksi yang baru dibuat melalui parameter OUT.
-- =====================================================================

DELIMITER $$

CREATE PROCEDURE sp_tambah_transaksi(
    IN p_no_transaksi VARCHAR(30),
    IN p_id_pelanggan INT,
    IN p_id_user INT,
    IN p_total DECIMAL(14,2),
    OUT p_id_transaksi INT
)
BEGIN
    INSERT INTO tb_transaksi (no_transaksi, id_pelanggan, id_user, total)
    VALUES (p_no_transaksi, p_id_pelanggan, p_id_user, p_total);

    SET p_id_transaksi = LAST_INSERT_ID();
END$$

DELIMITER ;

-- =====================================================================
-- 3. FUNCTION
--    fn_total_penjualan_harian: menghitung total penjualan pada tanggal
--    tertentu berdasarkan tabel tb_transaksi.
-- =====================================================================

DELIMITER $$

CREATE FUNCTION fn_total_penjualan_harian(p_tanggal DATE)
RETURNS DECIMAL(14,2)
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE v_total DECIMAL(14,2);

    SELECT COALESCE(SUM(total), 0) INTO v_total
    FROM tb_transaksi
    WHERE DATE(tanggal) = p_tanggal;

    RETURN v_total;
END$$

DELIMITER ;

-- =====================================================================
-- 4. TRIGGER
--    trg_before_insert_detail : memvalidasi stok sebelum detail transaksi
--                                disimpan (safety-net di level database).
--    trg_after_insert_detail  : mengurangi stok barang secara otomatis
--                                setiap kali sebuah detail transaksi
--                                ditambahkan.
-- =====================================================================

DELIMITER $$

CREATE TRIGGER trg_before_insert_detail
BEFORE INSERT ON tb_detail_transaksi
FOR EACH ROW
BEGIN
    DECLARE v_stok INT;

    SELECT stok INTO v_stok FROM tb_barang WHERE id = NEW.id_barang;

    IF v_stok IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Barang tidak ditemukan';
    ELSEIF v_stok < NEW.qty THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Stok tidak cukup untuk memenuhi jumlah transaksi';
    END IF;
END$$

CREATE TRIGGER trg_after_insert_detail
AFTER INSERT ON tb_detail_transaksi
FOR EACH ROW
BEGIN
    UPDATE tb_barang
    SET stok = stok - NEW.qty
    WHERE id = NEW.id_barang;
END$$

DELIMITER ;

-- =====================================================================
-- 5. VIEW
--    view_laporan_penjualan: menggabungkan data transaksi, detail,
--    barang, pelanggan, dan user (kasir) untuk keperluan laporan.
-- =====================================================================

CREATE VIEW view_laporan_penjualan AS
SELECT
    t.no_transaksi,
    t.tanggal,
    p.nama AS nama_pelanggan,
    u.nama AS nama_kasir,
    b.nama_barang,
    dt.qty,
    dt.harga_satuan,
    (dt.qty * dt.harga_satuan) AS subtotal
FROM tb_transaksi t
JOIN tb_detail_transaksi dt ON dt.id_transaksi = t.id
JOIN tb_barang b ON b.id = dt.id_barang
JOIN tb_pelanggan p ON p.id = t.id_pelanggan
JOIN tb_user u ON u.id = t.id_user;

-- =====================================================================
-- 6. DATA AWAL (SAMPLE DATA)
-- =====================================================================

INSERT INTO tb_user (username, password, nama, role) VALUES
('admin', 'admin123', 'Administrator', 'ADMIN'),
('kasir1', 'kasir123', 'Budi Kasir', 'KASIR');

INSERT INTO tb_barang (kode_barang, nama_barang, kategori, harga, stok) VALUES
('BRG001', 'Beras 5kg', 'Sembako', 65000, 50),
('BRG002', 'Minyak Goreng 2L', 'Sembako', 38000, 40),
('BRG003', 'Indomie Goreng', 'Makanan Instan', 3500, 200),
('BRG004', 'Gula Pasir 1kg', 'Sembako', 15000, 60),
('BRG005', 'Kopi Sachet', 'Minuman', 2000, 150);

INSERT INTO tb_pelanggan (kode_pelanggan, nama, alamat, telepon) VALUES
('PLG001', 'Andi Saputra', 'Jl. Merdeka No. 10, Jakarta', '081234567890'),
('PLG002', 'Siti Nurhaliza', 'Jl. Sudirman No. 5, Bandung', '081298765432'),
('PLG003', 'Rudi Hartono', 'Jl. Gatot Subroto No. 8, Surabaya', '081211223344');

-- =====================================================================
-- SELESAI
-- =====================================================================
