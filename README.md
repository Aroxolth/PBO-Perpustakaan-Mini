# Perpustakaan Mini

Tugas Latihan Java 3B (Thread dan Database), mata kuliah Pemrograman Berorientasi Objek.

**Dikerjakan oleh:** Ariyanta Nugraha Abdullah
**NIM:** F1D02510002

---

## Tentang Aplikasi

Perpustakaan Mini adalah program desktop sederhana untuk mencatat koleksi buku. Pengguna bisa menambah buku, mengubah datanya, menghapusnya, dan mencatat peminjaman. Data disimpan di MySQL, sedangkan tampilannya dibuat dengan Java Swing.

Saya memilih tema perpustakaan karena relasinya mudah dipahami: sebuah buku bisa dipinjam, dan setiap peminjaman harus mengurangi stok. Hubungan dua tabel inilah yang saya pakai untuk mendemonstrasikan *transaction*.

## Cara Kerja Thread di Aplikasi Ini

Proses database bisa memakan waktu. Kalau dijalankan langsung di thread tampilan (Event Dispatch Thread), jendela akan terasa macet. Karena itu setiap aksi tombol mengikuti urutan berikut, yang semuanya ada di method `jalankanDiThread()` pada `MainFrame.java`:

1. Pengguna menekan tombol.
2. Semua tombol dimatikan agar tidak ditekan dua kali.
3. Label status berubah, misalnya menjadi "Saving..." atau "Deleting...".
4. Sebuah thread baru dibuat untuk menjalankan perintah ke database.
5. Setelah selesai, hasilnya dikirim kembali ke tampilan memakai `SwingUtilities.invokeLater`.
6. Tabel diperbarui, lalu tombol dinyalakan kembali.

Jika terjadi kesalahan, pesan error ditampilkan di label dan tombol tetap dinyalakan kembali.

## Pembagian Kelas

| Kelas | Tugasnya |
|---|---|
| `KoneksiDB` | Membuka koneksi JDBC ke MySQL |
| `Buku` | Menyimpan data satu buku (id, judul, penulis, tahun, stok) |
| `BukuDAO` | Semua perintah SQL, memakai `Connection`, `PreparedStatement`, dan `ResultSet` |
| `MainFrame` | Jendela aplikasi, tabel, form, dan pengaturan thread |

### Tentang Transaction

Method `BukuDAO.pinjam()` melakukan dua hal sebagai satu kesatuan: mengurangi stok buku, lalu menambahkan catatan ke tabel `peminjaman`. Autocommit dimatikan di awal. Bila kedua langkah sukses, dipanggil `commit()`. Bila ada yang gagal, misalnya stok sudah 0, dipanggil `rollback()` sehingga tidak ada data yang berubah setengah-setengah.

## Rancangan Database

Nama database: `db_perpustakaan`

**Tabel `buku`:** id (kunci utama, otomatis), judul, penulis, tahun, stok.

**Tabel `peminjaman`:** id (kunci utama, otomatis), buku_id (menunjuk ke `buku`), nama_peminjam, tanggal_pinjam. Jika sebuah buku dihapus, catatan peminjamannya ikut terhapus.

Skrip lengkapnya ada di `schema.sql`.

## Panduan Instalasi

Yang dibutuhkan: JDK 17 atau lebih baru, MySQL (saya memakai XAMPP), VS Code dengan Extension Pack for Java, dan MySQL Connector/J.

1. Aktifkan MySQL, lalu impor `schema.sql` lewat phpMyAdmin.
2. Letakkan file `.jar` Connector/J di folder `lib`, kemudian daftarkan lewat *Java Projects > Referenced Libraries*.
3. Buka `KoneksiDB.java` dan sesuaikan password MySQL bila ada.
4. Buka `MainFrame.java` dan jalankan method `main`.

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
