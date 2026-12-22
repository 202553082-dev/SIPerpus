package id.umk.siperpus.view;

import id.umk.siperpus.dao.LaporanDao;
import id.umk.siperpus.dao.PeminjamanDao;
import id.umk.siperpus.model.Peminjaman;
import id.umk.siperpus.model.RekapPeminjaman;
import id.umk.siperpus.service.LaporanService;
import id.umk.siperpus.util.Format;
import id.umk.siperpus.util.Pesan;
import id.umk.siperpus.util.UiHelper;
import id.umk.siperpus.view.komponen.Gaya;
import id.umk.siperpus.view.komponen.Ikon;
import id.umk.siperpus.view.komponen.KolomTeks;
import id.umk.siperpus.view.komponen.Tema;
import id.umk.siperpus.view.komponen.TombolBerwarna;
import id.umk.siperpus.view.komponen.TombolTab;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;

public class FormLaporan extends Halaman {
    private static final long serialVersionUID = 1L;
    private final CardLayout kartuIsi = new CardLayout();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final LaporanDao laporanDao = new LaporanDao();
    private final LaporanService laporanService = new LaporanService();

    // ---- L1 ----
    private final JComboBox<String> cmbNo = new JComboBox<>();
    private final JTextArea txtPreview = new JTextArea(18, 64);
    private Peminjaman buktiTerpilih;

    // ---- L2 ----
    private final KolomTeks txtAwal = new KolomTeks("yyyy-MM-dd", LocalDate.now().withDayOfMonth(1).toString());
    private final KolomTeks txtAkhir = new KolomTeks("yyyy-MM-dd", LocalDate.now().toString());
    private final DefaultTableModel modelRekap =
            UiHelper.modelTabel("No", "Nama Anggota", "Jenis", "Jml Transaksi", "Jml Koleksi", "Total Denda");
    private final JTable tabelRekap = Gaya.tabel(modelRekap);
    private final JLabel lblTotal = new JLabel(" ");
    private List<RekapPeminjaman> rekapTerakhir = new ArrayList<>();
    private LocalDate awalTerakhir;
    private LocalDate akhirTerakhir;

    // ---- L3 ----
    private final KolomTeks txtBulan = new KolomTeks("yyyy-MM", YearMonth.now().toString());
    private final DefaultTableModel modelAktif =
            UiHelper.modelTabel("Peringkat", "Nama Anggota", "Jenis", "Jml Transaksi", "Jml Koleksi", "Total Denda");
    private final JTable tabelAktif = Gaya.tabel(modelAktif);
    private List<RekapPeminjaman> aktifTerakhir = new ArrayList<>();
    private YearMonth bulanTerakhir;

    // ---- L4 ----
    private final KolomTeks txtAcuan = new KolomTeks("yyyy-MM-dd", LocalDate.now().toString());
    private final DefaultTableModel modelTunggakan = UiHelper.modelTabel("No", "No Pinjam", "Anggota", "Jenis",
            "Tgl Pinjam", "Jatuh Tempo", "Terlambat", "Koleksi", "Perkiraan Denda");
    private final JTable tabelTunggakan = Gaya.tabel(modelTunggakan);
    private final JLabel lblTunggakan = new JLabel(" ");
    private List<Peminjaman> tunggakanTerakhir = new ArrayList<>();
    private LocalDate acuanTerakhir;

    public FormLaporan() {
        Gaya.combo(cmbNo);
        TombolTab tabBukti = new TombolTab("Bukti Peminjaman (L1)", Ikon.Jenis.LAPORAN, false);
        TombolTab tabRekap = new TombolTab("Rekap per Periode (L2)", Ikon.Jenis.TRANSAKSI, false);
        TombolTab tabAktif = new TombolTab("Anggota Teraktif (L3)", Ikon.Jenis.ANGGOTA, false);
        TombolTab tabTunggakan = new TombolTab("Tunggakan (L4)", Ikon.Jenis.KEMBALI, false);
        ButtonGroup grup = new ButtonGroup();
        grup.add(tabBukti);
        grup.add(tabRekap);
        grup.add(tabAktif);
        grup.add(tabTunggakan);
        tabBukti.setSelected(true);

        JPanel halamanIsi = new JPanel(kartuIsi);
        halamanIsi.setOpaque(false);
        halamanIsi.add(buatTabBukti(), "bukti");
        halamanIsi.add(buatTabRekap(), "rekap");
        halamanIsi.add(buatTabAktif(), "aktif");
        halamanIsi.add(buatTabTunggakan(), "tunggakan");
        tabBukti.addActionListener(e -> kartuIsi.show(halamanIsi, "bukti"));
        tabRekap.addActionListener(e -> kartuIsi.show(halamanIsi, "rekap"));
        tabAktif.addActionListener(e -> kartuIsi.show(halamanIsi, "aktif"));
        tabTunggakan.addActionListener(e -> kartuIsi.show(halamanIsi, "tunggakan"));

        add(Gaya.baris(10, tabBukti, tabRekap, tabAktif, tabTunggakan), BorderLayout.NORTH);
        add(halamanIsi, BorderLayout.CENTER);
        muatNomor();
    }

    @Override
    public void segarkan() {
        muatNomor();
    }

    // ===================== L1 =====================

    private JPanel buatTabBukti() {
        TombolBerwarna btnTampil = new TombolBerwarna("Preview", Tema.UTAMA, Ikon.Jenis.CARI).ukuran(120, 34);
        TombolBerwarna btnPdf = new TombolBerwarna("Ekspor PDF", Tema.MERAH, Ikon.Jenis.PDF).ukuran(135, 34);
        TombolBerwarna btnCetak = new TombolBerwarna("Cetak", Tema.UNGU, Ikon.Jenis.CETAK).ukuran(110, 34);

        txtPreview.setEditable(false);
        txtPreview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtPreview.setForeground(Tema.TEKS);
        txtPreview.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);
        isi.add(Gaya.baris(8, Gaya.label("No Peminjaman:"), cmbNo, btnTampil, btnPdf, btnCetak), BorderLayout.NORTH);
        isi.add(Gaya.gulir(txtPreview), BorderLayout.CENTER);

        btnTampil.addActionListener(e -> previewBukti());
        btnPdf.addActionListener(e -> eksporBukti());
        btnCetak.addActionListener(e -> cetakBukti());
        return Gaya.kartu("Bukti Peminjaman per Nomor Transaksi", Ikon.Jenis.LAPORAN, isi);
    }

    private void muatNomor() {
        try {
            cmbNo.removeAllItems();
            for (Peminjaman p : peminjamanDao.cariSemua()) {
                cmbNo.addItem(p.getNo());
            }
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void previewBukti() {
        String no = (String) cmbNo.getSelectedItem();
        if (no == null) {
            Pesan.peringatan(this, "Belum ada transaksi peminjaman.");
            return;
        }
        try {
            buktiTerpilih = peminjamanDao.cariByNo(no);
            txtPreview.setText(laporanService.teksBukti(buktiTerpilih));
            txtPreview.setCaretPosition(0);
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void eksporBukti() {
        if (buktiTerpilih == null) {
            Pesan.peringatan(this, "Klik Preview terlebih dahulu.");
            return;
        }
        try {
            bukaFile(laporanService.pdfBukti(buktiTerpilih));
        } catch (IOException e) {
            Pesan.peringatan(this, "PDF gagal dibuat: " + e.getMessage());
        }
    }

    private void cetakBukti() {
        if (buktiTerpilih == null) {
            Pesan.peringatan(this, "Klik Preview terlebih dahulu.");
            return;
        }
        try {
            txtPreview.print();
        } catch (PrinterException e) {
            Pesan.peringatan(this, "Gagal mencetak: " + e.getMessage());
        }
    }

    // ===================== L2 =====================

    private JPanel buatTabRekap() {
        TombolBerwarna btnTampil = new TombolBerwarna("Tampilkan", Tema.UTAMA, Ikon.Jenis.CARI).ukuran(130, 34);
        TombolBerwarna btnPdf = new TombolBerwarna("Ekspor PDF", Tema.MERAH, Ikon.Jenis.PDF).ukuran(135, 34);
        TombolBerwarna btnCetak = new TombolBerwarna("Cetak", Tema.UNGU, Ikon.Jenis.CETAK).ukuran(110, 34);
        txtAwal.setColumns(9);
        txtAkhir.setColumns(9);

        Gaya.tengah(tabelRekap, 0, 2, 3, 4, 5);
        tabelRekap.getColumnModel().getColumn(0).setMaxWidth(50);
        tabelRekap.getColumnModel().getColumn(1).setPreferredWidth(240);
        lblTotal.setIcon(new Ikon(Ikon.Jenis.INFO, 16, Tema.UTAMA));
        lblTotal.setIconTextGap(8);
        lblTotal.setFont(Tema.font(Font.BOLD, 12));
        lblTotal.setForeground(Tema.UTAMA_TUA);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);
        isi.add(Gaya.baris(8, Gaya.label("Tanggal awal:"), txtAwal, Gaya.label("akhir:"), txtAkhir,
                btnTampil, btnPdf, btnCetak), BorderLayout.NORTH);
        isi.add(Gaya.gulir(tabelRekap), BorderLayout.CENTER);
        isi.add(lblTotal, BorderLayout.SOUTH);

        btnTampil.addActionListener(e -> tampilkanRekap());
        btnPdf.addActionListener(e -> eksporRekap());
        btnCetak.addActionListener(e -> cetakRekap());
        return Gaya.kartu("Rekap Peminjaman per Anggota", Ikon.Jenis.TRANSAKSI, isi);
    }

    private void tampilkanRekap() {
        try {
            LocalDate awal = Format.tanggal(txtAwal.getText(), "Tanggal awal");
            LocalDate akhir = Format.tanggal(txtAkhir.getText(), "Tanggal akhir");
            if (akhir.isBefore(awal)) {
                throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal.");
            }
            rekapTerakhir = laporanDao.rekapPerAnggota(awal, akhir);
            awalTerakhir = awal;
            akhirTerakhir = akhir;

            modelRekap.setRowCount(0);
            int no = 1;
            int totalTransaksi = 0;
            int totalDenda = 0;
            for (RekapPeminjaman r : rekapTerakhir) {
                modelRekap.addRow(new Object[]{no++, r.getNama(), r.getJenis(), r.getJumlahTransaksi(),
                        r.getJumlahKoleksi(), Format.rupiah(r.getTotalDenda())});
                totalTransaksi += r.getJumlahTransaksi();
                totalDenda += r.getTotalDenda();
            }
            lblTotal.setText("Total transaksi: " + totalTransaksi + "   |   Total denda: "
                    + Format.rupiah(totalDenda));
            if (rekapTerakhir.isEmpty()) {
                Pesan.info(this, "Tidak ada peminjaman pada periode tersebut.");
            }
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void eksporRekap() {
        if (awalTerakhir == null) {
            Pesan.peringatan(this, "Klik Tampilkan terlebih dahulu.");
            return;
        }
        try {
            bukaFile(laporanService.pdfRekap(rekapTerakhir, awalTerakhir, akhirTerakhir));
        } catch (IOException e) {
            Pesan.peringatan(this, "PDF gagal dibuat: " + e.getMessage());
        }
    }

    private void cetakRekap() {
        if (awalTerakhir == null) {
            Pesan.peringatan(this, "Klik Tampilkan terlebih dahulu.");
            return;
        }
        try {
            tabelRekap.print();
        } catch (PrinterException e) {
            Pesan.peringatan(this, "Gagal mencetak: " + e.getMessage());
        }
    }

    // ===================== L3 =====================

    private JPanel buatTabAktif() {
        TombolBerwarna btnTampil = new TombolBerwarna("Tampilkan", Tema.UTAMA, Ikon.Jenis.CARI).ukuran(130, 34);
        TombolBerwarna btnPdf = new TombolBerwarna("Ekspor PDF", Tema.MERAH, Ikon.Jenis.PDF).ukuran(135, 34);
        TombolBerwarna btnCetak = new TombolBerwarna("Cetak", Tema.UNGU, Ikon.Jenis.CETAK).ukuran(110, 34);
        txtBulan.setColumns(7);

        Gaya.tengah(tabelAktif, 0, 2, 3, 4, 5);
        tabelAktif.getColumnModel().getColumn(0).setMaxWidth(90);
        tabelAktif.getColumnModel().getColumn(1).setPreferredWidth(240);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);
        isi.add(Gaya.baris(8, Gaya.label("Bulan:"), txtBulan, btnTampil, btnPdf, btnCetak), BorderLayout.NORTH);
        isi.add(Gaya.gulir(tabelAktif), BorderLayout.CENTER);
        isi.add(Gaya.info("Urutan: transaksi terbanyak, lalu koleksi terbanyak, lalu nama (maksimal 5 anggota)."),
                BorderLayout.SOUTH);

        btnTampil.addActionListener(e -> tampilkanAktif());
        btnPdf.addActionListener(e -> eksporAktif());
        btnCetak.addActionListener(e -> cetakTabel(bulanTerakhir != null, tabelAktif));
        return Gaya.kartu("5 Anggota Paling Aktif per Bulan", Ikon.Jenis.ANGGOTA, isi);
    }

    private void tampilkanAktif() {
        try {
            YearMonth bulan = Format.bulan(txtBulan.getText(), "Bulan");
            aktifTerakhir = laporanDao.anggotaTeraktif(bulan, 5);
            bulanTerakhir = bulan;
            modelAktif.setRowCount(0);
            int peringkat = 1;
            for (RekapPeminjaman r : aktifTerakhir) {
                modelAktif.addRow(new Object[]{peringkat++, r.getNama(), r.getJenis(), r.getJumlahTransaksi(),
                        r.getJumlahKoleksi(), Format.rupiah(r.getTotalDenda())});
            }
            if (aktifTerakhir.isEmpty()) {
                Pesan.info(this, "Tidak ada peminjaman pada bulan " + bulan + ".");
            }
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void eksporAktif() {
        if (bulanTerakhir == null) {
            Pesan.peringatan(this, "Klik Tampilkan terlebih dahulu.");
            return;
        }
        try {
            bukaFile(laporanService.pdfTeraktif(aktifTerakhir, bulanTerakhir));
        } catch (IOException e) {
            Pesan.peringatan(this, "PDF gagal dibuat: " + e.getMessage());
        }
    }

    // ===================== L4 =====================

    private JPanel buatTabTunggakan() {
        TombolBerwarna btnTampil = new TombolBerwarna("Tampilkan", Tema.UTAMA, Ikon.Jenis.CARI).ukuran(130, 34);
        TombolBerwarna btnPdf = new TombolBerwarna("Ekspor PDF", Tema.MERAH, Ikon.Jenis.PDF).ukuran(135, 34);
        TombolBerwarna btnCetak = new TombolBerwarna("Cetak", Tema.UNGU, Ikon.Jenis.CETAK).ukuran(110, 34);
        txtAcuan.setColumns(9);

        Gaya.tengah(tabelTunggakan, 0, 1, 3, 4, 5, 6, 7, 8);
        tabelTunggakan.getColumnModel().getColumn(0).setMaxWidth(50);
        tabelTunggakan.getColumnModel().getColumn(2).setPreferredWidth(200);
        lblTunggakan.setIcon(new Ikon(Ikon.Jenis.INFO, 16, Tema.UTAMA));
        lblTunggakan.setIconTextGap(8);
        lblTunggakan.setFont(Tema.font(Font.BOLD, 12));
        lblTunggakan.setForeground(Tema.UTAMA_TUA);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);
        isi.add(Gaya.baris(8, Gaya.label("Per tanggal:"), txtAcuan, btnTampil, btnPdf, btnCetak),
                BorderLayout.NORTH);
        isi.add(Gaya.gulir(tabelTunggakan), BorderLayout.CENTER);
        isi.add(lblTunggakan, BorderLayout.SOUTH);

        btnTampil.addActionListener(e -> tampilkanTunggakan());
        btnPdf.addActionListener(e -> eksporTunggakan());
        btnCetak.addActionListener(e -> cetakTabel(acuanTerakhir != null, tabelTunggakan));
        return Gaya.kartu("Daftar Tunggakan (Lewat Jatuh Tempo)", Ikon.Jenis.KEMBALI, isi);
    }

    private void tampilkanTunggakan() {
        try {
            LocalDate acuan = Format.tanggal(txtAcuan.getText(), "Tanggal");
            tunggakanTerakhir = laporanService.daftarTunggakan(laporanDao.sedangDipinjam(), acuan);
            acuanTerakhir = acuan;
            modelTunggakan.setRowCount(0);
            int no = 1;
            int totalDenda = 0;
            for (Peminjaman p : tunggakanTerakhir) {
                int hari = laporanService.hariTerlambat(p, acuan);
                int denda = p.hitungPerkiraanDenda(hari);
                modelTunggakan.addRow(new Object[]{no++, p.getNo(), p.getAnggota().getNama(),
                        p.getAnggota().getJenis(), p.getTanggal(), p.getTanggalJatuhTempo(), hari + " hari",
                        p.getTotalJumlah(), Format.rupiah(denda)});
                totalDenda += denda;
            }
            lblTunggakan.setText("Jumlah tunggakan: " + tunggakanTerakhir.size()
                    + " transaksi   |   Total perkiraan denda: " + Format.rupiah(totalDenda));
            if (tunggakanTerakhir.isEmpty()) {
                Pesan.info(this, "Tidak ada peminjaman yang terlambat per " + acuan + ".");
            }
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void eksporTunggakan() {
        if (acuanTerakhir == null) {
            Pesan.peringatan(this, "Klik Tampilkan terlebih dahulu.");
            return;
        }
        try {
            bukaFile(laporanService.pdfTunggakan(tunggakanTerakhir, acuanTerakhir));
        } catch (IOException e) {
            Pesan.peringatan(this, "PDF gagal dibuat: " + e.getMessage());
        }
    }

    /** Mencetak tabel laporan (L3, L4) setelah data ditampilkan. */
    private void cetakTabel(boolean sudahTampil, JTable tabel) {
        if (!sudahTampil) {
            Pesan.peringatan(this, "Klik Tampilkan terlebih dahulu.");
            return;
        }
        try {
            tabel.print();
        } catch (PrinterException e) {
            Pesan.peringatan(this, "Gagal mencetak: " + e.getMessage());
        }
    }

    /** Membuka PDF dengan aplikasi PDF bawaan laptop agar bisa dilihat dan dicetak. */
    private void bukaFile(File file) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
            Pesan.info(this, "PDF tersimpan di:\n" + file.getAbsolutePath());
        } catch (IOException e) {
            Pesan.info(this, "PDF tersimpan di:\n" + file.getAbsolutePath()
                    + "\n(Buka manual karena tidak ada aplikasi PDF default.)");
        }
    }
}
