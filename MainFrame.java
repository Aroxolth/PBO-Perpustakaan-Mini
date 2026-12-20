import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Tampilan Swing. Semua proses database dijalankan di thread terpisah. */
public class MainFrame extends JFrame {

    private final BukuDAO dao = new BukuDAO();

    private final JTextField tfJudul = new JTextField();
    private final JTextField tfPenulis = new JTextField();
    private final JTextField tfTahun = new JTextField();
    private final JTextField tfStok = new JTextField();
    private final JTextField tfPeminjam = new JTextField();

    private final JButton btnSimpan = new JButton("Simpan");
    private final JButton btnUbah = new JButton("Ubah");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnPinjam = new JButton("Pinjam Buku");
    private final JButton btnMuat = new JButton("Muat Ulang");

    private final JLabel lblStatus = new JLabel("Siap.");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Judul", "Penulis", "Tahun", "Stok"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);

    // ---------- interface kecil untuk "tugas database" dan "aksi setelah selesai" ----------
    private interface TugasDB<T> { T jalankan() throws Exception; }
    private interface SetelahSelesai<T> { void proses(T hasil); }

    public MainFrame() {
        super("Perpustakaan Mini");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(760, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ----- form -----
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.add(new JLabel("Judul"));        form.add(tfJudul);
        form.add(new JLabel("Penulis"));      form.add(tfPenulis);
        form.add(new JLabel("Tahun"));        form.add(tfTahun);
        form.add(new JLabel("Stok"));         form.add(tfStok);
        form.add(new JLabel("Nama Peminjam")); form.add(tfPeminjam);
        form.add(new JLabel(""));             form.add(new JLabel(""));

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnPinjam);
        panelTombol.add(btnMuat);

        JPanel atas = new JPanel(new BorderLayout(0, 6));
        atas.add(form, BorderLayout.CENTER);
        atas.add(panelTombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        // ----- klik baris tabel -> isi form -----
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int baris = tabel.getSelectedRow();
            if (baris < 0) return;
            tfJudul.setText(model.getValueAt(baris, 1).toString());
            tfPenulis.setText(model.getValueAt(baris, 2).toString());
            tfTahun.setText(model.getValueAt(baris, 3).toString());
            tfStok.setText(model.getValueAt(baris, 4).toString());
        });

        // ----- event tombol -----
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnPinjam.addActionListener(e -> pinjam());
        btnMuat.addActionListener(e -> muatData());

        muatData();   // tampilkan data saat aplikasi dibuka
    }

    // =====================================================================
    //  POLA UTAMA TUGAS:
    //  klik -> disable tombol -> tampil label -> proses DB di THREAD
    //       -> SwingUtilities.invokeLater -> update UI -> enable tombol
    // =====================================================================
    private <T> void jalankanDiThread(String pesan, TugasDB<T> tugas, SetelahSelesai<T> sukses) {
        setTombolAktif(false);          // 1. disable tombol
        lblStatus.setText(pesan);       // 2. tampilkan label, misal "Saving..."

        new Thread(() -> {              // 3. proses database di thread lain (bukan EDT)
            try {
                Thread.sleep(700);      //    jeda kecil agar label "Saving..." sempat terlihat
                T hasil = tugas.jalankan();
                SwingUtilities.invokeLater(() -> {   // 4. kembali ke thread GUI
                    sukses.proses(hasil);
                    setTombolAktif(true);            // 5. tombol aktif lagi
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("Gagal: " + ex.getMessage());
                    setTombolAktif(true);
                });
            }
        }, "db-thread").start();
    }

    private void setTombolAktif(boolean aktif) {
        btnSimpan.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnPinjam.setEnabled(aktif);
        btnMuat.setEnabled(aktif);
    }

    // ---------------------------- aksi-aksi ----------------------------
    private void muatData() {
        jalankanDiThread("Loading...", dao::ambilSemua, this::isiTabel);
    }

    private void simpan() {
        Buku b = bacaForm(0);
        if (b == null) return;
        jalankanDiThread("Saving...", () -> { dao.tambah(b); return dao.ambilSemua(); },
            daftar -> { isiTabel(daftar); kosongkanForm(); lblStatus.setText("Data berhasil disimpan."); });
    }

    private void ubah() {
        int id = idTerpilih();
        if (id < 0) return;
        Buku b = bacaForm(id);
        if (b == null) return;
        jalankanDiThread("Updating...", () -> { dao.ubah(b); return dao.ambilSemua(); },
            daftar -> { isiTabel(daftar); lblStatus.setText("Data berhasil diubah."); });
    }

    private void hapus() {
        int id = idTerpilih();
        if (id < 0) return;
        int pilih = JOptionPane.showConfirmDialog(this, "Hapus buku ini?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (pilih != JOptionPane.YES_OPTION) return;
        jalankanDiThread("Deleting...", () -> { dao.hapus(id); return dao.ambilSemua(); },
            daftar -> { isiTabel(daftar); kosongkanForm(); lblStatus.setText("Data berhasil dihapus."); });
    }

    private void pinjam() {
        int id = idTerpilih();
        if (id < 0) return;
        String nama = tfPeminjam.getText().trim();
        if (nama.isEmpty()) {
            lblStatus.setText("Isi Nama Peminjam dulu.");
            return;
        }
        jalankanDiThread("Processing transaction...", () -> { dao.pinjam(id, nama); return dao.ambilSemua(); },
            daftar -> { isiTabel(daftar); tfPeminjam.setText(""); lblStatus.setText("Peminjaman berhasil (commit)."); });
    }

    // ---------------------------- helper UI ----------------------------
    private void isiTabel(List<Buku> daftar) {
        model.setRowCount(0);
        for (Buku b : daftar) {
            model.addRow(new Object[]{b.getId(), b.getJudul(), b.getPenulis(), b.getTahun(), b.getStok()});
        }
        lblStatus.setText("Menampilkan " + daftar.size() + " buku.");
    }

    private int idTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            lblStatus.setText("Pilih salah satu baris di tabel dulu.");
            return -1;
        }
        return (int) model.getValueAt(baris, 0);
    }

    private Buku bacaForm(int id) {
        String judul = tfJudul.getText().trim();
        String penulis = tfPenulis.getText().trim();
        if (judul.isEmpty() || penulis.isEmpty()) {
            lblStatus.setText("Judul dan Penulis wajib diisi.");
            return null;
        }
        try {
            int tahun = Integer.parseInt(tfTahun.getText().trim());
            int stok = Integer.parseInt(tfStok.getText().trim());
            if (stok < 0) throw new NumberFormatException();
            return new Buku(id, judul, penulis, tahun, stok);
        } catch (NumberFormatException ex) {
            lblStatus.setText("Tahun dan Stok harus berupa angka (stok tidak boleh negatif).");
            return null;
        }
    }

    private void kosongkanForm() {
        tfJudul.setText("");
        tfPenulis.setText("");
        tfTahun.setText("");
        tfStok.setText("");
        tabel.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
