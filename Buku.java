/** Model data untuk satu baris tabel buku. */
public class Buku {
    private int id;
    private String judul;
    private String penulis;
    private int tahun;
    private int stok;

    public Buku(int id, String judul, String penulis, int tahun, int stok) {
        this.id = id;
        this.judul = judul;
        this.penulis = penulis;
        this.tahun = tahun;
        this.stok = stok;
    }

    public Buku(String judul, String penulis, int tahun, int stok) {
        this(0, judul, penulis, tahun, stok);
    }

    public int getId()         { return id; }
    public String getJudul()   { return judul; }
    public String getPenulis() { return penulis; }
    public int getTahun()      { return tahun; }
    public int getStok()       { return stok; }
}
