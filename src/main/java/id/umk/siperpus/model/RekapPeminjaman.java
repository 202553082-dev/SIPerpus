package id.umk.siperpus.model;

/** Satu baris laporan rekap peminjaman per anggota (L2). */
public class RekapPeminjaman {
    private final String nama;
    private final String jenis;
    private final int jumlahTransaksi;
    private final int jumlahKoleksi;
    private final int totalDenda;

    public RekapPeminjaman(String nama, String jenis, int jumlahTransaksi, int jumlahKoleksi, int totalDenda) {
        this.nama = nama;
        this.jenis = jenis;
        this.jumlahTransaksi = jumlahTransaksi;
        this.jumlahKoleksi = jumlahKoleksi;
        this.totalDenda = totalDenda;
    }

    public String getNama() {
        return nama;
    }

    public String getJenis() {
        return jenis;
    }

    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public int getJumlahKoleksi() {
        return jumlahKoleksi;
    }

    public int getTotalDenda() {
        return totalDenda;
    }
}
