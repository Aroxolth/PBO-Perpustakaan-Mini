import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO (Data Access Object): semua perintah SQL untuk tabel buku ada di sini. */
public class BukuDAO {

    // CREATE
    public void tambah(Buku b) throws SQLException {
        String sql = "INSERT INTO buku (judul, penulis, tahun, stok) VALUES (?, ?, ?, ?)";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getJudul());
            ps.setString(2, b.getPenulis());
            ps.setInt(3, b.getTahun());
            ps.setInt(4, b.getStok());
            ps.executeUpdate();
        }
    }

    // READ
    public List<Buku> ambilSemua() throws SQLException {
        List<Buku> daftar = new ArrayList<>();
        String sql = "SELECT id, judul, penulis, tahun, stok FROM buku ORDER BY id";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Buku(
                    rs.getInt("id"),
                    rs.getString("judul"),
                    rs.getString("penulis"),
                    rs.getInt("tahun"),
                    rs.getInt("stok")));
            }
        }
        return daftar;
    }

    // UPDATE
    public void ubah(Buku b) throws SQLException {
        String sql = "UPDATE buku SET judul = ?, penulis = ?, tahun = ?, stok = ? WHERE id = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, b.getJudul());
            ps.setString(2, b.getPenulis());
            ps.setInt(3, b.getTahun());
            ps.setInt(4, b.getStok());
            ps.setInt(5, b.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM buku WHERE id = ?";
        try (Connection con = KoneksiDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * TRANSACTION: meminjam buku = 2 langkah yang harus berhasil bersama.
     *   1) kurangi stok buku
     *   2) catat peminjaman di tabel peminjaman
     * Kalau salah satu gagal (misal stok habis), semuanya dibatalkan (rollback).
     */
    public void pinjam(int idBuku, String namaPeminjam) throws SQLException {
        try (Connection con = KoneksiDB.getConnection()) {
            con.setAutoCommit(false);              // mulai transaksi
            try {
                int stok;
                try (PreparedStatement cek = con.prepareStatement(
                        "SELECT stok FROM buku WHERE id = ? FOR UPDATE")) {
                    cek.setInt(1, idBuku);
                    try (ResultSet rs = cek.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Buku tidak ditemukan.");
                        stok = rs.getInt("stok");
                    }
                }
                if (stok <= 0) throw new SQLException("Stok buku habis.");

                try (PreparedStatement kurang = con.prepareStatement(
                        "UPDATE buku SET stok = stok - 1 WHERE id = ?")) {
                    kurang.setInt(1, idBuku);
                    kurang.executeUpdate();
                }
                try (PreparedStatement catat = con.prepareStatement(
                        "INSERT INTO peminjaman (buku_id, nama_peminjam) VALUES (?, ?)")) {
                    catat.setInt(1, idBuku);
                    catat.setString(2, namaPeminjam);
                    catat.executeUpdate();
                }
                con.commit();                      // semua berhasil -> simpan permanen
            } catch (SQLException e) {
                con.rollback();                    // ada yang gagal -> batalkan semua
                throw e;
            }
        }
    }
}
