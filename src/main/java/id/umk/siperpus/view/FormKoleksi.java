package id.umk.siperpus.view;

import id.umk.siperpus.dao.KoleksiDao;
import id.umk.siperpus.model.Buku;
import id.umk.siperpus.model.Koleksi;
import id.umk.siperpus.model.Skripsi;
import id.umk.siperpus.util.Format;
import id.umk.siperpus.util.Pesan;
import id.umk.siperpus.util.UiHelper;
import id.umk.siperpus.view.komponen.Gaya;
import id.umk.siperpus.view.komponen.Ikon;
import id.umk.siperpus.view.komponen.KartuBulat;
import id.umk.siperpus.view.komponen.KolomTeks;
import id.umk.siperpus.view.komponen.Tema;
import id.umk.siperpus.view.komponen.TombolBerwarna;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class FormKoleksi extends Halaman {
    private static final long serialVersionUID = 1L;
    private final KoleksiDao koleksiDao = new KoleksiDao();

    private final KolomTeks txtKode = new KolomTeks("Contoh: BK004 / SK004");
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Buku", "Skripsi"});
    private final KolomTeks txtJudul = new KolomTeks("Judul buku atau skripsi...");
    private final KolomTeks txtPenulis = new KolomTeks("Nama penulis...");
    private final KolomTeks txtStok = new KolomTeks("Jumlah eksemplar (angka)");
    private final KolomTeks txtTambahan = new KolomTeks("Penerbit (buku) / prodi (skripsi)");
    private final JLabel lblTambahan = Gaya.label("Penerbit");

    private final KolomTeks txtCari = new KolomTeks("Cari kode atau judul...");
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"Semua", "Buku", "Skripsi"});
    private final DefaultTableModel model =
            UiHelper.modelTabel("Kode", "Jenis", "Judul", "Penulis", "Stok", "Penerbit/Prodi");
    private final JTable tabel = Gaya.tabel(model);
    private final JLabel lblTotal = new JLabel();

    public FormKoleksi() {
        Gaya.combo(cmbJenis);
        Gaya.combo(cmbFilter);

        JPanel form = UiHelper.panelForm(
                new JLabel[]{Gaya.label("Kode"), Gaya.label("Jenis"), Gaya.label("Judul"),
                        Gaya.label("Penulis"), Gaya.label("Stok"), lblTambahan},
                new JComponent[]{txtKode, cmbJenis, txtJudul, txtPenulis, txtStok, txtTambahan});

        TombolBerwarna btnSimpan = new TombolBerwarna("Simpan", Tema.UTAMA, Ikon.Jenis.SIMPAN);
        TombolBerwarna btnUbah = new TombolBerwarna("Ubah", Tema.KUNING, Ikon.Jenis.UBAH);
        TombolBerwarna btnHapus = new TombolBerwarna("Hapus", Tema.MERAH, Ikon.Jenis.HAPUS);
        TombolBerwarna btnBersihkan = new TombolBerwarna("Bersihkan", Tema.HIJAU, Ikon.Jenis.BERSIHKAN);
        JPanel tombol = new JPanel(new GridLayout(2, 2, 10, 10));
        tombol.setOpaque(false);
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);

        JPanel isiForm = new JPanel(new BorderLayout());
        isiForm.setOpaque(false);
        isiForm.add(form, BorderLayout.NORTH);
        isiForm.add(tombol, BorderLayout.SOUTH);
        KartuBulat kartuForm = Gaya.kartu("Form Koleksi", Ikon.Jenis.BUKU, isiForm);
        kartuForm.setPreferredSize(new Dimension(380, 0));

        txtCari.tanpaBorder();
        TombolBerwarna btnCari = new TombolBerwarna("Cari", Tema.UTAMA, Ikon.Jenis.CARI).ukuran(100, 34);
        TombolBerwarna btnSemua = new TombolBerwarna("Semua", Tema.UNGU, Ikon.Jenis.BERSIHKAN).ukuran(110, 34);
        KartuBulat panelCari = new KartuBulat(new BorderLayout(8, 0));
        panelCari.setBorder(BorderFactory.createEmptyBorder(6, 12, 9, 9));
        panelCari.add(new JLabel(new Ikon(Ikon.Jenis.CARI, 18, Tema.HINT)), BorderLayout.WEST);
        panelCari.add(txtCari, BorderLayout.CENTER);
        panelCari.add(Gaya.baris(8, cmbFilter, btnCari, btnSemua), BorderLayout.EAST);

        Gaya.tengah(tabel, 0, 1, 4);
        tabel.getColumnModel().getColumn(0).setMaxWidth(70);
        tabel.getColumnModel().getColumn(4).setMaxWidth(60);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(260);
        KartuBulat kartuTabel = Gaya.kartu("Daftar Koleksi", Ikon.Jenis.BUKU, Gaya.gulir(tabel));
        lblTotal.setIcon(new Ikon(Ikon.Jenis.INFO, 16, Tema.UTAMA));
        lblTotal.setIconTextGap(8);
        lblTotal.setFont(Tema.font(java.awt.Font.PLAIN, 12));
        lblTotal.setForeground(Tema.TEKS);

        JPanel kanan = new JPanel(new BorderLayout(0, 12));
        kanan.setOpaque(false);
        kanan.add(panelCari, BorderLayout.NORTH);
        kanan.add(kartuTabel, BorderLayout.CENTER);
        kanan.add(lblTotal, BorderLayout.SOUTH);

        add(kartuForm, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);

        cmbJenis.addActionListener(e -> lblTambahan.setText(
                "Buku".equals(cmbJenis.getSelectedItem()) ? "Penerbit" : "Prodi"));
        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersihkan.addActionListener(e -> bersihkan());
        btnCari.addActionListener(e -> cari());
        txtCari.addActionListener(e -> cari());
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            cmbFilter.setSelectedIndex(0);
            muatData();
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });

        muatData();
    }

    @Override
    public void segarkan() {
        muatData();
    }

    /** Membuat objek dari isi form. Setter di model akan menolak input yang tidak sah. */
    private Koleksi ambilDariForm() {
        int stok = Format.angka(txtStok.getText(), "Stok");
        String kode = txtKode.getText();
        String judul = txtJudul.getText();
        String penulis = txtPenulis.getText();
        String tambahan = txtTambahan.getText();
        if ("Buku".equals(cmbJenis.getSelectedItem())) {
            return new Buku(kode, judul, penulis, stok, tambahan);
        }
        return new Skripsi(kode, judul, penulis, stok, tambahan);
    }

    private void simpan() {
        if (!txtKode.isEditable()) {
            Pesan.peringatan(this, "Data ini sudah tersimpan. Pakai tombol Ubah,\n"
                    + "atau klik Bersihkan untuk menambah koleksi baru.");
            return;
        }
        try {
            Koleksi k = ambilDariForm();
            if (koleksiDao.adaKode(k.getKode())) {
                Pesan.peringatan(this, "Kode " + k.getKode() + " sudah dipakai. Gunakan kode lain.");
                return;
            }
            koleksiDao.simpan(k);
            Pesan.info(this, "Data koleksi berhasil disimpan.");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void ubah() {
        if (txtKode.isEditable()) {
            Pesan.peringatan(this, "Pilih data koleksi di tabel terlebih dahulu.");
            return;
        }
        try {
            koleksiDao.ubah(ambilDariForm());
            Pesan.info(this, "Data koleksi berhasil diubah.");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void hapus() {
        if (txtKode.isEditable()) {
            Pesan.peringatan(this, "Pilih data koleksi di tabel terlebih dahulu.");
            return;
        }
        if (!Pesan.konfirmasi(this, "Hapus koleksi " + txtJudul.getText() + "?")) {
            return;
        }
        try {
            koleksiDao.hapus(txtKode.getText());
            Pesan.info(this, "Data koleksi berhasil dihapus.");
            bersihkan();
            muatData();
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void cari() {
        String kataKunci = txtCari.getText().trim();
        String jenis = (String) cmbFilter.getSelectedItem();
        try {
            if ("Semua".equals(jenis)) {
                tampilkan(koleksiDao.cari(kataKunci));
            } else {
                tampilkan(koleksiDao.cari(kataKunci, jenis));
            }
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void muatData() {
        try {
            tampilkan(koleksiDao.cariSemua());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void tampilkan(List<Koleksi> daftar) {
        model.setRowCount(0);
        for (Koleksi k : daftar) {
            // Buku mengisi penerbit, Skripsi mengisi prodi; yang tidak dipakai bernilai null
            String tambahan = (k.getPenerbit() != null) ? k.getPenerbit() : k.getProdi();
            model.addRow(new Object[]{k.getKode(), k.getJenis(), k.getJudul(), k.getPenulis(),
                    k.getStok(), tambahan});
        }
        lblTotal.setText("Total data: " + daftar.size() + " koleksi");
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        txtKode.setText(model.getValueAt(baris, 0).toString());
        txtKode.setEditable(false);
        cmbJenis.setSelectedItem(model.getValueAt(baris, 1).toString());
        txtJudul.setText(model.getValueAt(baris, 2).toString());
        txtPenulis.setText(model.getValueAt(baris, 3).toString());
        txtStok.setText(model.getValueAt(baris, 4).toString());
        Object tambahan = model.getValueAt(baris, 5);
        txtTambahan.setText(tambahan == null ? "" : tambahan.toString());
    }

    private void bersihkan() {
        txtKode.setText("");
        txtKode.setEditable(true);
        cmbJenis.setSelectedIndex(0);
        txtJudul.setText("");
        txtPenulis.setText("");
        txtStok.setText("");
        txtTambahan.setText("");
        tabel.clearSelection();
        txtKode.requestFocus();
    }
}
