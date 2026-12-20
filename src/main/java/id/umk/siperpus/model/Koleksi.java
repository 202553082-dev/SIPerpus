package id.umk.siperpus.model;

/** Superclass abstract untuk koleksi perpustakaan (buku, skripsi). */
public abstract class Koleksi {
    private String kode;
    private String judul;
    private String penulis;
    private int stok;

    public Koleksi() {
    }

    public Koleksi(String kode, String judul, String penulis, int stok) {
        setKode(kode);
        setJudul(judul);
        setPenulis(penulis);
        setStok(stok);
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode koleksi tidak boleh kosong.");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul tidak boleh kosong.");
        }
        this.judul = judul.trim();
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        if (penulis == null || penulis.isBlank()) {
            throw new IllegalArgumentException("Penulis tidak boleh kosong.");
        }
        this.penulis = penulis.trim();
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    // Overloading: kurangi stok 1 atau sejumlah tertentu
    public void kurangiStok() {
        kurangiStok(1);
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        if (jumlah > stok) {
            throw new IllegalArgumentException("Stok " + judul + " tidak cukup.");
        }
        stok -= jumlah;
    }

    public void tambahStok() {
        tambahStok(1);
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        stok += jumlah;
    }

    /** Penerbit, hanya diisi oleh Buku (kolom penerbit). Default: null. */
    public String getPenerbit() {
        return null;
    }

    /** Prodi, hanya diisi oleh Skripsi (kolom prodi). Default: null. */
    public String getProdi() {
        return null;
    }

    /** Denda keterlambatan untuk sejumlah eksemplar selama sekian hari. */
    public abstract int hitungDenda(int hariTerlambat, int jumlah);

    /** Jenis koleksi, dipakai sebagai nilai kolom "jenis" di tabel. */
    public abstract String getJenis();

    @Override
    public String toString() {
        return getJenis() + " - " + judul;
    }
}
