# Perpustakaan Mini

Tugas Latihan Java 3B (Thread dan Database), mata kuliah Pemrograman Berorientasi Objek.

- **Nama:** Ariyanta Nugraha Abdullah
- **NIM:** F1D02510002

![Java](https://img.shields.io/badge/Java-Swing-orange)
![MySQL](https://img.shields.io/badge/Database-MySQL-blue)
![JDBC](https://img.shields.io/badge/Koneksi-JDBC-green)

---

## Tentang Aplikasi

Perpustakaan Mini adalah program desktop sederhana untuk mencatat koleksi buku. Pengguna bisa menambah buku, mengubah datanya, menghapusnya, dan mencatat peminjaman. Data disimpan di MySQL, sedangkan tampilannya dibuat dengan Java Swing.

Saya memilih tema perpustakaan karena relasinya mudah dipahami: sebuah buku bisa dipinjam, dan setiap peminjaman harus mengurangi stok. Hubungan dua tabel inilah yang saya pakai untuk mendemonstrasikan *transaction*.

## Teknologi yang Dipakai

- Java (JDK 17 ke atas) dengan pustaka Swing untuk tampilan
- MySQL sebagai penyimpan data (dijalankan lewat XAMPP)
- MySQL Connector/J sebagai driver JDBC
- VS Code sebagai editor

## Fitur

- **Tambah buku** baru lewat form
- **Tampilkan** seluruh buku dalam tabel
- **Ubah** data buku yang dipilih dari tabel
- **Hapus** buku, dengan kotak konfirmasi lebih dulu
- **Pinjam buku**: stok berkurang satu dan peminjaman tercatat (memakai transaction)
- **Validasi input**: judul dan penulis wajib diisi, tahun dan stok harus angka
- **Umpan balik proses**: tombol nonaktif dan label status berubah selama database bekerja

## Cara Kerja Thread di Aplikasi Ini

Proses database bisa memakan waktu. Kalau dijalankan langsung di thread tampilan (Event Dispatch Thread), jendela akan terasa macet. Karena itu setiap aksi tombol mengikuti urutan berikut, yang semuanya ada di method `jalankanDiThread()` pada `MainFrame.java`:

1. Pengguna menekan tombol.
2. Semua tombol dimatikan agar tidak ditekan dua kali.
3. Label status berubah, misalnya menjadi "Saving..." atau "Deleting...".
4. Sebuah thread baru dibuat untuk menjalankan perintah ke database.
5. Setelah selesai, hasilnya dikirim kembali ke tampilan memakai `SwingUtilities.invokeLater`.
6. Tabel diperbarui, lalu tombol dinyalakan kembali.

Jika terjadi kesalahan, pesan error ditampilkan di label dan tombol tetap dinyalakan kembali.

Cuplikan intinya:

```java
setTombolAktif(false);          // tombol dimatikan
lblStatus.setText(pesan);       // label: "Saving..." dst.

new Thread(() -> {
    try {
        T hasil = tugas.jalankan();                  // proses database di thread lain
        SwingUtilities.invokeLater(() -> {           // kembali ke thread tampilan
            sukses.proses(hasil);
            setTombolAktif(true);
        });
    } catch (Exception ex) {
        SwingUtilities.invokeLater(() -> {
            lblStatus.setText("Gagal: " + ex.getMessage());
            setTombolAktif(true);
        });
    }
}, "db-thread").start();
```

## Transaction pada Peminjaman

Method `BukuDAO.pinjam()` melakukan dua hal sebagai satu kesatuan: mengurangi stok buku, lalu menambahkan catatan ke tabel `peminjaman`. Autocommit dimatikan di awal. Bila kedua langkah sukses, dipanggil `commit()`. Bila ada yang gagal, misalnya stok sudah 0, dipanggil `rollback()` sehingga tidak ada data yang berubah setengah-setengah.

```java
con.setAutoCommit(false);
try {
    // 1) cek stok, 2) kurangi stok, 3) catat peminjaman
    con.commit();      // semua berhasil, simpan permanen
} catch (SQLException e) {
    con.rollback();    // ada yang gagal, batalkan semuanya
    throw e;
}
```

## Susunan Folder

```
PerpustakaanMini/
├── lib/              # driver mysql-connector-j-26.10.0.jar
├── screenshots/      # bukti tampilan program
├── KoneksiDB.java    # membuka koneksi JDBC
├── Buku.java         # model satu data buku
├── BukuDAO.java      # perintah SQL (CRUD + transaction)
├── MainFrame.java    # tampilan Swing + pengaturan thread
├── schema.sql        # skrip pembuat database dan tabel
└── README.md
```

| Kelas | Tugasnya |
|---|---|
| `KoneksiDB` | Membuka koneksi JDBC ke MySQL |
| `Buku` | Menyimpan data satu buku (id, judul, penulis, tahun, stok) |
| `BukuDAO` | Semua perintah SQL, memakai `Connection`, `PreparedStatement`, dan `ResultSet` |
| `MainFrame` | Jendela aplikasi, tabel, form, dan pengaturan thread |

## Rancangan Database

Nama database: `db_perpustakaan`

```sql
CREATE TABLE buku (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    judul   VARCHAR(150) NOT NULL,
    penulis VARCHAR(100) NOT NULL,
    tahun   INT NOT NULL,
    stok    INT NOT NULL DEFAULT 0
);

CREATE TABLE peminjaman (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    buku_id        INT NOT NULL,
    nama_peminjam  VARCHAR(100) NOT NULL,
    tanggal_pinjam TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (buku_id) REFERENCES buku(id) ON DELETE CASCADE
);
```

Jika sebuah buku dihapus, catatan peminjamannya ikut terhapus. Skrip lengkap beserta data contoh ada di `schema.sql`.

## Panduan Instalasi

Yang dibutuhkan: JDK 17 atau lebih baru, MySQL (saya memakai XAMPP), VS Code dengan Extension Pack for Java, dan MySQL Connector/J.

1. Aktifkan MySQL, lalu impor `schema.sql` lewat phpMyAdmin.
2. Letakkan file `.jar` Connector/J di folder `lib`, kemudian daftarkan lewat *Java Projects > Referenced Libraries*.
3. Buka `KoneksiDB.java` dan sesuaikan password MySQL bila ada.
4. Buka `MainFrame.java` dan jalankan method `main`.

Alternatif lewat terminal (Windows), dari dalam folder proyek:

```
javac -cp "lib/*" -d out *.java
java -cp "out;lib/*" MainFrame
```

## Cara Memakai

1. **Tambah:** isi judul, penulis, tahun, dan stok, lalu klik **Simpan**.
2. **Ubah:** klik satu baris di tabel, ubah isi form, lalu klik **Ubah**.
3. **Hapus:** klik satu baris, klik **Hapus**, lalu konfirmasi.
4. **Pinjam:** klik satu baris, isi nama peminjam, lalu klik **Pinjam Buku**.
5. **Muat Ulang:** menampilkan ulang data terbaru dari database.

## Skenario yang Sudah Diuji

- Menambah buku baru dan melihatnya muncul di tabel
- Memilih baris, mengubah isinya, lalu menyimpan perubahan
- Menghapus buku dengan dialog konfirmasi
- Meminjam buku yang stoknya masih ada (stok berkurang satu)
- Meminjam buku yang stoknya 0 (muncul pesan gagal dan data tidak berubah)
- Mengisi form dengan huruf pada kolom tahun atau stok (ditolak dengan pesan validasi)

## Bukti Tampilan

| Keterangan | Gambar |
|---|---|
| Jendela saat pertama dibuka | ![](screenshots/01-jendela-awal.png) |
| Label "Saving..." saat tombol nonaktif | ![](screenshots/02-label-saving.png) |
| Tabel setelah buku ditambahkan | ![](screenshots/03-tambah-buku.png) |
| Tabel setelah data diubah | ![](screenshots/04-ubah-buku.png) |
| Tabel setelah data dihapus | ![](screenshots/05-hapus-buku.png) |
| Peminjaman berhasil | ![](screenshots/06-pinjam-berhasil.png) |
| Peminjaman gagal karena stok habis | ![](screenshots/07-pinjam-gagal.png) |
| Isi tabel di phpMyAdmin | ![](screenshots/08-isi-database.png) |

---

Ariyanta Nugraha Abdullah (F1D02510002) · Pemrograman Berorientasi Objek · 2026
