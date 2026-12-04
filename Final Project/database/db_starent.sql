-- ============================================================
--  StaRent Camp - database lengkap (skema + data contoh)
--  PERINGATAN: skrip ini MENGHAPUS tabel lama di db_starent
--  lalu membuatnya ulang. Jalankan sekali dari awal.
--  Akun contoh:  admin / admin123   |   budi / budi123   |   sari / sari123
-- ============================================================
CREATE DATABASE IF NOT EXISTS db_starent CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_starent;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS pengembalian;
DROP TABLE IF EXISTS detail_sewa;
DROP TABLE IF EXISTS penyewaan;
DROP TABLE IF EXISTS barang;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS admin;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE admin (
    id_admin  INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL            -- hash BCrypt
) ENGINE=InnoDB;

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(100) NOT NULL,         -- hash BCrypt
    nama         VARCHAR(100) NOT NULL,
    no_identitas VARCHAR(30)  NOT NULL,
    no_telepon   VARCHAR(20)  NOT NULL,
    alamat       VARCHAR(255) NOT NULL,
    dibuat_pada  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE barang (
    id_barang      INT AUTO_INCREMENT PRIMARY KEY,
    kode_barang    VARCHAR(20)  NOT NULL UNIQUE,
    nama_barang    VARCHAR(100) NOT NULL,
    kategori       VARCHAR(50)  NOT NULL,
    harga_per_hari BIGINT       NOT NULL CHECK (harga_per_hari >= 0),
    deposit        BIGINT       NOT NULL DEFAULT 0,   -- deposit per unit
    stok           INT          NOT NULL DEFAULT 0 CHECK (stok >= 0),
    deskripsi      VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE penyewaan (
    id_penyewaan            INT AUTO_INCREMENT PRIMARY KEY,
    kode_penyewaan          VARCHAR(30) NOT NULL UNIQUE,
    id_pelanggan            INT  NOT NULL,
    tanggal_sewa            DATE NOT NULL,
    tanggal_kembali_rencana DATE NOT NULL,
    lama_hari               INT  NOT NULL,
    total_sewa              BIGINT NOT NULL,
    total_deposit           BIGINT NOT NULL,
    status                  VARCHAR(20) NOT NULL DEFAULT 'Berjalan',  -- Berjalan | Selesai
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
) ENGINE=InnoDB;

CREATE TABLE detail_sewa (
    id_detail      INT AUTO_INCREMENT PRIMARY KEY,
    id_penyewaan   INT NOT NULL,
    id_barang      INT NOT NULL,
    jumlah         INT NOT NULL,
    harga_per_hari BIGINT NOT NULL,
    subtotal       BIGINT NOT NULL,
    FOREIGN KEY (id_penyewaan) REFERENCES penyewaan(id_penyewaan) ON DELETE CASCADE,
    FOREIGN KEY (id_barang)    REFERENCES barang(id_barang)
) ENGINE=InnoDB;

CREATE TABLE pengembalian (
    id_pengembalian         INT AUTO_INCREMENT PRIMARY KEY,
    id_penyewaan            INT NOT NULL UNIQUE,
    tanggal_kembali_aktual  DATE NOT NULL,
    hari_terlambat          INT NOT NULL DEFAULT 0,
    denda                   BIGINT NOT NULL DEFAULT 0,
    catatan                 VARCHAR(255),
    FOREIGN KEY (id_penyewaan) REFERENCES penyewaan(id_penyewaan)
) ENGINE=InnoDB;

-- ===================== DATA CONTOH =====================
INSERT INTO admin (username, password) VALUES
 ('admin', '$2b$12$2Gbz9AuRMlOEIzAAOv7fwO0LDSL.0jHsNvGTDcZIZ/CHy8Sj8fQTS');

INSERT INTO pelanggan (username, password, nama, no_identitas, no_telepon, alamat) VALUES
 ('budi', '$2b$12$4L/6a65eysgsDSnqCNJoTO4TNj3ZCqGW9e/up1XiZoLQDj5Vk6Eke', 'Budi Santoso', '3275012345670001', '081234567890', 'Jl. Merdeka No. 10, Bekasi'),
 ('sari', '$2b$12$L84F3.aUJFwnLH0WP67KfOFtPdu/dFM3x2xCiSg9DWhtT2BpJvm5y', 'Sari Wulandari', '3275019876540002', '085611223344', 'Jl. Melati No. 5, Bekasi');

-- stok = stok awal dikurangi barang yang sedang disewa (lihat penyewaan Berjalan di bawah)
INSERT INTO barang (kode_barang, nama_barang, kategori, harga_per_hari, deposit, stok, deskripsi) VALUES
 ('TND-001', 'Tenda Dome 4 Orang',    'Tenda',              60000, 100000, 5,  'Double layer, tahan hujan'),
 ('TND-002', 'Tenda Dome 2 Orang',    'Tenda',              40000,  75000, 6,  'Ringan, cocok untuk pendakian'),
 ('CRR-001', 'Carrier Eiger 60L',     'Tas',                35000,  50000, 3,  'Dilengkapi rain cover'),
 ('CRR-002', 'Carrier Consina 45L',   'Tas',                30000,  50000, 4,  'Untuk perjalanan 2-3 hari'),
 ('SLB-001', 'Sleeping Bag',          'Perlengkapan Tidur', 15000,  25000, 10, 'Hangat hingga 10 derajat C'),
 ('MTR-001', 'Matras Gulung',         'Perlengkapan Tidur',  8000,  10000, 12, 'Matras aluminium foil'),
 ('HMK-001', 'Hammock',               'Perlengkapan Tidur', 20000,  25000, 5,  'Termasuk tali dan carabiner'),
 ('KMP-001', 'Kompor Portable',       'Peralatan Masak',    15000,  25000, 7,  'Gas kaleng, sudah dites'),
 ('NST-001', 'Nesting Set',           'Peralatan Masak',    12000,  20000, 8,  'Panci, wajan, 2 gelas'),
 ('LMP-001', 'Lampu Tenda LED',       'Penerangan',         10000,  15000, 10, 'Baterai tahan 12 jam'),
 ('HDL-001', 'Headlamp',              'Penerangan',          8000,  15000, 10, 'Tiga mode cahaya'),
 ('TRK-001', 'Trekking Pole (sepasang)', 'Aksesori',        12000,  20000, 6,  'Aluminium, bisa diatur tinggi');

-- Transaksi 1: sudah selesai
INSERT INTO penyewaan (kode_penyewaan, id_pelanggan, tanggal_sewa, tanggal_kembali_rencana, lama_hari, total_sewa, total_deposit, status)
VALUES ('SWA-20261120-0001', 1, '2026-11-20', '2026-11-23', 3, 270000, 150000, 'Selesai');
INSERT INTO detail_sewa (id_penyewaan, id_barang, jumlah, harga_per_hari, subtotal) VALUES
 (1, 1, 1, 60000, 180000),
 (1, 5, 2, 15000,  90000);
INSERT INTO pengembalian (id_penyewaan, tanggal_kembali_aktual, hari_terlambat, denda, catatan)
VALUES (1, '2026-11-23', 0, 0, 'Dikembalikan tepat waktu');

-- Transaksi 2: masih berjalan
INSERT INTO penyewaan (kode_penyewaan, id_pelanggan, tanggal_sewa, tanggal_kembali_rencana, lama_hari, total_sewa, total_deposit, status)
VALUES ('SWA-20261201-0001', 2, '2026-12-01', '2026-12-05', 4, 200000, 75000, 'Berjalan');
INSERT INTO detail_sewa (id_penyewaan, id_barang, jumlah, harga_per_hari, subtotal) VALUES
 (2, 3, 1, 35000, 140000),
 (2, 8, 1, 15000,  60000);
