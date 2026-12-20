-- =============================================================
-- SIPerpus - Sistem Informasi Perpustakaan Prodi
-- Script DDL 5 tabel + data contoh
-- Jalankan di MySQL/MariaDB (XAMPP): database dibuat ulang dari awal
-- =============================================================

DROP DATABASE IF EXISTS db_siperpus;
CREATE DATABASE db_siperpus;
USE db_siperpus;

-- -------------------------------------------------------------
-- 1. Tabel petugas (diisi langsung lewat script)
-- -------------------------------------------------------------
CREATE TABLE petugas (
    id_petugas INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(30)  NOT NULL UNIQUE,
    password   VARCHAR(50)  NOT NULL,
    nama       VARCHAR(100) NOT NULL
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 2. Tabel anggota (Mahasiswa dan Dosen dibedakan kolom jenis)
--    nomor_induk = NIM (mahasiswa) / NIDN (dosen)
--    prodi_unit  = prodi (mahasiswa) / unit (dosen)
-- -------------------------------------------------------------
CREATE TABLE anggota (
    id_anggota  INT AUTO_INCREMENT PRIMARY KEY,
    jenis       VARCHAR(10)  NOT NULL,
    nama        VARCHAR(100) NOT NULL,
    no_hp       VARCHAR(15)  NOT NULL,
    nomor_induk VARCHAR(15)  NOT NULL UNIQUE,
    prodi_unit  VARCHAR(100) NOT NULL,
    CONSTRAINT ck_anggota_jenis CHECK (jenis IN ('Mahasiswa', 'Dosen'))
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 3. Tabel koleksi (Buku dan Skripsi dibedakan kolom jenis)
--    penerbit diisi untuk Buku, prodi diisi untuk Skripsi
-- -------------------------------------------------------------
CREATE TABLE koleksi (
    kode     VARCHAR(10)  PRIMARY KEY,
    jenis    VARCHAR(10)  NOT NULL,
    judul    VARCHAR(150) NOT NULL,
    penulis  VARCHAR(100) NOT NULL,
    stok     INT          NOT NULL DEFAULT 0,
    penerbit VARCHAR(100) NULL,
    prodi    VARCHAR(100) NULL,
    CONSTRAINT ck_koleksi_jenis CHECK (jenis IN ('Buku', 'Skripsi')),
    CONSTRAINT ck_koleksi_stok CHECK (stok >= 0)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 4. Tabel peminjaman (header transaksi)
-- -------------------------------------------------------------
CREATE TABLE peminjaman (
    no_peminjaman VARCHAR(15) PRIMARY KEY,
    tanggal       DATE        NOT NULL,
    status        VARCHAR(10) NOT NULL DEFAULT 'DIPINJAM',
    id_anggota    INT         NOT NULL,
    id_petugas    INT         NOT NULL,
    CONSTRAINT fk_peminjaman_anggota FOREIGN KEY (id_anggota)
        REFERENCES anggota (id_anggota) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_peminjaman_petugas FOREIGN KEY (id_petugas)
        REFERENCES petugas (id_petugas) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_peminjaman_status CHECK (status IN ('DIPINJAM', 'SELESAI'))
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 5. Tabel detail_peminjaman (detail transaksi)
-- -------------------------------------------------------------
CREATE TABLE detail_peminjaman (
    id_detail     INT AUTO_INCREMENT PRIMARY KEY,
    no_peminjaman VARCHAR(15) NOT NULL,
    kode_koleksi  VARCHAR(10) NOT NULL,
    jumlah        INT         NOT NULL,
    tgl_kembali   DATE        NULL,
    denda         INT         NOT NULL DEFAULT 0,
    CONSTRAINT fk_detail_peminjaman FOREIGN KEY (no_peminjaman)
        REFERENCES peminjaman (no_peminjaman) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detail_koleksi FOREIGN KEY (kode_koleksi)
        REFERENCES koleksi (kode) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT uq_detail UNIQUE (no_peminjaman, kode_koleksi),
    CONSTRAINT ck_detail_jumlah CHECK (jumlah > 0)
) ENGINE = InnoDB;

-- =============================================================
-- DATA CONTOH
-- =============================================================
INSERT INTO petugas (username, password, nama) VALUES
('admin',  'admin123',  'Petugas Perpustakaan'),
('petugas2', 'petugas123', 'Muhammad Rafi Mujib');

INSERT INTO anggota (jenis, nama, no_hp, nomor_induk, prodi_unit) VALUES
('Mahasiswa', 'Andi Pratama',    '081234567801', '202553001', 'Sistem Informasi'),
('Mahasiswa', 'Siti Aminah',     '081234567802', '202553015', 'Sistem Informasi'),
('Mahasiswa', 'Rizky Ramadhan',  '081234567803', '202551027', 'Teknik Informatika'),
('Dosen',     'Budi Santoso',    '081298765401', '0612345678', 'Fakultas Teknik'),
('Dosen',     'Dewi Lestari',    '081298765402', '0623456789', 'Prodi Sistem Informasi'),
('Dosen',     'Agus Salim',      '081298765403', '0634567890', 'Prodi Teknik Informatika');

-- stok = jumlah eksemplar yang TERSEDIA saat ini (sudah dikurangi yang sedang dipinjam)
INSERT INTO koleksi (kode, jenis, judul, penulis, stok, penerbit, prodi) VALUES
('BK001', 'Buku',    'Pemrograman Berorientasi Objek dengan Java', 'Rudi Hartono',   5, 'Andi Offset',         NULL),
('BK002', 'Buku',    'Basis Data MySQL untuk Pemula',              'Sri Wahyuni',    4, 'Informatika Bandung', NULL),
('BK003', 'Buku',    'Analisis dan Perancangan Sistem Informasi',  'Hendra Gunawan', 3, 'Deepublish',          NULL),
('SK001', 'Skripsi', 'Sistem Informasi Perpustakaan Berbasis Web', 'Lina Marlina',   2, NULL, 'Sistem Informasi'),
('SK002', 'Skripsi', 'Aplikasi Kasir Berbasis Java Desktop',       'Fajar Nugroho',  1, NULL, 'Sistem Informasi'),
('SK003', 'Skripsi', 'Sistem Pendukung Keputusan Metode SAW',      'Yusuf Hidayat',  2, NULL, 'Teknik Informatika');

-- 3 transaksi contoh
INSERT INTO peminjaman (no_peminjaman, tanggal, status, id_anggota, id_petugas) VALUES
('PJ-0001', '2026-12-01', 'SELESAI',  1, 1),
('PJ-0002', '2026-12-14', 'DIPINJAM', 4, 1),
('PJ-0003', '2026-12-15', 'DIPINJAM', 2, 2);

-- PJ-0001: mahasiswa (lama 7 hari) jatuh tempo 2026-12-08, kembali 2026-12-10 -> terlambat 2 hari
--          BK001: 2 x 1 x 1.000 = 2.000 ; SK001: 2 x 1 x 3.000 = 6.000
INSERT INTO detail_peminjaman (no_peminjaman, kode_koleksi, jumlah, tgl_kembali, denda) VALUES
('PJ-0001', 'BK001', 1, '2026-12-10', 2000),
('PJ-0001', 'SK001', 1, '2026-12-10', 6000),
('PJ-0002', 'BK002', 2, NULL, 0),
('PJ-0002', 'SK002', 1, NULL, 0),
('PJ-0003', 'BK003', 1, NULL, 0);
