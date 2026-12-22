package id.umk.siperpus;

import id.umk.siperpus.dao.AnggotaDao;
import id.umk.siperpus.dao.KoleksiDao;
import id.umk.siperpus.dao.LaporanDao;
import id.umk.siperpus.dao.PeminjamanDao;
import id.umk.siperpus.dao.PetugasDao;
import id.umk.siperpus.model.Anggota;
import id.umk.siperpus.model.Buku;
import id.umk.siperpus.model.Mahasiswa;
import id.umk.siperpus.model.Peminjaman;
import id.umk.siperpus.model.Petugas;
import id.umk.siperpus.model.RekapPeminjaman;
import id.umk.siperpus.service.LaporanService;
import id.umk.siperpus.service.PeminjamanService;
import id.umk.siperpus.util.Format;
import id.umk.siperpus.util.Koneksi;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Uji black-box otomatis untuk 12 kasus uji di template (Bagian 7.1).
 *
 * Syarat: MySQL di XAMPP menyala dan sql/siperpus.sql baru saja diimpor
 * (data contoh masih asli). Setelah selesai, data yang diubah oleh uji
 * dikembalikan seperti semula, jadi uji ini boleh dijalankan berulang kali.
 *
 * Cara menjalankan:
 *   - VS Code: buka file ini lalu klik "Run" di atas method main, atau
 *   - mvn test-compile exec:java -Dexec.mainClass=id.umk.siperpus.UjiBlackBox
 *         -Dexec.classpathScope=test
 */
public class UjiBlackBox {

    /** Transaksi contoh yang masih DIPINJAM (Budi Santoso, 2026-12-14) dipakai untuk uji pengembalian. */
    private static final String NO_KEMBALI = "PJ-0455";

    private static int lulus = 0;
    private static int gagal = 0;

    private interface Langkah {
        void jalankan() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        if (!Koneksi.tesKoneksi()) {
            System.out.println("MySQL belum menyala. Jalankan MySQL di XAMPP Control Panel.");
            return;
        }
        PeminjamanDao peminjamanDao = new PeminjamanDao();
        Peminjaman pj2 = peminjamanDao.cariByNo(NO_KEMBALI);
        if (pj2 == null || !"DIPINJAM".equals(pj2.getStatus())) {
            System.out.println("Data contoh sudah berubah. Impor ulang sql/siperpus.sql dulu, lalu jalankan lagi.");
            return;
        }

        AnggotaDao anggotaDao = new AnggotaDao();
        KoleksiDao koleksiDao = new KoleksiDao();
        PeminjamanService service = new PeminjamanService();
        Petugas petugas = new PetugasDao().login("admin", "admin123");

        System.out.println("=== Uji Black-Box SIPerpus ===\n");

        // 1. Anggota: simpan data valid
        uji(1, "Anggota - simpan data valid", () -> {
            anggotaDao.simpan(new Mahasiswa(0, "Uji Baru", "081200000000", "202599999", "Sistem Informasi"));
            List<Anggota> hasil = anggotaDao.cari("Uji Baru");
            periksa(hasil.size() == 1, "data tersimpan dan bisa dicari");
            anggotaDao.hapus(String.valueOf(hasil.get(0).getId()));   // bersihkan
        });

        // 2. Anggota: nama kosong ditolak
        uji(2, "Anggota - nama kosong", () -> harusDitolak(
                () -> new Mahasiswa(0, "", "081200000000", "202599998", "Sistem Informasi"),
                "Nama anggota tidak boleh kosong."));

        // 3. Anggota: NIM duplikat ditolak
        uji(3, "Anggota - NIM duplikat", () -> {
            periksa(anggotaDao.adaNomorInduk("202553015", 0), "NIM 202553015 terdeteksi sudah terdaftar");
            harusDitolak(() -> anggotaDao.simpan(
                    new Mahasiswa(0, "Duplikat", "081200000001", "202553015", "Sistem Informasi")), null);
        });

        // 4. Anggota: cari dengan filter jenis Dosen
        uji(4, "Anggota - filter jenis Dosen", () ->
                periksa(anggotaDao.cari("", "Dosen").size() == 20, "tabel berisi 20 dosen"));

        // 5. Koleksi: stok bukan angka
        uji(5, "Koleksi - stok bukan angka", () -> harusDitolak(
                () -> Format.angka("lima", "Stok"), "Stok harus berupa angka bulat."));

        // 6. Koleksi: kode duplikat
        uji(6, "Koleksi - kode duplikat", () -> {
            periksa(koleksiDao.adaKode("BK001"), "kode BK001 terdeteksi sudah dipakai");
            harusDitolak(() -> koleksiDao.simpan(
                    new Buku("BK001", "Buku Uji", "Penulis Uji", 1, "Penerbit Uji")), null);
        });

        // 7. Transaksi: melebihi batas pinjam
        uji(7, "Transaksi - melebihi batas pinjam", () -> {
            Anggota siti = anggotaDao.cari("Siti").get(0);
            int jumlahSebelum = peminjamanDao.cariSemua().size();
            Peminjaman p = peminjamanBaru(siti, petugas);
            p.tambahDetail(koleksiDao.cariByKode("BK001"), 3);
            harusDitolak(() -> service.pinjam(p), null);
            periksa(peminjamanDao.cariSemua().size() == jumlahSebelum, "tidak ada transaksi yang tersimpan");
        });

        // 8. Transaksi: pinjam valid (master-detail)
        uji(8, "Transaksi - pinjam valid", () -> {
            Anggota dewi = anggotaDao.cari("Dewi").get(0);
            int stokBk001 = koleksiDao.cariByKode("BK001").getStok();
            int stokSk003 = koleksiDao.cariByKode("SK003").getStok();
            Peminjaman p = peminjamanBaru(dewi, petugas);
            p.tambahDetail(koleksiDao.cariByKode("BK001"), 1);
            p.tambahDetail(koleksiDao.cariByKode("SK003"), 1);
            service.pinjam(p);
            try {
                Peminjaman dariDb = peminjamanDao.cariByNo(p.getNo());
                periksa("PJ-0501".equals(p.getNo()), "nomor otomatis " + p.getNo() + " (lanjutan dari PJ-0500)");
                periksa(dariDb != null && dariDb.getDetails().size() == 2, p.getNo() + " tersimpan dengan 2 detail");
                periksa(koleksiDao.cariByKode("BK001").getStok() == stokBk001 - 1, "stok BK001 berkurang 1");
                periksa(koleksiDao.cariByKode("SK003").getStok() == stokSk003 - 1, "stok SK003 berkurang 1");
            } finally {
                batalkanPeminjaman(p.getNo());   // bersihkan
            }
        });

        // 9. Transaksi: kembali terlambat
        uji(9, "Transaksi - kembali terlambat", () -> {
            int stokBk002 = koleksiDao.cariByKode("BK002").getStok();
            int stokSk002 = koleksiDao.cariByKode("SK002").getStok();
            try {
                Peminjaman k = service.kembalikan(NO_KEMBALI, LocalDate.of(2026, 12, 31));
                periksa(service.hitungHariTerlambat(k, LocalDate.of(2026, 12, 31)) == 3, "terlambat 3 hari");
                periksa(k.getTotalDenda() == 15000, "denda Rp6.000 + Rp9.000 = " + Format.rupiah(k.getTotalDenda()));
                periksa(koleksiDao.cariByKode("BK002").getStok() == stokBk002 + 2, "stok BK002 kembali +2");
                periksa(koleksiDao.cariByKode("SK002").getStok() == stokSk002 + 1, "stok SK002 kembali +1");
                periksa("SELESAI".equals(peminjamanDao.cariByNo(NO_KEMBALI).getStatus()), "status SELESAI");
            } finally {
                batalkanPengembalianContoh();   // bersihkan
            }
        });

        // 10. Laporan: rekap periode (L2) + PDF
        uji(10, "Laporan - rekap periode + PDF", () -> {
            LocalDate awal = LocalDate.of(2026, 12, 1);
            LocalDate akhir = LocalDate.of(2026, 12, 31);
            List<RekapPeminjaman> rekap = new LaporanDao().rekapPerAnggota(awal, akhir);
            periksa(!rekap.isEmpty(), "rekap berisi " + rekap.size() + " anggota");
            File pdf = new LaporanService().pdfRekap(rekap, awal, akhir);
            periksa(pdf.exists() && pdf.length() > 0, "PDF terbentuk: " + pdf.getPath());
        });

        // 11. Laporan tambahan L3: 5 anggota paling aktif bulan Desember 2026
        uji(11, "Laporan L3 - anggota teraktif + PDF", () -> {
            YearMonth bulan = YearMonth.of(2026, 12);
            List<RekapPeminjaman> aktif = new LaporanDao().anggotaTeraktif(bulan, 5);
            periksa(aktif.size() == 5, "tampil 5 anggota");
            periksa("Joko Ardiansyah".equals(aktif.get(0).getNama()) && aktif.get(0).getJumlahTransaksi() == 3,
                    "peringkat 1: Joko Ardiansyah (3 transaksi, 9 koleksi)");
            for (int i = 1; i < aktif.size(); i++) {
                periksa(aktif.get(i - 1).getJumlahTransaksi() >= aktif.get(i).getJumlahTransaksi(),
                        "peringkat " + (i + 1) + " tidak lebih aktif dari peringkat " + i);
            }
            File pdf = new LaporanService().pdfTeraktif(aktif, bulan);
            periksa(pdf.exists() && pdf.length() > 0, "PDF terbentuk: " + pdf.getPath());
        });

        // 12. Laporan tambahan L4: tunggakan per 2026-12-21 dengan perkiraan denda polymorphic
        uji(12, "Laporan L4 - tunggakan + PDF", () -> {
            LocalDate acuan = LocalDate.of(2026, 12, 21);
            LaporanService laporan = new LaporanService();
            List<Peminjaman> tunggakan = laporan.daftarTunggakan(new LaporanDao().sedangDipinjam(), acuan);
            int total = 0;
            for (Peminjaman p : tunggakan) {
                total += p.hitungPerkiraanDenda(laporan.hariTerlambat(p, acuan));
            }
            periksa(tunggakan.size() == 6, "6 transaksi lewat jatuh tempo");
            Peminjaman pertama = tunggakan.get(0);
            periksa("PJ-0429".equals(pertama.getNo()) && laporan.hariTerlambat(pertama, acuan) == 6
                    && pertama.hitungPerkiraanDenda(6) == 24000,
                    "PJ-0429 terlambat 6 hari, perkiraan denda Rp24.000 (1 buku + 1 skripsi)");
            periksa(total == 82000, "total perkiraan denda " + Format.rupiah(total));
            File pdf = laporan.pdfTunggakan(tunggakan, acuan);
            periksa(pdf.exists() && pdf.length() > 0, "PDF terbentuk: " + pdf.getPath());
        });

        System.out.println("\nHasil: " + lulus + " lulus, " + gagal + " gagal dari 12 kasus uji.");
    }

    // ---------- alat bantu ----------

    private static void uji(int no, String nama, Langkah langkah) {
        System.out.println(no + ". " + nama);
        try {
            langkah.jalankan();
            System.out.println("   => LULUS\n");
            lulus++;
        } catch (AssertionError | Exception e) {
            System.out.println("   => GAGAL: " + e.getMessage() + "\n");
            gagal++;
        }
    }

    private static void periksa(boolean kondisi, String keterangan) {
        if (!kondisi) {
            throw new AssertionError(keterangan);
        }
        System.out.println("   - " + keterangan);
    }

    /** Lulus jika langkah melempar exception; jika pesanHarapan diisi, pesannya harus sama. */
    private static void harusDitolak(Langkah langkah, String pesanHarapan) {
        try {
            langkah.jalankan();
        } catch (Exception e) {
            if (pesanHarapan != null && !pesanHarapan.equals(e.getMessage())) {
                throw new AssertionError("pesan berbeda: \"" + e.getMessage() + "\"");
            }
            System.out.println("   - ditolak: \"" + e.getMessage().replace("\n", " ") + "\"");
            return;
        }
        throw new AssertionError("seharusnya ditolak, tetapi diterima");
    }

    private static Peminjaman peminjamanBaru(Anggota anggota, Petugas petugas) {
        Peminjaman p = new Peminjaman();
        p.setTanggal(LocalDate.of(2026, 12, 21));
        p.setAnggota(anggota);
        p.setPetugas(petugas);
        return p;
    }

    /** Menghapus transaksi hasil uji 8 dan mengembalikan stoknya. */
    private static void batalkanPeminjaman(String no) throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            jalankanSql(conn, "UPDATE koleksi k JOIN detail_peminjaman d ON d.kode_koleksi = k.kode "
                    + "SET k.stok = k.stok + d.jumlah WHERE d.no_peminjaman = ?", no);
            jalankanSql(conn, "DELETE FROM peminjaman WHERE no_peminjaman = ?", no);   // detail ikut terhapus (CASCADE)
        }
    }

    /** Mengembalikan NO_KEMBALI (PJ-0455) ke keadaan awal (DIPINJAM, tanpa denda) setelah uji 9. */
    private static void batalkanPengembalianContoh() throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            jalankanSql(conn, "UPDATE koleksi k JOIN detail_peminjaman d ON d.kode_koleksi = k.kode "
                    + "SET k.stok = k.stok - d.jumlah WHERE d.no_peminjaman = ? AND d.tgl_kembali IS NOT NULL", NO_KEMBALI);
            jalankanSql(conn, "UPDATE detail_peminjaman SET tgl_kembali = NULL, denda = 0 WHERE no_peminjaman = ?", NO_KEMBALI);
            jalankanSql(conn, "UPDATE peminjaman SET status = 'DIPINJAM' WHERE no_peminjaman = ?", NO_KEMBALI);
        }
    }

    private static void jalankanSql(Connection conn, String sql, String no) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, no);
            ps.executeUpdate();
        }
    }
}
