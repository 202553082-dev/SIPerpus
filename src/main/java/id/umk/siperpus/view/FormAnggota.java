package id.umk.siperpus.view;

import id.umk.siperpus.dao.AnggotaDao;
import id.umk.siperpus.model.Anggota;
import id.umk.siperpus.model.Dosen;
import id.umk.siperpus.model.Mahasiswa;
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

public class FormAnggota extends Halaman {
    private static final long serialVersionUID = 1L;
    private final AnggotaDao anggotaDao = new AnggotaDao();

    private final KolomTeks txtId = new KolomTeks("Otomatis");
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Mahasiswa", "Dosen"});
    private final KolomTeks txtNama = new KolomTeks("Masukkan nama lengkap...");
    private final KolomTeks txtNoHp = new KolomTeks("Contoh: 081234567890");
    private final KolomTeks txtNomorInduk = new KolomTeks("NIM / NIDN (angka)");
    private final KolomTeks txtProdiUnit = new KolomTeks("Prodi / unit kerja...");
    private final JLabel lblNomorInduk = Gaya.label("NIM");
    private final JLabel lblProdiUnit = Gaya.label("Prodi");

    private final KolomTeks txtCari = new KolomTeks("Cari nama atau NIM/NIDN...");
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"Semua", "Mahasiswa", "Dosen"});
    private final DefaultTableModel model =
            UiHelper.modelTabel("ID", "Jenis", "Nama", "No HP", "NIM/NIDN", "Prodi/Unit");
    private final JTable tabel = Gaya.tabel(model);
    private final JLabel lblTotal = new JLabel();

    public FormAnggota() {
        txtId.setEditable(false);
        Gaya.combo(cmbJenis);
        Gaya.combo(cmbFilter);

        JPanel form = UiHelper.panelForm(
                new JLabel[]{Gaya.label("ID"), Gaya.label("Jenis"), Gaya.label("Nama"),
                        Gaya.label("No HP"), lblNomorInduk, lblProdiUnit},
                new JComponent[]{txtId, cmbJenis, txtNama, txtNoHp, txtNomorInduk, txtProdiUnit});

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
        KartuBulat kartuForm = Gaya.kartu("Form Anggota", Ikon.Jenis.ANGGOTA, isiForm);
        kartuForm.setPreferredSize(new Dimension(380, 0));

        txtCari.tanpaBorder();
        TombolBerwarna btnCari = new TombolBerwarna("Cari", Tema.UTAMA, Ikon.Jenis.CARI).ukuran(100, 34);
        TombolBerwarna btnSemua = new TombolBerwarna("Semua", Tema.UNGU, Ikon.Jenis.BERSIHKAN).ukuran(110, 34);
        KartuBulat panelCari = new KartuBulat(new BorderLayout(8, 0));
        panelCari.setBorder(BorderFactory.createEmptyBorder(6, 12, 9, 9));
        panelCari.add(new JLabel(new Ikon(Ikon.Jenis.CARI, 18, Tema.HINT)), BorderLayout.WEST);
        panelCari.add(txtCari, BorderLayout.CENTER);
        panelCari.add(Gaya.baris(8, cmbFilter, btnCari, btnSemua), BorderLayout.EAST);

        Gaya.tengah(tabel, 0, 1);
        tabel.getColumnModel().getColumn(0).setMaxWidth(50);
        KartuBulat kartuTabel = Gaya.kartu("Daftar Anggota", Ikon.Jenis.ANGGOTA, Gaya.gulir(tabel));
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

        cmbJenis.addActionListener(e -> ubahLabel());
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

    private void ubahLabel() {
        boolean mahasiswa = "Mahasiswa".equals(cmbJenis.getSelectedItem());
        lblNomorInduk.setText(mahasiswa ? "NIM" : "NIDN");
        lblProdiUnit.setText(mahasiswa ? "Prodi" : "Unit");
    }

    /** Membuat objek dari isi form. Setter di model akan menolak input yang tidak sah. */
    private Anggota ambilDariForm() {
        int id = txtId.getText().isBlank() ? 0 : Integer.parseInt(txtId.getText());
        String nama = txtNama.getText();
        String noHp = txtNoHp.getText().trim();
        String nomorInduk = txtNomorInduk.getText().trim();
        String prodiUnit = txtProdiUnit.getText();
        if ("Mahasiswa".equals(cmbJenis.getSelectedItem())) {
            return new Mahasiswa(id, nama, noHp, nomorInduk, prodiUnit);
        }
        return new Dosen(id, nama, noHp, nomorInduk, prodiUnit);
    }

    private void simpan() {
        if (!txtId.getText().isBlank()) {
            Pesan.peringatan(this, "Data ini sudah tersimpan. Pakai tombol Ubah,\n"
                    + "atau klik Bersihkan untuk menambah anggota baru.");
            return;
        }
        try {
            Anggota a = ambilDariForm();
            if (anggotaDao.adaNomorInduk(a.getNomorInduk(), 0)) {
                Pesan.peringatan(this, "NIM/NIDN " + a.getNomorInduk() + " sudah terdaftar.");
                return;
            }
            anggotaDao.simpan(a);
            Pesan.info(this, "Data anggota berhasil disimpan.");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void ubah() {
        if (txtId.getText().isBlank()) {
            Pesan.peringatan(this, "Pilih data anggota di tabel terlebih dahulu.");
            return;
        }
        try {
            Anggota a = ambilDariForm();
            if (anggotaDao.adaNomorInduk(a.getNomorInduk(), a.getId())) {
                Pesan.peringatan(this, "NIM/NIDN " + a.getNomorInduk() + " sudah dipakai anggota lain.");
                return;
            }
            anggotaDao.ubah(a);
            Pesan.info(this, "Data anggota berhasil diubah.");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException e) {
            Pesan.peringatan(this, e.getMessage());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void hapus() {
        if (txtId.getText().isBlank()) {
            Pesan.peringatan(this, "Pilih data anggota di tabel terlebih dahulu.");
            return;
        }
        if (!Pesan.konfirmasi(this, "Hapus anggota " + txtNama.getText() + "?")) {
            return;
        }
        try {
            anggotaDao.hapus(txtId.getText());
            Pesan.info(this, "Data anggota berhasil dihapus.");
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
                tampilkan(anggotaDao.cari(kataKunci));
            } else {
                tampilkan(anggotaDao.cari(kataKunci, jenis));
            }
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void muatData() {
        try {
            tampilkan(anggotaDao.cariSemua());
        } catch (SQLException e) {
            Pesan.errorDatabase(this, e);
        }
    }

    private void tampilkan(List<Anggota> daftar) {
        model.setRowCount(0);
        for (Anggota a : daftar) {
            model.addRow(new Object[]{a.getId(), a.getJenis(), a.getNama(), a.getNoHp(),
                    a.getNomorInduk(), a.getProdiUnit()});
        }
        lblTotal.setText("Total data: " + daftar.size() + " anggota");
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        txtId.setText(model.getValueAt(baris, 0).toString());
        cmbJenis.setSelectedItem(model.getValueAt(baris, 1).toString());
        txtNama.setText(model.getValueAt(baris, 2).toString());
        txtNoHp.setText(model.getValueAt(baris, 3).toString());
        txtNomorInduk.setText(model.getValueAt(baris, 4).toString());
        txtProdiUnit.setText(model.getValueAt(baris, 5).toString());
    }

    private void bersihkan() {
        txtId.setText("");
        cmbJenis.setSelectedIndex(0);
        txtNama.setText("");
        txtNoHp.setText("");
        txtNomorInduk.setText("");
        txtProdiUnit.setText("");
        tabel.clearSelection();
        txtNama.requestFocus();
    }
}
