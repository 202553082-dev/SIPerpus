package id.umk.siperpus.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Satu baris koleksi di dalam sebuah peminjaman (composition dari Peminjaman). */
public class DetailPeminjaman {
    private Koleksi koleksi;
    private int jumlah;
    private LocalDate tglKembali;
    private int denda;

    public DetailPeminjaman() {
    }

    public DetailPeminjaman(Koleksi koleksi, int jumlah) {
        setKoleksi(koleksi);
        setJumlah(jumlah);
    }

    public DetailPeminjaman(Koleksi koleksi, int jumlah, LocalDate tglKembali, int denda) {
        this(koleksi, jumlah);
        this.tglKembali = tglKembali;
        setDenda(denda);
    }

    public Koleksi getKoleksi() {
        return koleksi;
    }

    public void setKoleksi(Koleksi koleksi) {
        if (koleksi == null) {
            throw new IllegalArgumentException("Koleksi tidak boleh kosong.");
        }
        this.koleksi = koleksi;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pinjam harus lebih dari 0.");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public int getDenda() {
        return denda;
    }

    public void setDenda(int denda) {
        if (denda < 0) {
            throw new IllegalArgumentException("Denda tidak boleh negatif.");
        }
        this.denda = denda;
    }

    /**
     * Mencatat pengembalian dan menghitung denda.
     * Method hitungDenda() dipanggil lewat tipe Koleksi (dynamic binding).
     */
    public int kembalikan(LocalDate jatuhTempo, LocalDate tglKembali) {
        long selisih = ChronoUnit.DAYS.between(jatuhTempo, tglKembali);
        int hariTerlambat = (int) Math.max(0, selisih);
        this.tglKembali = tglKembali;
        this.denda = koleksi.hitungDenda(hariTerlambat, jumlah);
        return denda;
    }
}
