CREATE DATABASE IF NOT EXISTS db_perpustakaan;
USE db_perpustakaan;

CREATE TABLE IF NOT EXISTS buku (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    judul   VARCHAR(150) NOT NULL,
    penulis VARCHAR(100) NOT NULL,
    tahun   INT          NOT NULL,
    stok    INT          NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS peminjaman (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    buku_id        INT          NOT NULL,
    nama_peminjam  VARCHAR(100) NOT NULL,
    tanggal_pinjam TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (buku_id) REFERENCES buku(id) ON DELETE CASCADE
);

INSERT INTO buku (judul, penulis, tahun, stok) VALUES
('Laskar Pelangi', 'Andrea Hirata', 2005, 3),
('Bumi Manusia', 'Pramoedya Ananta Toer', 1980, 2);
