package id.umk.siperpus.model;

public class Buku extends Koleksi {
    public static final int DENDA_PER_HARI = 1000;

    private String penerbit;

    public Buku() {
        super();
    }

    public Buku(String kode, String judul, String penulis, int stok, String penerbit) {
        super(kode, judul, penulis, stok);
        setPenerbit(penerbit);
    }

    @Override
    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        if (penerbit == null || penerbit.isBlank()) {
            throw new IllegalArgumentException("Penerbit tidak boleh kosong.");
        }
        this.penerbit = penerbit.trim();
    }

    @Override
    public int hitungDenda(int hariTerlambat, int jumlah) {
        if (hariTerlambat <= 0) {
            return 0;
        }
        return hariTerlambat * jumlah * DENDA_PER_HARI;
    }

    @Override
    public String getJenis() {
        return "Buku";
    }
}
