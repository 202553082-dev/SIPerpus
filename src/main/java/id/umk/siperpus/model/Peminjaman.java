package id.umk.siperpus.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Peminjaman {
    public static final String DIPINJAM = "DIPINJAM";
    public static final String SELESAI = "SELESAI";

    private String no;
    private LocalDate tanggal;
    private Anggota anggota;     // aggregation: anggota ada di luar peminjaman
    private Petugas petugas;     // association
    private String status;
    // composition: detail hanya hidup di dalam peminjaman
    private final List<DetailPeminjaman> details = new ArrayList<>();

    public Peminjaman() {
        this.tanggal = LocalDate.now();
        this.status = DIPINJAM;
    }

    public Peminjaman(String no, LocalDate tanggal, Anggota anggota, Petugas petugas) {
        setNo(no);
        setTanggal(tanggal);
        setAnggota(anggota);
        setPetugas(petugas);
        this.status = DIPINJAM;
    }

    public String getNo() {
        return no;
    }

    public void setNo(String no) {
        if (no == null || no.isBlank()) {
            throw new IllegalArgumentException("Nomor peminjaman tidak boleh kosong.");
        }
        this.no = no.trim();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public void setAnggota(Anggota anggota) {
        if (anggota == null) {
            throw new IllegalArgumentException("Anggota harus dipilih.");
        }
        this.anggota = anggota;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas tidak boleh kosong.");
        }
        this.petugas = petugas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!DIPINJAM.equals(status) && !SELESAI.equals(status)) {
            throw new IllegalArgumentException("Status harus DIPINJAM atau SELESAI.");
        }
        this.status = status;
    }

    public List<DetailPeminjaman> getDetails() {
        return Collections.unmodifiableList(details);
    }

    // Overloading: tambah 1 eksemplar atau sejumlah tertentu
    public void tambahDetail(Koleksi koleksi) {
        tambahDetail(koleksi, 1);
    }

    public void tambahDetail(Koleksi koleksi, int jumlah) {
        details.add(new DetailPeminjaman(koleksi, jumlah));
    }

    public void tambahDetail(DetailPeminjaman detail) {
        if (detail == null) {
            throw new IllegalArgumentException("Detail tidak boleh kosong.");
        }
        details.add(detail);
    }

    public int getTotalJumlah() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getJumlah();
        }
        return total;
    }

    public LocalDate getTanggalJatuhTempo() {
        return tanggal.plusDays(anggota.getLamaPinjam());
    }

    /** Mengembalikan semua koleksi dan menghitung denda tiap detail. */
    public void kembalikan(LocalDate tglKembali) {
        LocalDate jatuhTempo = getTanggalJatuhTempo();
        for (DetailPeminjaman d : details) {
            d.kembalikan(jatuhTempo, tglKembali);
        }
        this.status = SELESAI;
    }

    /**
     * L4: perkiraan denda bila transaksi ini terlambat sekian hari.
     * Tiap koleksi memakai tarifnya sendiri lewat hitungDenda() (polymorphism Buku/Skripsi).
     */
    public int hitungPerkiraanDenda(int hariTerlambat) {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getKoleksi().hitungDenda(hariTerlambat, d.getJumlah());
        }
        return total;
    }

    /** Total denda: loop atas detail, tanpa instanceof / if jenis. */
    public int getTotalDenda() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getDenda();
        }
        return total;
    }
}
