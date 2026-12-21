package id.umk.siperpus.view;

import id.umk.siperpus.dao.AnggotaDao;
import id.umk.siperpus.dao.KoleksiDao;
import id.umk.siperpus.dao.PeminjamanDao;
import id.umk.siperpus.model.Anggota;
import id.umk.siperpus.model.DetailPeminjaman;
import id.umk.siperpus.model.Koleksi;
import id.umk.siperpus.model.Peminjaman;
import id.umk.siperpus.model.Petugas;
import id.umk.siperpus.service.PeminjamanService;
import id.umk.siperpus.util.Format;
import id.umk.siperpus.util.Pesan;
import id.umk.siperpus.util.UiHelper;
import id.umk.siperpus.view.komponen.Gaya;
import id.umk.siperpus.view.komponen.Ikon;
import id.umk.siperpus.view.komponen.KartuBulat;
import id.umk.siperpus.view.komponen.KolomTeks;
import id.umk.siperpus.view.komponen.Tema;
import id.umk.siperpus.view.komponen.TombolBerwarna;
import id.umk.siperpus.view.komponen.TombolTab;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class FormTransaksi extends Halaman {
    private static final long serialVersionUID = 1L;
    private final CardLayout kartuIsi = new CardLayout();
    private final Petugas petugas;
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final PeminjamanService peminjamanService = new PeminjamanService();

    // ---- komponen tab Peminjaman ----
    private final KolomTeks txtTanggal = new KolomTeks("yyyy-MM-dd", LocalDate.now().toString());
    private final JComboBox<Anggota> cmbAnggota = new JComboBox<>();
    private final JLabel lblAturan = Gaya.info(" ");
    private final JComboBox<Koleksi> cmbKoleksi = new JComboBox<>();
    private final JLabel lblStok = Gaya.info(" ");
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final List<DetailPeminjaman> keranjang = new ArrayList<>();
    private final DefaultTableModel modelKeranjang = UiHelper.modelTabel("Kode", "Judul", "Jenis", "Jumlah");
    private final JTable tabelKeranjang = Gaya.tabel(modelKeranjang);

    // ---- komponen tab Pengembalian ----
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"DIPINJAM", "SELESAI", "Semua"});
    private final DefaultTableModel modelTransaksi =
            UiHelper.modelTabel("No", "Tanggal", "Anggota", "Jenis", "Jatuh Tempo", "Status");
    private final JTable tabelTransaksi = Gaya.tabel(modelTransaksi);
    private final DefaultTableModel modelDetail =
            UiHelper.modelTabel("Kode", "Judul", "Jenis", "Jumlah", "Tgl Kembali", "Denda");
    private final JTable tabelDetail = Gaya.tabel(modelDetail);
    private final KolomTeks txtTglKembali = new KolomTeks("yyyy-MM-dd", LocalDate.now().toString());

    public FormTransaksi(Petugas petugas) {
        this.petugas = petugas;
        Gaya.combo(cmbAnggota);
        Gaya.combo(cmbKoleksi);
        Gaya.combo(cmbStatus);
        spnJumlah.setFont(Tema.font(java.awt.Font.PLAIN, 13));

        TombolTab tabPinjam = new TombolTab("Peminjaman Baru", Ikon.Jenis.TAMBAH, false);
        TombolTab tabKembali = new TombolTab("Pengembalian", Ikon.Jenis.KEMBALI, false);
        ButtonGroup grup = new ButtonGroup();
        grup.add(tabPinjam);
        grup.add(tabKembali);
        tabPinjam.setSelected(true);

        JPanel halamanIsi = new JPanel(kartuIsi);
        halamanIsi.setOpaque(false);
        halamanIsi.add(buatTabPinjam(), "pinjam");
        halamanIsi.add(buatTabKembali(), "kembali");
        tabPinjam.addActionListener(e -> kartuIsi.show(halamanIsi, "pinjam"));
        tabKembali.addActionListener(e -> {
            kartuIsi.show(halamanIsi, "kembali");
            muatTransaksi();
        });

        add(Gaya.baris(10, tabPinjam, tabKembali), BorderLayout.NORTH);
        add(halamanIsi, BorderLayout.CENTER);
        muatPilihan();
        muatTransaksi();
    }

    @Override
    public void segarkan() {
        muatPilihan();
        muatTransaksi();
    }

    // ===================== TAB PEMINJAMAN =====================

    private JPanel buatTabPinjam() {
        TombolBerwarna btnTambah = new TombolBerwarna("Tambah ke Daftar", Tema.UTAMA, Ikon.Jenis.TAMBAH).ukuran(175, 36);
        JPanel form = UiHelper.panelForm(
                new JLabel[]{Gaya.label("Tanggal pinjam"), Gaya.label("Anggota"), new JLabel(""),
                        Gaya.label("Koleksi"), new JLabel(""), Gaya.label("Jumlah")},
                new JComponent[]{txtTanggal, cmbAnggota, lblAturan, cmbKoleksi, lblStok, spnJumlah});
        JPanel isiForm = new JPanel(new BorderLayout(0, 14));
        isiForm.setOpaque(false);
        isiForm.add(form, BorderLayout.NORTH);
        isiForm.add(Gaya.barisKanan(0, btnTambah), BorderLayout.CENTER);
        KartuBulat kartuForm = Gaya.kartu("Data Peminjaman", Ikon.Jenis.TRANSAKSI, isiForm);
        kartuForm.setPreferredSize(new Dimension(430, 0));

        TombolBerwarna btnHapusBaris = new TombolBerwarna("Hapus Baris", Tema.MERAH, Ikon.Jenis.HAPUS);
        TombolBerwarna btnBatal = new TombolBerwarna("Batal", Tema.HIJAU, Ikon.Jenis.BERSIHKAN).ukuran(110, 38);
        TombolBerwarna btnSimpan = new TombolBerwarna("Simpan Peminjaman", Tema.UTAMA, Ikon.Jenis.SIMPAN).ukuran(190, 38);
        Gaya.tengah(tabelKeranjang, 0, 2, 3);
        tabelKeranjang.getColumnModel().getColumn(1).setPreferredWidth(320);
        JPanel isiDaftar = new JPanel(new BorderLayout(0, 10));
        isiDaftar.setOpaque(false);
        isiDaftar.add(Gaya.gulir(tabelKeranjang), BorderLayout.CENTER);
        isiDaftar.add(Gaya.barisKanan(10, btnHapusBaris, btnBatal, btnSimpan), BorderLayout.SOUTH);
        KartuBulat kartuDaftar = Gaya.kartu("Daftar Koleksi yang Dipinjam", Ikon.Jenis.BUKU, isiDaftar);

        cmbAnggota.addActionListener(e -> tampilkanAturan());
        cmbKoleksi.addActionListener(e -> tampilkanStok());
        btnTambah.addActionListener(e -> tambahKeDaftar());
        btnHapusBaris.addActionListener(e -> hapusBaris());
        btnBatal.addActionListener(e -> kosongkanDaftar());
        btnSimpan.addActionListener(e -> simpanPeminjaman());

        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);
        panel.add(kartuForm, BorderLayout.WEST);
        panel.add(kartuDaftar, BorderLayout.CENTER);
        return panel;
    }

    private void muatPilihan() {
        try {
            cmbAnggota.removeAllItems();
            for (Anggota a : anggotaDao.cariSemua()) {
                cmbAnggota.addItem(a);
            }
            muatKoleksi();
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void muatKoleksi() throws SQLException {
        Object terpilih = cmbKoleksi.getSelectedItem();
        String kodeTerpilih = (terpilih == null) ? null : ((Koleksi) terpilih).getKode();
        cmbKoleksi.removeAllItems();
        for (Koleksi k : koleksiDao.cariSemua()) {
            cmbKoleksi.addItem(k);
            if (k.getKode().equals(kodeTerpilih)) {
                cmbKoleksi.setSelectedItem(k);
            }
        }
        tampilkanStok();
    }

    private void tampilkanAturan() {
        Anggota a = (Anggota) cmbAnggota.getSelectedItem();
        // nilai batas dan lama pinjam berasal dari method override Mahasiswa/Dosen
        lblAturan.setText(a == null ? " " : "Batas pinjam " + a.getBatasPinjam()
                + " koleksi, lama pinjam " + a.getLamaPinjam() + " hari");
    }

    private void tampilkanStok() {
        Koleksi k = (Koleksi) cmbKoleksi.getSelectedItem();
        lblStok.setText(k == null ? " " : "Kode " + k.getKode() + ", stok tersedia: " + k.getStok());
    }

    private void tambahKeDaftar() {
        Koleksi k = (Koleksi) cmbKoleksi.getSelectedItem();
        if (k == null) {
            Pesan.peringatan(this, "Pilih koleksi terlebih dahulu.");
            return;
        }
        int jumlah = (Integer) spnJumlah.getValue();
        for (DetailPeminjaman d : keranjang) {
            if (d.getKoleksi().getKode().equals(k.getKode())) {
                d.setJumlah(d.getJumlah() + jumlah);
                tampilkanKeranjang();
                return;
            }
        }
        keranjang.add(new DetailPeminjaman(k, jumlah));
        tampilkanKeranjang();
    }

    private void hapusBaris() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0) {
            Pesan.peringatan(this, "Pilih baris yang akan dihapus.");
            return;
        }
        keranjang.remove(baris);
        tampilkanKeranjang();
    }

    private void kosongkanDaftar() {
        keranjang.clear();
        tampilkanKeranjang();
    }

    private void tampilkanKeranjang() {
        modelKeranjang.setRowCount(0);
        for (DetailPeminjaman d : keranjang) {
            modelKeranjang.addRow(new Object[]{d.getKoleksi().getKode(), d.getKoleksi().getJudul(),
                    d.getKoleksi().getJenis(), d.getJumlah()});
        }
    }

    private void simpanPeminjaman() {
        try {
            Anggota anggota = (Anggota) cmbAnggota.getSelectedItem();
            if (anggota == null) {
                throw new IllegalArgumentException("Pilih anggota terlebih dahulu.");
            }
            Peminjaman p = new Peminjaman();
            p.setTanggal(Format.tanggal(txtTanggal.getText(), "Tanggal pinjam"));
            p.setAnggota(anggota);
            p.setPetugas(petugas);
            for (DetailPeminjaman d : keranjang) {
                p.tambahDetail(d);
            }
            peminjamanService.pinjam(p);
            Pesan.info(this, "Peminjaman " + p.getNo() + " berhasil disimpan.\n"
                    + "Jatuh tempo: " + p.getTanggalJatuhTempo());
            kosongkanDaftar();
            muatKoleksi();
            muatTransaksi();
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    // ===================== TAB PENGEMBALIAN =====================

    private JPanel buatTabKembali() {
        TombolBerwarna btnMuat = new TombolBerwarna("Tampilkan", Tema.UTAMA, Ikon.Jenis.CARI).ukuran(130, 34);
        Gaya.tengah(tabelTransaksi, 0, 1, 3, 4, 5);
        tabelTransaksi.getColumnModel().getColumn(2).setPreferredWidth(220);
        JPanel isiDaftar = new JPanel(new BorderLayout(0, 10));
        isiDaftar.setOpaque(false);
        isiDaftar.add(Gaya.baris(8, Gaya.label("Status:"), cmbStatus, btnMuat), BorderLayout.NORTH);
        isiDaftar.add(Gaya.gulir(tabelTransaksi), BorderLayout.CENTER);
        KartuBulat kartuDaftar = Gaya.kartu("Daftar Transaksi", Ikon.Jenis.TRANSAKSI, isiDaftar);

        TombolBerwarna btnKembali = new TombolBerwarna("Proses Pengembalian", Tema.KUNING, Ikon.Jenis.KEMBALI)
                .ukuran(200, 36);
        Gaya.tengah(tabelDetail, 0, 2, 3, 4, 5);
        tabelDetail.getColumnModel().getColumn(1).setPreferredWidth(280);
        txtTglKembali.setColumns(10);
        JPanel isiDetail = new JPanel(new BorderLayout(0, 10));
        isiDetail.setOpaque(false);
        isiDetail.add(Gaya.gulir(tabelDetail), BorderLayout.CENTER);
        isiDetail.add(Gaya.baris(8, Gaya.label("Tanggal kembali:"), txtTglKembali, btnKembali), BorderLayout.SOUTH);
        KartuBulat kartuDetail = Gaya.kartu("Detail Transaksi Terpilih", Ikon.Jenis.BUKU, isiDetail);

        btnMuat.addActionListener(e -> muatTransaksi());
        cmbStatus.addActionListener(e -> muatTransaksi());
        btnKembali.addActionListener(e -> prosesPengembalian());
        tabelTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetailTerpilih();
            }
        });

        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 14));
        panel.setOpaque(false);
        panel.add(kartuDaftar);
        panel.add(kartuDetail);
        return panel;
    }

    private void muatTransaksi() {
        String status = (String) cmbStatus.getSelectedItem();
        try {
            List<Peminjaman> daftar = "Semua".equals(status)
                    ? peminjamanDao.cariSemua()
                    : peminjamanDao.cariByStatus(status);
            modelTransaksi.setRowCount(0);
            modelDetail.setRowCount(0);
            for (Peminjaman p : daftar) {
                modelTransaksi.addRow(new Object[]{p.getNo(), p.getTanggal(), p.getAnggota().getNama(),
                        p.getAnggota().getJenis(), p.getTanggalJatuhTempo(), p.getStatus()});
            }
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private String noTerpilih() {
        int baris = tabelTransaksi.getSelectedRow();
        return baris < 0 ? null : modelTransaksi.getValueAt(baris, 0).toString();
    }

    private void tampilkanDetailTerpilih() {
        String no = noTerpilih();
        modelDetail.setRowCount(0);
        if (no == null) {
            return;
        }
        try {
            Peminjaman p = peminjamanDao.cariByNo(no);
            if (p == null) {
                return;
            }
            for (DetailPeminjaman d : p.getDetails()) {
                modelDetail.addRow(new Object[]{d.getKoleksi().getKode(), d.getKoleksi().getJudul(),
                        d.getKoleksi().getJenis(), d.getJumlah(),
                        d.getTglKembali() == null ? "-" : d.getTglKembali(), Format.rupiah(d.getDenda())});
            }
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void prosesPengembalian() {
        String no = noTerpilih();
        if (no == null) {
            Pesan.peringatan(this, "Pilih transaksi yang akan dikembalikan.");
            return;
        }
        try {
            LocalDate tglKembali = Format.tanggal(txtTglKembali.getText(), "Tanggal kembali");
            if (!Pesan.konfirmasi(this, "Proses pengembalian " + no + " pada " + tglKembali + "?")) {
                return;
            }
            Peminjaman p = peminjamanService.kembalikan(no, tglKembali);
            int terlambat = peminjamanService.hitungHariTerlambat(p, tglKembali);
            Pesan.info(this, "Pengembalian " + no + " berhasil.\n"
                    + "Terlambat: " + terlambat + " hari\n"
                    + "Total denda: " + Format.rupiah(p.getTotalDenda()));
            muatTransaksi();
            muatKoleksi();
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }
}
