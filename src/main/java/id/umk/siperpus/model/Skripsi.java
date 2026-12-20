package id.umk.siperpus.model;

public class Skripsi extends Koleksi {
    public static final int DENDA_PER_HARI = 3000;

    private String prodi;

    public Skripsi() {
        super();
    }

    public Skripsi(String kode, String judul, String penulis, int stok, String prodi) {
        super(kode, judul, penulis, stok);
        setProdi(prodi);
    }

    @Override
    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        if (prodi == null || prodi.isBlank()) {
            throw new IllegalArgumentException("Prodi tidak boleh kosong.");
        }
        this.prodi = prodi.trim();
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
        return "Skripsi";
    }
}
