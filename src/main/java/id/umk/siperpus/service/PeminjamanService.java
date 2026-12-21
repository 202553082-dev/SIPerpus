package id.umk.siperpus.service;

import id.umk.siperpus.dao.KoleksiDao;
import id.umk.siperpus.dao.PeminjamanDao;
import id.umk.siperpus.model.Anggota;
import id.umk.siperpus.model.DetailPeminjaman;
import id.umk.siperpus.model.Koleksi;
import id.umk.siperpus.model.Peminjaman;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Tempat aturan bisnis transaksi: batas pinjam, stok, dan pengembalian. */
public class PeminjamanService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();

    /** Memeriksa aturan, memberi nomor, lalu menyimpan peminjaman. */
    public void pinjam(Peminjaman p) throws SQLException {
        if (p.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu koleksi ke daftar pinjam.");
        }

        // Aturan batas pinjam: nilai batas berasal dari override getBatasPinjam() Mahasiswa/Dosen
        Anggota anggota = p.getAnggota();
        int sedangDipinjam = peminjamanDao.hitungSedangDipinjam(anggota.getId());
        int total = sedangDipinjam + p.getTotalJumlah();
        if (total > anggota.getBatasPinjam()) {
            throw new IllegalArgumentException(anggota.getJenis() + " hanya boleh meminjam "
                    + anggota.getBatasPinjam() + " koleksi.\n"
                    + anggota.getNama() + " sedang meminjam " + sedangDipinjam
                    + " dan akan menambah " + p.getTotalJumlah() + ".");
        }

        // Aturan stok: dicek dengan data stok terbaru dari database
        for (DetailPeminjaman d : p.getDetails()) {
            Koleksi k = koleksiDao.cariByKode(d.getKoleksi().getKode());
            if (k == null) {
                throw new IllegalArgumentException("Koleksi " + d.getKoleksi().getKode() + " tidak ditemukan.");
            }
            if (d.getJumlah() > k.getStok()) {
                throw new IllegalArgumentException("Stok \"" + k.getJudul() + "\" hanya " + k.getStok() + ".");
            }
        }

        p.setNo(peminjamanDao.buatNomorBaru());
        peminjamanDao.simpanPeminjaman(p);
    }

    /** Memproses pengembalian: denda dihitung polimorfis di model, lalu disimpan. */
    public Peminjaman kembalikan(String no, LocalDate tglKembali) throws SQLException {
        Peminjaman p = peminjamanDao.cariByNo(no);
        if (p == null) {
            throw new IllegalArgumentException("Transaksi " + no + " tidak ditemukan.");
        }
        if (Peminjaman.SELESAI.equals(p.getStatus())) {
            throw new IllegalArgumentException("Transaksi " + no + " sudah dikembalikan.");
        }
        if (tglKembali.isBefore(p.getTanggal())) {
            throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam ("
                    + p.getTanggal() + ").");
        }
        p.kembalikan(tglKembali);
        peminjamanDao.simpanPengembalian(p);
        return p;
    }

    public int hitungHariTerlambat(Peminjaman p, LocalDate tglKembali) {
        long selisih = ChronoUnit.DAYS.between(p.getTanggalJatuhTempo(), tglKembali);
        return (int) Math.max(0, selisih);
    }
}
